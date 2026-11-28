/*
 * SPDX-FileCopyrightText: 2024-2026 The LibreMobileOS Foundation
 * SPDX-License-Identifier: Apache-2.0
 */

package com.libremobileos.clock

import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A lightweight clock picker thumbnail which renders the clock's font itself.
 *
 * The picker applies a foreground color filter to the thumbnail, so this drawable intentionally
 * paints opaque glyphs on a transparent background and lets the host tint them for the selected
 * and unselected states.
 */
class ClockFontThumbnailDrawable(
    private val resources: Resources,
    typeface: Typeface,
) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        color = Color.BLACK
        textAlign = Paint.Align.CENTER
        fontFeatureSettings = "tnum"
    }

    private var drawableAlpha = 255
    private var drawableColorFilter: ColorFilter? = null

    private val intrinsicSize =
        (THUMBNAIL_SIZE_DP * resources.displayMetrics.density).roundToInt()

    override fun draw(canvas: Canvas) {
        val bounds = bounds
        if (bounds.width() <= 0 || bounds.height() <= 0) {
            return
        }

        paint.alpha = drawableAlpha
        paint.colorFilter = drawableColorFilter

        paint.textSize = REFERENCE_TEXT_SIZE
        val maxTextWidth = max(paint.measureText(TEXT_TOP), paint.measureText(TEXT_BOTTOM))
        val referenceMetrics = paint.fontMetrics
        val referenceLineHeight = referenceMetrics.descent - referenceMetrics.ascent

        val maxWidth = bounds.width() * 0.78f
        val maxHeight = bounds.height() * 0.82f
        val scale = min(
            if (maxTextWidth > 0f) maxWidth / maxTextWidth else 1f,
            if (referenceLineHeight > 0f) maxHeight / (referenceLineHeight * 2f) else 1f,
        )
        paint.textSize = REFERENCE_TEXT_SIZE * scale

        val metrics = paint.fontMetrics
        val lineHeight = metrics.descent - metrics.ascent
        val totalHeight = lineHeight * 2f
        val centerX = bounds.exactCenterX()
        val firstBaseline = bounds.exactCenterY() - totalHeight / 2f - metrics.ascent
        val secondBaseline = firstBaseline + lineHeight

        canvas.drawText(TEXT_TOP, centerX, firstBaseline, paint)
        canvas.drawText(TEXT_BOTTOM, centerX, secondBaseline, paint)
    }

    override fun setAlpha(alpha: Int) {
        if (drawableAlpha == alpha) {
            return
        }

        drawableAlpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        if (drawableColorFilter == colorFilter) {
            return
        }

        drawableColorFilter = colorFilter
        invalidateSelf()
    }

    @Suppress("DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    override fun getIntrinsicWidth(): Int = intrinsicSize

    override fun getIntrinsicHeight(): Int = intrinsicSize

    private companion object {
        const val THUMBNAIL_SIZE_DP = 96
        const val REFERENCE_TEXT_SIZE = 100f
        const val TEXT_TOP = "12"
        const val TEXT_BOTTOM = "34"
    }
}
