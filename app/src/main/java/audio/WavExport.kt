package com.example.surroundsound.audio

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/** Writes the rendered master to app storage, or hands it to the share sheet. */
object WavExport {
    fun writeToRenders(context: Context, fileName: String, bytes: ByteArray): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        val dir = File(base, "renders")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, fileName)
        FileOutputStream(file).use { it.write(bytes) }
        return file
    }

    fun share(context: Context, fileName: String, bytes: ByteArray) {
        val cacheFile = File(context.cacheDir, fileName)
        FileOutputStream(cacheFile).use { it.write(bytes) }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            cacheFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/wav"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share beat WAV"))
    }
}
