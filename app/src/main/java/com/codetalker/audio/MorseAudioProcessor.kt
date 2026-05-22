package com.codetalker.audio

import kotlin.math.cos
import kotlin.math.PI

/**
 * Goertzel Algorithm for identifying specific Morse frequencies (e.g., 700Hz) from mic feed.
 */
class MorseAudioProcessor(
    private val targetFreq: Double,
    private val sampleRate: Int = 44100,
    private val blockSize: Int = 1024
) {
    private val k = (0.5 + (blockSize * targetFreq / sampleRate)).toInt()
    private val omega = 2.0 * PI * k / blockSize
    private val coefficient = 2.0 * cos(omega)

    /**
     * Processes a block of PCM data and returns the magnitude at target frequency.
     */
    fun process(samples: ShortArray): Double {
        var sPrev = 0.0
        var sPrev2 = 0.0

        for (sample in samples) {
            val s = sample + coefficient * sPrev - sPrev2
            sPrev2 = sPrev
            sPrev = s
        }

        return (sPrev2 * sPrev2 + sPrev * sPrev - sPrev2 * sPrev * coefficient)
    }

    /**
     * Checks if a signal is present at the target frequency based on a power threshold.
     */
    fun isSignalPresent(samples: ShortArray, threshold: Double): Boolean {
        return process(samples) > threshold
    }
}
