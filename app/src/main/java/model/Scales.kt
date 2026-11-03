package com.example.surroundsound.model

import kotlin.math.pow

object Scales {
    val ALL_SCALES = listOf(
        MusicalScale(
            id = "minor-pentatonic",
            name = "Minor Pentatonic (Chill / Trap)",
            intervals = listOf(0, 3, 5, 7, 10, 12, 15, 17),
            filterCutoff = 6500f,
            distortion = 0.15f,
            delayMix = 0.28f,
            delayDivision = 2,
            delayFeedback = 0.42f,
            reverbMix = 0.38f,
            swing = 0.25f
        ),
        MusicalScale(
            id = "major-pentatonic",
            name = "Major Pentatonic (Uplifting)",
            intervals = listOf(0, 2, 4, 7, 9, 12, 14, 16),
            filterCutoff = 13500f,
            distortion = 0.05f,
            delayMix = 0.20f,
            delayDivision = 3,
            delayFeedback = 0.35f,
            reverbMix = 0.48f,
            swing = 0.12f
        ),
        MusicalScale(
            id = "dorian",
            name = "Lo-Fi Dorian (Nostalgic Jazz)",
            intervals = listOf(0, 2, 3, 5, 7, 9, 10, 12),
            filterCutoff = 4800f,
            distortion = 0.24f,
            delayMix = 0.32f,
            delayDivision = 2,
            delayFeedback = 0.45f,
            reverbMix = 0.42f,
            swing = 0.32f
        ),
        MusicalScale(
            id = "hirajoshi",
            name = "Japanese Insen / Hirajoshi (Zen / Metal)",
            intervals = listOf(0, 2, 3, 7, 8, 12, 14, 15),
            filterCutoff = 3200f,
            distortion = 0.32f,
            delayMix = 0.40f,
            delayDivision = 4,
            delayFeedback = 0.55f,
            reverbMix = 0.52f,
            swing = 0.04f
        ),
        MusicalScale(
            id = "blues",
            name = "Blues Scale (Soulful Funk)",
            intervals = listOf(0, 3, 5, 6, 7, 10, 12, 15),
            filterCutoff = 8800f,
            distortion = 0.38f,
            delayMix = 0.18f,
            delayDivision = 1,
            delayFeedback = 0.28f,
            reverbMix = 0.26f,
            swing = 0.38f
        ),
        MusicalScale(
            id = "arabic-hijaz",
            name = "Hijaz / Phrygian Dominant (Exotic)",
            intervals = listOf(0, 1, 4, 5, 7, 8, 10, 12),
            filterCutoff = 10500f,
            distortion = 0.22f,
            delayMix = 0.36f,
            delayDivision = 3,
            delayFeedback = 0.50f,
            reverbMix = 0.46f,
            swing = 0.16f
        )
    )

    fun getScale(id: String): MusicalScale {
        return ALL_SCALES.find { it.id == id } ?: ALL_SCALES[0]
    }

    fun semitoneToPitchRatio(semitones: Int): Float {
        return 2.0.pow(semitones.toDouble() / 12.0).toFloat()
    }
}
