/*
 * SPDX-FileCopyrightText: 2021 The Android Open Source Project
 * SPDX-FileCopyrightText: 2024-2026 The LibreMobileOS Foundation
 * SPDX-License-Identifier: Apache-2.0
 */

package com.libremobileos.clock

import com.android.systemui.clocks.handwritten.R
import android.animation.TimeInterpolator
import android.annotation.ColorInt
import android.annotation.IntRange
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.text.Layout
import android.text.TextUtils
import android.text.format.DateFormat
import android.util.AttributeSet
import android.util.TypedValue.COMPLEX_UNIT_PX
import android.view.Gravity
import android.view.View
import android.view.View.MeasureSpec.EXACTLY
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.android.app.animation.Interpolators
import com.android.internal.annotations.VisibleForTesting
import com.android.systemui.animation.TextAnimator
import com.android.systemui.animation.TextAnimatorListener
import com.android.systemui.animation.TypefaceVariantCacheImpl
import com.android.systemui.customization.clocks.ClockLogger
import com.android.systemui.customization.clocks.ClockLogger.Companion.escapeTime
import com.android.systemui.log.LogcatOnlyMessageBuffer
import com.android.systemui.log.core.LogLevel
import com.android.systemui.log.core.MessageBuffer
import com.android.systemui.plugins.keyguard.VMeasurePoint
import com.android.systemui.plugins.keyguard.ui.clocks.ClockViewIds
import java.io.PrintWriter
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.min

/**
 * Displays the time with the hour positioned above the minutes (ie: 09 above 30 is 9:30). The
 * time's text color is a gradient that changes its colors based on its controller.
 */
