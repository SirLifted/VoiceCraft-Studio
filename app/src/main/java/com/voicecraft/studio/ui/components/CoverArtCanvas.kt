package com.voicecraft.studio.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.voicecraft.studio.data.model.CoverArtData
import com.voicecraft.studio.data.model.CoverArtFont
import com.voicecraft.studio.data.model.CoverTexture

@Composable
fun CoverArtCanvas(
    coverData: CoverArtData,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f) // 1:1 Square Album Art
            .clip(RoundedCornerShape(12.dp))
            .shadow(16.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCoverArt(coverData)
        }
    }
}

private fun DrawScope.drawCoverArt(data: CoverArtData) {
    // 1. Background (Gradient or Solid)
    if (data.solidColor != null) {
        drawRect(color = data.solidColor)
    } else {
        drawRect(
            brush = Brush.linearGradient(
                colors = data.gradientColors,
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
    }

    // 2. Texture Overlays
    when (data.texture) {
        CoverTexture.VINYL_GROOVE -> {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.width * 0.7f
            for (r in (size.width * 0.25f).toInt()..maxR.toInt() step (size.width * 0.04f).toInt()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.04f),
                    radius = r.toFloat(),
                    center = center,
                    style = Stroke(width = 1.5f)
                )
            }
        }
        CoverTexture.LIGHT_FLARE -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(data.accentColor.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(size.width * 0.8f, size.height * 0.2f),
                    radius = size.width * 0.6f
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.8f, size.height * 0.2f)
            )
        }
        CoverTexture.FILM_GRAIN -> {
            // Subtle border highlight
            drawRect(
                color = Color.White.copy(alpha = 0.08f),
                style = Stroke(width = 6f)
            )
        }
        CoverTexture.CLEAN -> {}
    }

    // 3. Audio Waveform Graphic Sticker
    if (data.showWaveformSticker) {
        val waveW = size.width * 0.4f
        val waveH = size.height * 0.06f
        val startX = size.width * 0.08f
        val startY = size.height * 0.52f

        val barCount = 18
        val bW = waveW / (barCount * 1.4f)
        for (i in 0 until barCount) {
            val hRatio = (kotlin.math.sin(i * 0.65) * 0.4 + 0.6).toFloat()
            val bh = waveH * hRatio
            drawRoundRect(
                color = data.accentColor.copy(alpha = 0.8f),
                topLeft = Offset(startX + i * (bW * 1.4f), startY + (waveH - bh) / 2f),
                size = Size(bW, bh),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }

    // 4. Native Canvas for High-Precision Text & Badges
    val canvasW = size.width
    val canvasH = size.height

    drawContext.canvas.nativeCanvas.apply {
        val typeface = when (data.font) {
            CoverArtFont.MODERN_BOLD -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            CoverArtFont.ELEGANT_SERIF -> Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
            CoverArtFont.URBAN_STREET -> Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            CoverArtFont.CYBER_MONO -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        // Title Paint
        val titlePaint = AndroidPaint().apply {
            isAntiAlias = true
            color = data.textColor.toArgb()
            textSize = canvasW * (data.titleSizeSp / 360f)
            this.typeface = typeface
            setShadowLayer(8f, 2f, 4f, android.graphics.Color.argb(180, 0, 0, 0))
        }

        // Artist Paint
        val artistPaint = AndroidPaint().apply {
            isAntiAlias = true
            color = data.accentColor.toArgb()
            textSize = canvasW * (data.artistSizeSp / 360f)
            this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(6f, 1f, 3f, android.graphics.Color.argb(160, 0, 0, 0))
        }

        // Genre / Tag Paint
        val genrePaint = AndroidPaint().apply {
            isAntiAlias = true
            color = android.graphics.Color.argb(210, 255, 255, 255)
            textSize = canvasW * 0.032f
            this.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            letterSpacing = 0.15f
        }

        // Draw Genre tag at top-left
        drawText(data.genreText.uppercase(), canvasW * 0.08f, canvasH * 0.12f, genrePaint)

        // Draw Song Title and Artist
        val titleY = canvasH * 0.68f
        val artistY = titleY + canvasH * 0.08f
        drawText(data.title, canvasW * 0.08f, titleY, titlePaint)
        drawText(data.artist, canvasW * 0.08f, artistY, artistPaint)

        // 5. Parental Advisory Badge (Bottom-Right)
        if (data.showParentalAdvisory) {
            val badgeW = canvasW * 0.28f
            val badgeH = badgeW * 0.58f
            val badgeX = canvasW * 0.92f - badgeW
            val badgeY = canvasH * 0.92f - badgeH

            // White box with black border
            val bgPaint = AndroidPaint().apply { color = android.graphics.Color.WHITE }
            val borderPaint = AndroidPaint().apply {
                color = android.graphics.Color.BLACK
                style = AndroidPaint.Style.STROKE
                strokeWidth = 3f
            }
            val textBlackPaint = AndroidPaint().apply {
                color = android.graphics.Color.BLACK
                isAntiAlias = true
                this.typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            }

            drawRect(badgeX, badgeY, badgeX + badgeW, badgeY + badgeH, bgPaint)
            drawRect(badgeX, badgeY, badgeX + badgeW, badgeY + badgeH, borderPaint)

            // PARENTAL
            textBlackPaint.textSize = badgeH * 0.30f
            textBlackPaint.textAlign = AndroidPaint.Align.CENTER
            drawText("PARENTAL", badgeX + badgeW / 2f, badgeY + badgeH * 0.35f, textBlackPaint)

            // ADVISORY
            textBlackPaint.textSize = badgeH * 0.34f
            drawText("ADVISORY", badgeX + badgeW / 2f, badgeY + badgeH * 0.68f, textBlackPaint)

            // EXPLICIT CONTENT
            val subPaint = AndroidPaint().apply {
                color = android.graphics.Color.BLACK
                isAntiAlias = true
                textSize = badgeH * 0.18f
                textAlign = AndroidPaint.Align.CENTER
                this.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            drawText("EXPLICIT CONTENT", badgeX + badgeW / 2f, badgeY + badgeH * 0.90f, subPaint)
        }

        // 6. Hi-Res Audio Badge (Top-Right)
        if (data.showHiResAudio) {
            val hrW = canvasW * 0.18f
            val hrH = hrW * 0.65f
            val hrX = canvasW * 0.92f - hrW
            val hrY = canvasH * 0.08f

            val goldPaint = AndroidPaint().apply {
                color = android.graphics.Color.argb(220, 255, 215, 0)
                style = AndroidPaint.Style.STROKE
                strokeWidth = 2.5f
            }
            drawRoundRect(RectF(hrX, hrY, hrX + hrW, hrY + hrH), 6f, 6f, goldPaint)

            val hrTextPaint = AndroidPaint().apply {
                color = android.graphics.Color.argb(230, 255, 215, 0)
                isAntiAlias = true
                textSize = hrH * 0.45f
                this.typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
                textAlign = AndroidPaint.Align.CENTER
            }
            drawText("HI-RES", hrX + hrW / 2f, hrY + hrH * 0.52f, hrTextPaint)

            val hrSub = AndroidPaint().apply {
                color = android.graphics.Color.argb(200, 255, 215, 0)
                isAntiAlias = true
                textSize = hrH * 0.30f
                this.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                textAlign = AndroidPaint.Align.CENTER
            }
            drawText("AUDIO", hrX + hrW / 2f, hrY + hrH * 0.88f, hrSub)
        }
    }
}

/**
 * Utility to render the Cover Art directly to a high-resolution Bitmap (1000x1000) for exporting.
 */
fun renderCoverArtToBitmap(data: CoverArtData, sizePx: Int = 1000): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    // Background
    val bgPaint = AndroidPaint().apply { isAntiAlias = true }
    if (data.solidColor != null) {
        bgPaint.color = data.solidColor.toArgb()
        canvas.drawRect(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), bgPaint)
    } else {
        val shader = android.graphics.LinearGradient(
            0f, 0f, sizePx.toFloat(), sizePx.toFloat(),
            data.gradientColors.map { it.toArgb() }.toIntArray(),
            null,
            android.graphics.Shader.TileMode.CLAMP
        )
        bgPaint.shader = shader
        canvas.drawRect(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), bgPaint)
    }

    // Vinyl lines
    if (data.texture == CoverTexture.VINYL_GROOVE) {
        val linePaint = AndroidPaint().apply {
            color = android.graphics.Color.argb(12, 255, 255, 255)
            style = AndroidPaint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }
        for (r in (sizePx * 0.25f).toInt()..(sizePx * 0.7f).toInt() step (sizePx * 0.04f).toInt()) {
            canvas.drawCircle(sizePx / 2f, sizePx / 2f, r.toFloat(), linePaint)
        }
    }

    val sz = sizePx.toFloat()
    val typeface = when (data.font) {
        CoverArtFont.MODERN_BOLD -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        CoverArtFont.ELEGANT_SERIF -> Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        CoverArtFont.URBAN_STREET -> Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        CoverArtFont.CYBER_MONO -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    val titlePaint = AndroidPaint().apply {
        isAntiAlias = true
        color = data.textColor.toArgb()
        textSize = sz * (data.titleSizeSp / 360f)
        this.typeface = typeface
        setShadowLayer(10f, 3f, 5f, android.graphics.Color.argb(180, 0, 0, 0))
    }

    val artistPaint = AndroidPaint().apply {
        isAntiAlias = true
        color = data.accentColor.toArgb()
        textSize = sz * (data.artistSizeSp / 360f)
        this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        setShadowLayer(8f, 2f, 4f, android.graphics.Color.argb(160, 0, 0, 0))
    }

    val genrePaint = AndroidPaint().apply {
        isAntiAlias = true
        color = android.graphics.Color.argb(210, 255, 255, 255)
        textSize = sz * 0.032f
        this.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        letterSpacing = 0.15f
    }

    canvas.drawText(data.genreText.uppercase(), sz * 0.08f, sz * 0.12f, genrePaint)
    canvas.drawText(data.title, sz * 0.08f, sz * 0.68f, titlePaint)
    canvas.drawText(data.artist, sz * 0.08f, sz * 0.76f, artistPaint)

    // Parental Advisory
    if (data.showParentalAdvisory) {
        val badgeW = sz * 0.28f
        val badgeH = badgeW * 0.58f
        val badgeX = sz * 0.92f - badgeW
        val badgeY = sz * 0.92f - badgeH

        val bgP = AndroidPaint().apply { color = android.graphics.Color.WHITE }
        val strokeP = AndroidPaint().apply {
            color = android.graphics.Color.BLACK
            style = AndroidPaint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRect(badgeX, badgeY, badgeX + badgeW, badgeY + badgeH, bgP)
        canvas.drawRect(badgeX, badgeY, badgeX + badgeW, badgeY + badgeH, strokeP)

        val textP = AndroidPaint().apply {
            color = android.graphics.Color.BLACK
            isAntiAlias = true
            textAlign = AndroidPaint.Align.CENTER
        }
        textP.textSize = badgeH * 0.30f
        textP.typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
        canvas.drawText("PARENTAL", badgeX + badgeW / 2f, badgeY + badgeH * 0.35f, textP)

        textP.textSize = badgeH * 0.34f
        canvas.drawText("ADVISORY", badgeX + badgeW / 2f, badgeY + badgeH * 0.68f, textP)

        val subP = AndroidPaint().apply {
            color = android.graphics.Color.BLACK
            isAntiAlias = true
            textSize = badgeH * 0.18f
            textAlign = AndroidPaint.Align.CENTER
            this.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("EXPLICIT CONTENT", badgeX + badgeW / 2f, badgeY + badgeH * 0.90f, subP)
    }

    return bitmap
}
