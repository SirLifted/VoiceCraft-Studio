package com.voicecraft.studio.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voicecraft.studio.ui.theme.MeterGreen
import com.voicecraft.studio.ui.theme.MeterRed
import com.voicecraft.studio.ui.theme.MeterYellow
import com.voicecraft.studio.ui.theme.NeonCyan
import com.voicecraft.studio.ui.theme.NeonPurple
import com.voicecraft.studio.ui.theme.StudioCard
import com.voicecraft.studio.ui.theme.TextMuted
import com.voicecraft.studio.ui.theme.TextPrimary
import kotlin.random.Random

@Composable
fun WaveformBarView(
    amplitude: Float,
    isRecording: Boolean,
    elapsedSeconds: Int,
    maxSeconds: Int = 180,
    modifier: Modifier = Modifier
) {
    val animatedAmp by animateFloatAsState(targetValue = amplitude, label = "amp")
    val progress = (elapsedSeconds.toFloat() / maxSeconds.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(StudioCard)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Timer & 3-Minute Limit Warning
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val mins = elapsedSeconds / 60
            val secs = elapsedSeconds % 60
            val timeString = String.format("%02d:%02d", mins, secs)

            Text(
                text = timeString,
                color = if (elapsedSeconds >= 165) MeterRed else TextPrimary,
                fontSize = 26.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )

            Text(
                text = "MAX 03:00",
                color = if (elapsedSeconds >= 165) MeterRed else TextMuted,
                fontSize = 12.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
            )
        }

        // 3-Minute Duration Progress Bar
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = if (progress > 0.9f) MeterRed else NeonCyan,
            trackColor = Color(0xFF232B3C)
        )

        // Reactive Audio Waveform Visualizer
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(75.dp)
                .padding(vertical = 4.dp)
        ) {
            val barCount = 38
            val barWidth = size.width / (barCount * 1.5f)
            val spacing = barWidth * 0.5f
            val centerY = size.height / 2f

            for (i in 0 until barCount) {
                // Symmetrical waveform wave with reactive center amplitude
                val distanceFromCenter = kotlin.math.abs(i - barCount / 2f) / (barCount / 2f)
                val waveFalloff = 1.0f - (distanceFromCenter * 0.75f)

                val baseH = if (isRecording) {
                    val jitter = (sinWave(i + elapsedSeconds * 5) * 0.35f + 0.65f)
                    (size.height * 0.85f) * animatedAmp * waveFalloff * jitter
                } else {
                    size.height * 0.08f
                }.coerceAtLeast(6f)

                val x = i * (barWidth + spacing) + spacing / 2f
                val y = centerY - baseH / 2f

                val barColor = when {
                    animatedAmp > 0.85f && distanceFromCenter < 0.3f -> MeterRed
                    animatedAmp > 0.6f && distanceFromCenter < 0.4f -> MeterYellow
                    isRecording -> Brush.verticalGradient(listOf(NeonCyan, NeonPurple))
                    else -> Brush.verticalGradient(listOf(Color(0xFF333E54), Color(0xFF222B3D)))
                }

                if (barColor is Brush) {
                    drawRoundRect(
                        brush = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, baseH),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                } else if (barColor is Color) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, baseH),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
            }
        }
    }
}

private fun sinWave(x: Int): Float {
    return (kotlin.math.sin(x.toDouble() * 0.45).toFloat() + 1f) / 2f
}