@SuppressLint("AppCompatCustomView")
class AnimatableClockView
@JvmOverloads
constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : TextView(context, attrs, defStyleAttr, defStyleRes) {
    // To protect us from issues from this being null while the TextView constructor is running, we
    // implement the get method and ensure a value is returned before initialization is complete.
    private var logger = DEFAULT_LOGGER
        get() = field ?: DEFAULT_LOGGER

    var messageBuffer: MessageBuffer
        get() = logger.buffer
        set(value) {
            logger = ClockLogger(this, value, TAG)
        }

    private val time = Calendar.getInstance()

    private var dozingWeightInternal: Int
    private var lockScreenWeightInternal: Int
    private var isSingleLineInternal: Boolean

    private var format: CharSequence? = null
    private var descFormat: CharSequence? = null
    private var lastUse24HourFormat = DateFormat.is24HourFormat(context)

    @ColorInt private var dozingColor = 0
    @ColorInt private var lockScreenColor = 0

    private var lineSpacingScale = 1f
    private var aodFraction = 0f
    private var aodMode = AodMode.FILLED
    private var aodOutlineWidthFactor = 0.025f
    private var chargeAnimationDelay: Int
    private var textAnimator: TextAnimator? = null
    private var onTextAnimatorInitialized: ((TextAnimator) -> Unit)? = null
    private var centerVertically = false

    // last text size which is not constrained by view height
    private var lastUnconstrainedTextSize: Float = Float.MAX_VALUE

    @VisibleForTesting
    var textAnimatorFactory: (Layout, () -> Unit) -> TextAnimator = { layout, invalidateCb ->
        val cache = TypefaceVariantCacheImpl(layout.paint.typeface, NUM_CLOCK_FONT_ANIMATION_STEPS)
        TextAnimator(
            layout,
            cache,
            object : TextAnimatorListener {
                override fun onInvalidate() = invalidateCb()
            },
        )
    }

    // Used by screenshot tests to provide stability
    @VisibleForTesting var isAnimationEnabled: Boolean = true
    @VisibleForTesting var timeOverrideInMillis: Long? = null

    val dozingWeight: Int
        get() = if (useBoldedVersion()) dozingWeightInternal + 100 else dozingWeightInternal

    val lockScreenWeight: Int
        get() = if (useBoldedVersion()) lockScreenWeightInternal + 100 else lockScreenWeightInternal

    /**
     * The number of pixels below the baseline. For fonts that support languages such as Burmese,
     * this space can be significant and should be accounted for when computing layout.
     */
    val bottom: Float
        get() = paint?.fontMetrics?.bottom ?: 0f

    init {
        val animatableClockViewAttributes =
            context.obtainStyledAttributes(
                attrs,
                R.styleable.AnimatableClockView,
                defStyleAttr,
                defStyleRes,
            )

        try {
            dozingWeightInternal =
                animatableClockViewAttributes.getInt(
                    R.styleable.AnimatableClockView_dozeWeight,
                    /* default = */ 100,
                )
            lockScreenWeightInternal =
                animatableClockViewAttributes.getInt(
                    R.styleable.AnimatableClockView_lockScreenWeight,
                    /* default = */ 300,
                )
            chargeAnimationDelay =
                animatableClockViewAttributes.getInt(
                    R.styleable.AnimatableClockView_chargeAnimationDelay,
                    /* default = */ 200,
                )
        } finally {
            animatableClockViewAttributes.recycle()
        }

        val textViewAttributes =
            context.obtainStyledAttributes(
                attrs,
                android.R.styleable.TextView,
                defStyleAttr,
                defStyleRes,
            )

        try {
            isSingleLineInternal =
                textViewAttributes.getBoolean(
                    android.R.styleable.TextView_singleLine,
                    /* default = */ false,
                )
        } finally {
            textViewAttributes.recycle()
        }

        refreshFormat()
    }

    override fun onAttachedToWindow() {
        logger.d("onAttachedToWindow")
        super.onAttachedToWindow()
        refreshFormat()
    }

    /** Whether to use a bolded version based on the user specified fontWeightAdjustment. */
    fun useBoldedVersion(): Boolean {
        // "Bold text" fontWeightAdjustment is 300.
        return resources.configuration.fontWeightAdjustment > 100
    }

    fun refreshTime() {
        time.timeInMillis = timeOverrideInMillis ?: System.currentTimeMillis()
        contentDescription = DateFormat.format(descFormat, time)
        val formattedText = DateFormat.format(format, time)
        logger.d("refreshTime: new formattedText=${escapeTime(formattedText?.toString() ?: "null")}")

        // Setting text actually triggers a layout pass in TextView (because the text view is set to
        // wrap_content width and TextView always relayouts for this). This avoids needless relayout
        // if the text didn't actually change.
        if (TextUtils.equals(text, formattedText)) {
            return
        }

        text = formattedText
        logger.d("refreshTime: done setting new time text to: ${escapeTime(formattedText?.toString() ?: "null")}")

        // Because the TextLayout may mutate under the hood as a result of the new text, we notify
        // the TextAnimator that it may have changed and request a measure/layout. A crash will
        // occur on the next invocation of setTextStyle if the layout is mutated without being
        // notified TextInterpolator being notified.
        if (layout != null) {
            textAnimator?.updateLayout(layout)
            logger.d("refreshTime: done updating textAnimator layout")
        }

        requestLayout()
        logger.d("refreshTime: after requestLayout")
    }

    fun onTimeZoneChanged(timeZone: TimeZone?) {
        logger.d("onTimeZoneChanged(${timeZone?.toString() ?: "null"})")
        time.timeZone = timeZone
        refreshFormat()
    }

    override fun setTextSize(type: Int, size: Float) {
        super.setTextSize(type, size)
        lastUnconstrainedTextSize = if (type == COMPLEX_UNIT_PX) size else Float.MAX_VALUE
    }

    @SuppressLint("DrawAllocation")
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        logger.onMeasure(VMeasurePoint.fromSpecs(widthMeasureSpec, heightMeasureSpec))

        if (
            !isSingleLineInternal &&
                View.MeasureSpec.getMode(heightMeasureSpec) == EXACTLY &&
                textSize > 0f &&
                lineSpacingScale > 0f
        ) {
            // Fit two lines using the same multiplier that Layout applies. A plain height / 2
            // cap overflows when the font's line height or line spacing is greater than 1.
            val fontMetrics = paint.fontMetrics
            val lineHeightRatio = (fontMetrics.descent - fontMetrics.ascent) / textSize
            val totalLineHeightRatio = 2f * lineSpacingScale * lineHeightRatio
            if (totalLineHeightRatio > 0f) {
                // Call straight into TextView.setTextSize to avoid setting
                // lastUnconstrainedTextSize.
                val size =
                    min(
                        lastUnconstrainedTextSize,
                        View.MeasureSpec.getSize(heightMeasureSpec) / totalLineHeightRatio,
                    )
                super.setTextSize(COMPLEX_UNIT_PX, size)
            }
        }

        if (isSingleLineInternal && lastUnconstrainedTextSize != Float.MAX_VALUE) {
            // Wide fonts make the small clock take most of the screen width, which pushes the
            // date and weather next to it off screen. Shrink it to a fraction of the display
            // width, measured against the widest time so the size does not change every minute.
            val maxWidth = resources.displayMetrics.widthPixels * SMALL_CLOCK_MAX_WIDTH_FRACTION
            val measurePaint = Paint(paint).apply { textSize = lastUnconstrainedTextSize }
            val widestTime = SMALL_CLOCK_REFERENCE_TIMES.maxOf { measurePaint.measureText(it) }
            val size =
                if (widestTime > maxWidth) {
                    lastUnconstrainedTextSize * maxWidth / widestTime
                } else {
                    lastUnconstrainedTextSize
                }
            // Call straight into TextView.setTextSize to avoid setting lastUnconstrainedTextSize.
            super.setTextSize(COMPLEX_UNIT_PX, size)
        }

        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        textAnimator?.let { animator -> animator.updateLayout(layout, textSize) }
            ?: run {
                textAnimator =
                    textAnimatorFactory(layout, ::invalidate).also {
                        onTextAnimatorInitialized?.invoke(it)
                        onTextAnimatorInitialized = null
                    }
            }
    }

    override fun onDraw(canvas: Canvas) {
        val textLayout = layout
        val verticalOffset =
            if (centerVertically && textLayout != null) {
                (height - textLayout.height) / 2f
            } else {
                0f
            }

        if (verticalOffset != 0f) {
            canvas.save()
            canvas.translate(0f, verticalOffset)
        }

        logger.onDraw("$text")
        // intentionally doesn't call super.onDraw here or else the text will be rendered twice
        drawClockText(canvas)

        if (verticalOffset != 0f) {
            canvas.restore()
        }
    }

    override fun invalidate() {
        logger.invalidate()
        super.invalidate()
    }

    override fun onTextChanged(
        text: CharSequence,
        start: Int,
        lengthBefore: Int,
        lengthAfter: Int,
    ) {
        logger.d("onTextChanged(${escapeTime("$text")})")
        super.onTextChanged(text, start, lengthBefore, lengthAfter)
    }

    fun setLineSpacingScale(scale: Float) {
        lineSpacingScale = scale
        setLineSpacing(0f, lineSpacingScale)
    }

    fun setColors(@ColorInt dozingColor: Int, lockScreenColor: Int) {
        this.dozingColor = dozingColor
        this.lockScreenColor = lockScreenColor
    }

    fun configureAodStyle(style: AodStyle) {
        aodMode = style.mode
        aodOutlineWidthFactor = style.outlineWidthFactor
        invalidate()
    }

    fun setAodFraction(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        if (aodFraction == clamped) {
            return
        }

        aodFraction = clamped
        invalidate()
    }

    private fun drawClockText(canvas: Canvas) {
        val animator = textAnimator ?: return
        if (aodMode == AodMode.OUTLINE && aodFraction > 0f) {
            if (aodFraction < 1f) {
                drawTextPass(canvas, animator, Paint.Style.FILL, 1f - aodFraction)
            }
            drawTextPass(canvas, animator, Paint.Style.STROKE, aodFraction)
        } else {
            drawTextPass(canvas, animator, Paint.Style.FILL, 1f)
        }
    }

    private fun drawTextPass(
        canvas: Canvas,
        animator: TextAnimator,
        style: Paint.Style,
        opacity: Float,
    ) {
        if (opacity <= 0f) {
            return
        }

        val interpolator = animator.textInterpolator
        val basePaint = interpolator.basePaint
        val targetPaint = interpolator.targetPaint
        val savedBaseStyle = basePaint.style
        val savedTargetStyle = targetPaint.style
        val savedBaseStrokeWidth = basePaint.strokeWidth
        val savedTargetStrokeWidth = targetPaint.strokeWidth
        val savedBaseColor = basePaint.color
        val savedTargetColor = targetPaint.color
        try {
            val strokeWidth =
                if (style == Paint.Style.STROKE) textSize * aodOutlineWidthFactor else 0f
            basePaint.style = style
            targetPaint.style = style
            basePaint.strokeWidth = strokeWidth
            targetPaint.strokeWidth = strokeWidth
            basePaint.color = scaleAlpha(savedBaseColor, opacity)
            targetPaint.color = scaleAlpha(savedTargetColor, opacity)
            if (style == Paint.Style.STROKE) {
                basePaint.strokeJoin = Paint.Join.ROUND
                targetPaint.strokeJoin = Paint.Join.ROUND
                basePaint.strokeCap = Paint.Cap.ROUND
                targetPaint.strokeCap = Paint.Cap.ROUND
            }
            animator.draw(canvas)
        } finally {
            basePaint.style = savedBaseStyle
            targetPaint.style = savedTargetStyle
            basePaint.strokeWidth = savedBaseStrokeWidth
            targetPaint.strokeWidth = savedTargetStrokeWidth
            basePaint.color = savedBaseColor
            targetPaint.color = savedTargetColor
        }
    }

    private fun scaleAlpha(color: Int, opacity: Float): Int {
        val alpha = (Color.alpha(color) * opacity).toInt().coerceIn(0, 255)
        return Color.argb(
            alpha,
            Color.red(color),
            Color.green(color),
            Color.blue(color),
        )
    }

    fun animateColorChange() {
        logger.d("animateColorChange")
        setTextStyle(
            weight = lockScreenWeight,
            color = null, /* using current color */
            animate = false,
            interpolator = null,
            duration = 0,
            delay = 0,
            onAnimationEnd = null,
        )
        setTextStyle(
            weight = lockScreenWeight,
            color = lockScreenColor,
            animate = true,
            interpolator = null,
            duration = COLOR_ANIM_DURATION,
            delay = 0,
            onAnimationEnd = null,
        )
    }

    fun animateAppearOnLockscreen() {
        logger.d("animateAppearOnLockscreen")
        setTextStyle(
            weight = dozingWeight,
            color = lockScreenColor,
            animate = false,
            interpolator = null,
            duration = 0,
            delay = 0,
            onAnimationEnd = null,
        )
        setTextStyle(
            weight = lockScreenWeight,
            color = lockScreenColor,
            animate = true,
            duration = APPEAR_ANIM_DURATION,
            interpolator = Interpolators.EMPHASIZED_DECELERATE,
            delay = 0,
            onAnimationEnd = null,
        )
    }

    fun animateFoldAppear(animate: Boolean = true) {
        if (textAnimator == null) {
            return
        }

        logger.d("animateFoldAppear")
        setTextStyle(
            weight = lockScreenWeightInternal,
            color = lockScreenColor,
            animate = false,
            interpolator = null,
            duration = 0,
            delay = 0,
            onAnimationEnd = null,
        )
        setTextStyle(
            weight = dozingWeightInternal,
            color = dozingColor,
            animate = animate,
            interpolator = Interpolators.EMPHASIZED_DECELERATE,
            duration = ANIMATION_DURATION_FOLD_TO_AOD.toLong(),
            delay = 0,
            onAnimationEnd = null,
        )
    }

    fun animateCharge(isDozing: () -> Boolean) {
        // Skip charge animation if dozing animation is already playing.
        if (textAnimator == null || textAnimator!!.isRunning) {
            return
        }

        logger.animateCharge()
        val startAnimPhase2 = Runnable {
            setTextStyle(
                weight = if (isDozing()) dozingWeight else lockScreenWeight,
                color = null,
                animate = true,
                interpolator = null,
                duration = CHARGE_ANIM_DURATION_PHASE_1,
                delay = 0,
                onAnimationEnd = null,
            )
        }
        setTextStyle(
            weight = if (isDozing()) lockScreenWeight else dozingWeight,
            color = null,
            animate = true,
            interpolator = null,
            duration = CHARGE_ANIM_DURATION_PHASE_0,
            delay = chargeAnimationDelay.toLong(),
            onAnimationEnd = startAnimPhase2,
        )
    }

    fun animateDoze(isDozing: Boolean, animate: Boolean) {
        logger.animateDoze(isDozing, animate)
        setTextStyle(
            weight = if (isDozing) dozingWeight else lockScreenWeight,
            color = if (isDozing) dozingColor else lockScreenColor,
            animate = animate,
            interpolator = null,
            duration = DOZE_ANIM_DURATION,
            delay = 0,
            onAnimationEnd = null,
        )
    }

    /**
     * Set text style with an optional animation.
     * - By passing -1 to weight, the view preserves its current weight.
     * - By passing -1 to textSize, the view preserves its current text size.
     * - By passing null to color, the view preserves its current color.
     *
     * @param weight text weight.
     * @param textSize font size.
     * @param animate true to animate the text style change, otherwise false.
     */
    private fun setTextStyle(
        @IntRange(from = 0, to = 1000) weight: Int,
        color: Int?,
        animate: Boolean,
        interpolator: TimeInterpolator?,
        duration: Long,
        delay: Long,
        onAnimationEnd: Runnable?,
    ) {
        val style = TextAnimator.Style(fVar = "'wght' $weight", color = color)
        val animation =
            TextAnimator.Animation(
                animate = animate && isAnimationEnabled,
                duration = duration,
                interpolator = interpolator ?: Interpolators.LINEAR,
                startDelay = delay,
                onAnimationEnd = onAnimationEnd,
            )
        textAnimator?.let { it.setTextStyle(style, animation) }
            ?: run {
                // when the text animator is set, update its start values
                onTextAnimatorInitialized = { textAnimator ->
                    textAnimator.setTextStyle(style, animation.copy(animate = false))
                }
            }
    }

    fun refreshFormat() = refreshFormat(lastUse24HourFormat)

    fun refreshFormat(use24HourFormat: Boolean) {
        lastUse24HourFormat = use24HourFormat
        Patterns.update(context)

        format =
            when {
                isSingleLineInternal && use24HourFormat -> Patterns.sClockView24
                !isSingleLineInternal && use24HourFormat -> DOUBLE_LINE_FORMAT_24_HOUR
                isSingleLineInternal && !use24HourFormat -> Patterns.sClockView12
                else -> DOUBLE_LINE_FORMAT_12_HOUR
            }
        logger.d("refreshFormat(${escapeTime(format?.toString() ?: "null")})")
        descFormat = if (use24HourFormat) Patterns.sClockView24 else Patterns.sClockView12
        refreshTime()
    }

    fun dump(pw: PrintWriter) {
        pw.println("$this")
        pw.println("    alpha=$alpha")
        pw.println("    measuredWidth=$measuredWidth")
        pw.println("    measuredHeight=$measuredHeight")
        pw.println("    singleLineInternal=$isSingleLineInternal")
        pw.println("    currText=$text")
        pw.println("    currTimeContextDesc=$contentDescription")
        pw.println("    dozingWeightInternal=$dozingWeightInternal")
        pw.println("    lockScreenWeightInternal=$lockScreenWeightInternal")
        pw.println("    dozingColor=$dozingColor")
        pw.println("    lockScreenColor=$lockScreenColor")
        pw.println("    time=$time")
        pw.println("    aodFraction=$aodFraction")
        pw.println("    aodMode=$aodMode")
    }

    override fun onRtlPropertiesChanged(layoutDirection: Int) {
        textAlignment = TEXT_ALIGNMENT_CENTER
        super.onRtlPropertiesChanged(layoutDirection)
    }

    /**
     * DateFormat.getBestDateTimePattern is extremely expensive, and refresh is called often. This
     * is a cache optimization to ensure we only recompute the patterns when the inputs change.
     */
    private object Patterns {
        var sClockView12: String? = null
        var sClockView24: String? = null
        var sCacheKey: String? = null

        fun update(context: Context) {
            val locale = Locale.getDefault()
            val clockView12Skel = context.resources.getString(R.string.clock_12hr_format)
            val clockView24Skel = context.resources.getString(R.string.clock_24hr_format)
            val key = "$locale$clockView12Skel$clockView24Skel"
            if (key == sCacheKey) {
                return
            }

            sClockView12 =
                DateFormat.getBestDateTimePattern(locale, clockView12Skel).let {
                    // CLDR insists on adding an AM/PM indicator even though it wasn't in the format
                    // string. The following code removes the AM/PM indicator if we didn't want it.
                    if (!clockView12Skel.contains("a")) {
                        it.replace("a".toRegex(), "").trim { it <= ' ' }
                    } else it
                }

            sClockView24 = DateFormat.getBestDateTimePattern(locale, clockView24Skel)
            sCacheKey = key
        }
    }

    companion object {
        private val TAG = AnimatableClockView::class.simpleName!!
        private val DEFAULT_LOGGER = ClockLogger(null, LogcatOnlyMessageBuffer(LogLevel.DEBUG), TAG)

        const val ANIMATION_DURATION_FOLD_TO_AOD: Int = 600
        private const val DOUBLE_LINE_FORMAT_12_HOUR = "hh\nmm"
        private const val DOUBLE_LINE_FORMAT_24_HOUR = "HH\nmm"
        private const val DOZE_ANIM_DURATION: Long = 300
        private const val APPEAR_ANIM_DURATION: Long = 833
        private const val CHARGE_ANIM_DURATION_PHASE_0: Long = 500
        private const val CHARGE_ANIM_DURATION_PHASE_1: Long = 1000
        private const val COLOR_ANIM_DURATION: Long = 400
        private const val NUM_CLOCK_FONT_ANIMATION_STEPS = 30

        // Largest share of the display width the small clock may take, leaving room for the
        // date and weather next to it.
        private const val SMALL_CLOCK_MAX_WIDTH_FRACTION = 0.45f
        private val SMALL_CLOCK_REFERENCE_TIMES = listOf("00:00", "88:88", "22:22")

        fun getSmallClockView(context: Context, clockId: String): AnimatableClockView {
            return AnimatableClockView(context).apply {
                id = ClockViewIds.LOCKSCREEN_CLOCK_VIEW_SMALL
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.START
                )
                gravity = Gravity.START
                textAlignment = TEXT_ALIGNMENT_CENTER
                textSize = context.resources.getDimension(R.dimen.lmo_small_clock_text_size)
                lastUnconstrainedTextSize = textSize
                typeface = ResourcesCompat.getFont(context, LMOClockCatalog.fontRes(clockId))
                isElegantTextHeight = false
                fontFeatureSettings = "pnum"
                includeFontPadding = false
                isSingleLineInternal = true
                centerVertically = true
                chargeAnimationDelay = 350
                dozingWeightInternal = 200
                lockScreenWeightInternal = 400
            }
        }

        fun getLargeClockView(context: Context, clockId: String): AnimatableClockView {
            return AnimatableClockView(context).apply {
                id = ClockViewIds.LOCKSCREEN_CLOCK_VIEW_LARGE
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
                gravity = Gravity.CENTER_HORIZONTAL
                textAlignment = TEXT_ALIGNMENT_CENTER
                textSize = context.resources.getDimension(R.dimen.lmo_large_clock_text_size)
                lastUnconstrainedTextSize = textSize
                typeface = ResourcesCompat.getFont(context, LMOClockCatalog.fontRes(clockId))
                includeFontPadding = false
                fontFeatureSettings = "tnum"
                isElegantTextHeight = false
                isSingleLineInternal = false
                chargeAnimationDelay = 200
                dozingWeightInternal = 200
                lockScreenWeightInternal = 400
            }
        }
    }
}
