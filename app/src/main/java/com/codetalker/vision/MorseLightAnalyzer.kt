package com.codetalker.vision

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import java.util.ArrayDeque

/**
 * CameraX Analyzer to detect light pulses (Morse) in real-time.
 * Uses a circular buffer to analyze luminosity changes.
 */
class MorseLightAnalyzer(private val onPulseDetected: (Boolean) -> Unit) : ImageAnalysis.Analyzer {

    private val circularBuffer = ArrayDeque<Double>(100) // Circular buffer of luminosity values
    private val thresholdFactor = 1.2 // Pulse threshold relative to average luminosity

    override fun analyze(image: ImageProxy) {
        val buffer = image.planes[0].buffer
        val data = ByteArray(buffer.remaining())
        buffer.get(data)
        
        // Calculate average luminosity of the current frame
        var totalLuminosity = 0L
        for (pixel in data) {
            totalLuminosity += pixel.toInt() and 0xFF
        }
        val avgLuminosity = totalLuminosity.toDouble() / data.size

        // Add to circular buffer and maintain size
        if (circularBuffer.size >= 100) circularBuffer.removeFirst()
        circularBuffer.addLast(avgLuminosity)

        // Baseline (average of averages) to detect significant changes
        val baseline = circularBuffer.average()
        val isPulse = avgLuminosity > baseline * thresholdFactor

        onPulseDetected(isPulse)

        image.close()
    }
}
