package com.voicecraft.studio.audio.dsp

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 3-Band Parametric Equalizer based on Robert Bristow-Johnson Audio EQ Cookbook biquads.
 */
class Equalizer3Band(private val sampleRate: Int = 44100) {

    class FilterStage {
        var b0 = 1f; var b1 = 0f; var b2 = 0f
        var a1 = 0f; var a2 = 0f
        var x1 = 0f; var x2 = 0f
        var y1 = 0f; var y2 = 0f

        fun process(x: Float): Float {
            val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
            x2 = x1
            x1 = x
            y2 = y1
            y1 = y
            return y
        }

        fun reset() {
            x1 = 0f; x2 = 0f; y1 = 0f; y2 = 0f
        }
    }

    private val lowShelf = FilterStage()
    private val midPeak = FilterStage()
    private val highShelf = FilterStage()

    init {
        updateCoefficients(0f, 0f, 0f)
    }

    fun updateCoefficients(lowGainDb: Float, midGainDb: Float, highGainDb: Float) {
        setupLowShelf(lowShelf, 150.0, lowGainDb.toDouble())
        setupPeaking(midPeak, 2500.0, 1.0, midGainDb.toDouble())
        setupHighShelf(highShelf, 8000.0, highGainDb.toDouble())
    }

    private fun setupLowShelf(stage: FilterStage, f0: Double, gainDb: Double) {
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2.0 * PI * f0 / sampleRate
        val cosW0 = cos(w0)
        val sinW0 = sin(w0)
        val alpha = sinW0 / 2.0 * sqrt((a + 1.0 / a) * (1.0 / 0.707 - 1.0) + 2.0)
        val sqrt2a = 2.0 * sqrt(a) * alpha

        val a0 = (a + 1.0) + (a - 1.0) * cosW0 + sqrt2a
        stage.b0 = (a * ((a + 1.0) - (a - 1.0) * cosW0 + sqrt2a) / a0).toFloat()
        stage.b1 = (2.0 * a * ((a - 1.0) - (a + 1.0) * cosW0) / a0).toFloat()
        stage.b2 = (a * ((a + 1.0) - (a - 1.0) * cosW0 - sqrt2a) / a0).toFloat()
        stage.a1 = (-2.0 * ((a - 1.0) + (a + 1.0) * cosW0) / a0).toFloat()
        stage.a2 = (((a + 1.0) + (a - 1.0) * cosW0 - sqrt2a) / a0).toFloat()
    }

    private fun setupPeaking(stage: FilterStage, f0: Double, q: Double, gainDb: Double) {
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2.0 * PI * f0 / sampleRate
        val cosW0 = cos(w0)
        val sinW0 = sin(w0)
        val alpha = sinW0 / (2.0 * q)

        val a0 = 1.0 + alpha / a
        stage.b0 = ((1.0 + alpha * a) / a0).toFloat()
        stage.b1 = ((-2.0 * cosW0) / a0).toFloat()
        stage.b2 = ((1.0 - alpha * a) / a0).toFloat()
        stage.a1 = ((-2.0 * cosW0) / a0).toFloat()
        stage.a2 = ((1.0 - alpha / a) / a0).toFloat()
    }

    private fun setupHighShelf(stage: FilterStage, f0: Double, gainDb: Double) {
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2.0 * PI * f0 / sampleRate
        val cosW0 = cos(w0)
        val sinW0 = sin(w0)
        val alpha = sinW0 / 2.0 * sqrt((a + 1.0 / a) * (1.0 / 0.707 - 1.0) + 2.0)
        val sqrt2a = 2.0 * sqrt(a) * alpha

        val a0 = (a + 1.0) - (a - 1.0) * cosW0 + sqrt2a
        stage.b0 = (a * ((a + 1.0) + (a - 1.0) * cosW0 + sqrt2a) / a0).toFloat()
        stage.b1 = (-2.0 * a * ((a - 1.0) + (a + 1.0) * cosW0) / a0).toFloat()
        stage.b2 = (a * ((a + 1.0) + (a - 1.0) * cosW0 - sqrt2a) / a0).toFloat()
        stage.a1 = (2.0 * ((a - 1.0) - (a + 1.0) * cosW0) / a0).toFloat()
        stage.a2 = (((a + 1.0) - (a - 1.0) * cosW0 - sqrt2a) / a0).toFloat()
    }

    fun processSample(input: Float): Float {
        var x = lowShelf.process(input)
        x = midPeak.process(x)
        x = highShelf.process(x)
        return x
    }

    fun reset() {
        lowShelf.reset()
        midPeak.reset()
        highShelf.reset()
    }
}
