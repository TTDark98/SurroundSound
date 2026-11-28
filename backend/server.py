#!/usr/bin/env python3
"""Minimal standard-library auth API for SurroundSound's local development backend."""
from __future__ import annotations

import hashlib
import hmac
import json
import os
import re
import secrets
import sqlite3
import time
from contextlib import contextmanager
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from typing import Iterator
from urllib.parse import urlparse

ROOT = Path(__file__).resolve().parent
DB_PATH = Path(os.environ.get("SURROUNDSOUND_DB", ROOT / "surroundsound.sqlite3"))
PORT = int(os.environ.get("PORT", "8001"))
PASSWORD_ROUNDS = 310_000
SESSION_SECONDS = 60 * 60 * 24 * 30
EMAIL_RE = re.compile(r"^[^\s@]+@[^\s@]+\.[^\s@]+$")


@contextmanager
def database() -> Iterator[sqlite3.Connection]:
    DB_PATH.parent.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(DB_PATH, timeout=10)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON")
    try:
        yield conn
        conn.commit()
    except Exception:
        conn.rollback()
        raise
    finally:
        conn.close()


def initialize() -> None:
    with database() as conn:
        conn.executescript("""
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                email TEXT NOT NULL UNIQUE,
                salt BLOB NOT NULL,
                password_hash BLOB NOT NULL,
                created_at INTEGER NOT NULL
            );
            CREATE TABLE IF NOT EXISTS sessions (
                token_hash BLOB PRIMARY KEY,
                user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                expires_at INTEGER NOT NULL
            );
            CREATE INDEX IF NOT EXISTS sessions_expiry ON sessions(expires_at);
        """)


def password_digest(password: str, salt: bytes) -> bytes:
    return hashlib.pbkdf2_hmac("sha256", password.encode("utf-8"), salt, PASSWORD_ROUNDS)


def public_user(row: sqlite3.Row) -> dict[str, object]:
    return {"id": row["id"], "email": row["email"]}


class AuthHandler(BaseHTTPRequestHandler):
    server_version = "SurroundSoundAuth/1.0"

    def log_message(self, fmt: str, *args: object) -> None:
        # Avoid logging request headers, which may contain bearer credentials.
        super().log_message(fmt, *args)

    def send_json(self, status: int, payload: dict[str, object]) -> None:
        raw = json.dumps(payload, separators=(",", ":")).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(raw)))
        self.send_header("Cache-Control", "no-store")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.end_headers()
        self.wfile.write(raw)

    def read_json(self) -> dict[str, object] | None:
        try:
            length = int(self.headers.get("Content-Length", "0"))
            if length <= 0 or length > 16_384:
                self.send_json(413 if length > 16_384 else 400, {"error": "Invalid request body."})
                return None
            value = json.loads(self.rfile.read(length))
            if not isinstance(value, dict):
                raise ValueError("JSON object required")
            return value
        except (ValueError, json.JSONDecodeError):
            self.send_json(400, {"error": "Request must be a JSON object."})
            return None

    def do_POST(self) -> None:  # noqa: N802
        path = urlparse(self.path).path
        if path in ("/auth/register", "/auth/login"):
            self.authenticate(path)
        elif path == "/auth/logout":
            token = self.bearer_token()
            if token:
                with database() as conn:
                    conn.execute("DELETE FROM sessions WHERE token_hash = ?", (hashlib.sha256(token.encode()).digest(),))
            self.send_json(200, {"ok": True})
        else:
            self.send_json(404, {"error": "Not found."})

    def do_GET(self) -> None:  # noqa: N802
        if urlparse(self.path).path != "/auth/me":
            self.send_json(404, {"error": "Not found."})
            return
        token = self.bearer_token()
        if not token:
            self.send_json(401, {"error": "Sign in to continue."})
            return
        token_hash = hashlib.sha256(token.encode()).digest()
        now = int(time.time())
        with database() as conn:
            conn.execute("DELETE FROM sessions WHERE expires_at <= ?", (now,))
            row = conn.execute("""
                SELECT users.id, users.email FROM sessions
                JOIN users ON users.id = sessions.user_id
                WHERE sessions.token_hash = ? AND sessions.expires_at > ?
            """, (token_hash, now)).fetchone()
        if row is None:
            self.send_json(401, {"error": "Your session expired. Please sign in again."})
            return
        self.send_json(200, {"user": public_user(row)})

    def authenticate(self, path: str) -> None:
        payload = self.read_json()
        if payload is None:
            return
        email = str(payload.get("email", "")).strip().lower()
        password = payload.get("password")
        if not EMAIL_RE.fullmatch(email) or len(email) > 254 or not isinstance(password, str):
            self.send_json(400, {"error": "Enter a valid email and password."})
            return
        if path.endswith("register") and len(password) < 8:
            self.send_json(400, {"error": "Password must be at least 8 characters."})
            return
        if len(password) > 1024:
            self.send_json(400, {"error": "Password is too long."})
            return

        now = int(time.time())
        with database() as conn:
            row = conn.execute("SELECT * FROM users WHERE email = ?", (email,)).fetchone()
            if path.endswith("register"):
                if row is not None:
                    self.send_json(409, {"error": "An account with this email already exists."})
                    return
                salt = secrets.token_bytes(16)
                digest = password_digest(password, salt)
                cursor = conn.execute(
                    "INSERT INTO users(email, salt, password_hash, created_at) VALUES (?, ?, ?, ?)",
                    (email, salt, digest, now),
                )
                user_id = cursor.lastrowid
                row = conn.execute("SELECT id, email FROM users WHERE id = ?", (user_id,)).fetchone()
            elif row is None or not hmac.compare_digest(password_digest(password, row["salt"]), row["password_hash"]):
                self.send_json(401, {"error": "Email or password is incorrect."})
                return

            token = secrets.token_urlsafe(32)
            conn.execute("DELETE FROM sessions WHERE expires_at <= ?", (now,))
            conn.execute("INSERT INTO sessions(token_hash, user_id, expires_at) VALUES (?, ?, ?)",
                         (hashlib.sha256(token.encode()).digest(), row["id"], now + SESSION_SECONDS))
        self.send_json(201 if path.endswith("register") else 200,
                       {"token": token, "user": public_user(row)})

    def bearer_token(self) -> str | None:
        scheme, _, token = self.headers.get("Authorization", "").partition(" ")
        return token.strip() if scheme.lower() == "bearer" and token.strip() else None

    def log_error(self, fmt: str, *args: object) -> None:
        print(fmt % args, flush=True)


if __name__ == "__main__":
    initialize()
    print(f"SurroundSound auth API listening on 0.0.0.0:{PORT}", flush=True)
    ThreadingHTTPServer(("0.0.0.0", PORT), AuthHandler).serve_forever()
