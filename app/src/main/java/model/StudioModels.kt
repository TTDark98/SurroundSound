package com.example.surroundsound.model

/** One of the four built-in foley sources. */
data class StudioSource(
    val id: String,
    val label: String,
    val hint: String
)

val BUILT_IN_SOURCES = listOf(
    StudioSource("woods", "Woods", "dry and close"),
    StudioSource("kitchen", "Kitchen", "hard, bright hits"),
    StudioSource("field", "Field", "long open tails"),
    StudioSource("paper", "Paper", "soft and airy")
)

/** Microphone recording lifecycle phases. */
enum class MicPhase {
    READY,
    RECORDING,
    PROCESSING,
    DENIED,
    UNAVAILABLE,
    ERROR
}

/** Visual feedback tone for sample status messages. */
enum class StatusTone {
    NEUTRAL,
    GOOD,
    BAD
}

/** Lifecycle phases of the WAV exporter. */
enum class ExportPhase {
    READY,
    WORKING,
    DONE,
    FAILED
}
