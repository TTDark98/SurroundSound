package com.example.surroundsound.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class MusicalScalePresetTest {

    @Test
    fun allScales_haveCompleteAndDistinctFxProfiles() {
        assertEquals(6, Scales.ALL_SCALES.size)
        val ids = Scales.ALL_SCALES.map { it.id }.toSet()
        assertTrue(ids.contains("minor-pentatonic"))
        assertTrue(ids.contains("major-pentatonic"))
        assertTrue(ids.contains("dorian"))
        assertTrue(ids.contains("hirajoshi"))
        assertTrue(ids.contains("blues"))
        assertTrue(ids.contains("arabic-hijaz"))

        // Check that each preset has non-zero, realistic musical sound parameters
        for (scale in Scales.ALL_SCALES) {
            assertTrue("${scale.id} cutoff out of range", scale.filterCutoff in 1000f..18000f)
            assertTrue("${scale.id} distortion out of range", scale.distortion in 0f..0.8f)
            assertTrue("${scale.id} delayMix out of range", scale.delayMix in 0.1f..0.6f)
            assertTrue("${scale.id} reverbMix out of range", scale.reverbMix in 0.1f..0.8f)
            assertTrue("${scale.id} swing out of range", scale.swing in 0f..0.5f)
            assertEquals("${scale.id} should have 8 intervals", 8, scale.intervals.size)
            assertEquals("${scale.id} root should be 0", 0, scale.intervals[0])
        }
    }

    @Test
    fun hirajoshiScale_hasCharacteristicZenFilterAndParameters() {
        val hirajoshi = Scales.getScale("hirajoshi")
        assertEquals(3200f, hirajoshi.filterCutoff, 0.1f)
        assertEquals(0.32f, hirajoshi.distortion, 0.01f)
        assertEquals(0.40f, hirajoshi.delayMix, 0.01f)
        assertEquals(0.52f, hirajoshi.reverbMix, 0.01f)
        assertEquals(0.04f, hirajoshi.swing, 0.01f)
        assertEquals(listOf(0, 2, 3, 7, 8, 12, 14, 15), hirajoshi.intervals)
    }

    @Test
    fun majorPentatonicScale_isBrightAndAiry() {
        val major = Scales.getScale("major-pentatonic")
        assertTrue(major.filterCutoff > 10000f)
        assertTrue(major.distortion < 0.1f)
        assertTrue(major.reverbMix > 0.4f)
    }

    @Test
    fun bluesScale_isPunchyAndDistortedWithHeavySwing() {
        val blues = Scales.getScale("blues")
        assertTrue(blues.distortion >= 0.35f)
        assertTrue(blues.swing >= 0.35f)
        assertTrue(blues.intervals.contains(6)) // diminished fifth / blue note
    }

    @Test
    fun scalesHaveDiverseFilterCutoffs() {
        val cutoffs = Scales.ALL_SCALES.map { it.filterCutoff }.toSet()
        // Ensure no two scale presets share the exact same filter cutoff
        assertEquals("Each scale preset should have a unique filter cutoff signature", Scales.ALL_SCALES.size, cutoffs.size)
    }

    @Test
    fun semitoneToPitchRatio_calculatesAccurately() {
        assertEquals(1.0f, Scales.semitoneToPitchRatio(0), 0.001f)
        assertEquals(2.0f, Scales.semitoneToPitchRatio(12), 0.001f)
        assertEquals(0.5f, Scales.semitoneToPitchRatio(-12), 0.001f)
        assertEquals(4.0f, Scales.semitoneToPitchRatio(24), 0.001f)
    }

    @Test
    fun remapScaleDegrees_mapsCorrectlyBetweenScales() {
        val minorPent = Scales.getScale("minor-pentatonic").intervals
        val hirajoshi = Scales.getScale("hirajoshi").intervals

        fun remap(pitch: Int, oldScale: List<Int>, newScale: List<Int>): Int {
            var bestDistance = Int.MAX_VALUE
            var bestPitch = pitch
            oldScale.forEachIndexed { degree, interval ->
                for (octave in -4..4) {
                    val candidate = interval + octave * 12
                    val distance = abs(candidate - pitch)
                    if (distance < bestDistance) {
                        bestDistance = distance
                        bestPitch = newScale[degree.coerceAtMost(newScale.lastIndex)] + octave * 12
                    }
                }
            }
            return bestPitch
        }

        // Root note maps to root note
        assertEquals(0, remap(0, minorPent, hirajoshi))
        // Bass root (-12) maps to bass root (-12)
        assertEquals(-12, remap(-12, minorPent, hirajoshi))
        // Octave (12) maps to octave (12)
        assertEquals(12, remap(12, minorPent, hirajoshi))
        // Fifth (7) in minor pentatonic (index 3) maps to fifth (7) in Hirajoshi (index 3)
        assertEquals(7, remap(7, minorPent, hirajoshi))
        // Degree 1 (minor 3rd = 3) in minor pentatonic maps to degree 1 (major 2nd = 2) in Hirajoshi
        assertEquals(2, remap(3, minorPent, hirajoshi))
        // Degree 4 (minor 7th = 10) in minor pentatonic maps to degree 4 (minor 6th = 8) in Hirajoshi
        assertEquals(8, remap(10, minorPent, hirajoshi))
    }
}

