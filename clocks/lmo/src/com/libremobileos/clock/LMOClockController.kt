/*
 * SPDX-FileCopyrightText: 2022 The Android Open Source Project
 * SPDX-FileCopyrightText: 2024-2026 The LibreMobileOS Foundation
 * SPDX-License-Identifier: Apache-2.0
 */
package com.libremobileos.clock

import com.android.systemui.clocks.handwritten.R
import android.content.Context
import android.graphics.Color
import android.icu.text.NumberFormat
import android.icu.util.TimeZone as IcuTimeZone
import android.util.TypedValue
import com.android.systemui.customization.clocks.view.DefaultClockFaceLayout
import com.android.systemui.log.core.MessageBuffer
import com.android.systemui.plugins.keyguard.VRect
import com.android.systemui.plugins.keyguard.data.model.AlarmData
import com.android.systemui.plugins.keyguard.data.model.WeatherData
import com.android.systemui.plugins.keyguard.data.model.ZenData
import com.android.systemui.plugins.keyguard.ui.clocks.ClockAnimations
import com.android.systemui.plugins.keyguard.ui.clocks.ClockAxisStyle
import com.android.systemui.plugins.keyguard.ui.clocks.ClockConfig
import com.android.systemui.plugins.keyguard.ui.clocks.ClockController
import com.android.systemui.plugins.keyguard.ui.clocks.ClockEventListeners
import com.android.systemui.plugins.keyguard.ui.clocks.ClockEvents
import com.android.systemui.plugins.keyguard.ui.clocks.ClockFaceConfig
import com.android.systemui.plugins.keyguard.ui.clocks.ClockFaceController
import com.android.systemui.plugins.keyguard.ui.clocks.ClockFaceEvents
import com.android.systemui.plugins.keyguard.ui.clocks.ClockMessageBuffers
import com.android.systemui.plugins.keyguard.ui.clocks.ClockPositionAnimationArgs
import com.android.systemui.plugins.keyguard.ui.clocks.ClockSettings
import com.android.systemui.plugins.keyguard.ui.clocks.ThemeConfig
import com.android.systemui.plugins.keyguard.ui.clocks.TimeFormatKind
import java.io.PrintWriter
import java.util.Locale

/**
 * Controls the default clock visuals.
 *
 * This serves as an adapter between the clock interface and the AnimatableClockView used by the
 * existing lockscreen clock.
 */
class LMOClockController(
    private val clockId: String,
    private val hostCtx: Context,
    private val pluginCtx: Context,
    private val settings: ClockSettings?,
    messageBuffers: ClockMessageBuffers? = null,
) : ClockController {
    override val smallClock: DefaultClockFaceController
    override val largeClock: DefaultClockFaceController
    private val clocks: List<AnimatableClockView>

    private val resources = pluginCtx.resources

    private val burmeseNf = NumberFormat.getInstance(Locale.forLanguageTag("my"))
    private val burmeseNumerals = burmeseNf.format(FORMAT_NUMBER.toLong())
    private val burmeseLineSpacing =
        resources.getFloat(R.dimen.lmo_keyguard_clock_line_spacing_scale_burmese)
    private val defaultLineSpacing by lazy {
        resources.getFloat(LMOClockCatalog.lineSpacingRes(clockId))
    }

    override val eventListeners = ClockEventListeners()

    override val events: DefaultClockEvents
    override val config: ClockConfig by lazy {
        ClockConfig(
            clockId,
            pluginCtx.getString(LMOClockCatalog.nameRes(clockId)),
            pluginCtx.getString(LMOClockCatalog.descriptionRes(clockId)),
        )
    }

    init {
        smallClock =
            DefaultClockFaceController(
                AnimatableClockView.getSmallClockView(pluginCtx, clockId),
                settings?.seedColor,
                messageBuffers?.smallClockMessageBuffer,
            )
        largeClock =
            DefaultClockFaceController(
                AnimatableClockView.getLargeClockView(pluginCtx, clockId),
                settings?.seedColor,
                messageBuffers?.largeClockMessageBuffer,
            )
        clocks = listOf(smallClock.view, largeClock.view)
        val aodStyle = LMOClockCatalog.aodStyle(clockId)
        clocks.forEach { it.configureAodStyle(aodStyle) }

        smallClock.animations = DefaultClockAnimations(smallClock.view, 0f, 0f)
        largeClock.animations = DefaultClockAnimations(largeClock.view, 0f, 0f)

        events = DefaultClockEvents()
        events.onLocaleChanged(Locale.getDefault())
    }

    override fun initialize(isDarkTheme: Boolean, dozeFraction: Float, foldFraction: Float) {
        largeClock.animations = DefaultClockAnimations(largeClock.view, dozeFraction, foldFraction)
        smallClock.animations = DefaultClockAnimations(smallClock.view, dozeFraction, foldFraction)

        events.onTimeZoneChanged(IcuTimeZone.getDefault())

        smallClock.run {
            events.onThemeChanged(theme.copy(isDarkTheme = isDarkTheme))
            animations.doze(dozeFraction)
            animations.fold(foldFraction)
            events.onTimeTick()
        }

        largeClock.run {
            events.onThemeChanged(theme.copy(isDarkTheme = isDarkTheme))
            animations.doze(dozeFraction)
            animations.fold(foldFraction)
            events.onTimeTick()
        }
    }

    inner class DefaultClockFaceController(
        override val view: AnimatableClockView,
        seedColor: Int?,
        messageBuffer: MessageBuffer?,
    ) : ClockFaceController {
        // MAGENTA is a placeholder, and will be assigned correctly in initialize
        private var currentColor = seedColor ?: Color.MAGENTA

        override val config = ClockFaceConfig()
        override var theme = ThemeConfig(true, seedColor)
        override val layout = DefaultClockFaceLayout(view)

        override lateinit var animations: DefaultClockAnimations
            internal set

        init {
            view.setColors(theme.getAodColor(hostCtx), currentColor)
            messageBuffer?.let { view.messageBuffer = it }
        }

        override val events =
            object : ClockFaceEvents {
                override fun onTimeTick() = view.refreshTime()

                override fun onThemeChanged(theme: ThemeConfig) {
                    this@DefaultClockFaceController.theme = theme

                    val color = theme.getDefaultColor(hostCtx)
                    val colorChanged = currentColor != color
                    currentColor = color
                    view.setColors(theme.getAodColor(hostCtx), color)
                    if (colorChanged && !animations.dozeState.isActive) {
                        view.animateColorChange()
                    }
                }

                override fun onTargetRegionChanged(targetRegion: VRect) {}

                override fun onFontSettingChanged(fontSizePx: Float) {
                    view.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSizePx)
                }

                override fun onSecondaryDisplayChanged(onSecondaryDisplay: Boolean) {}
            }
    }

    inner class DefaultClockEvents : ClockEvents {
        private var formatKind = TimeFormatKind.getFromContext(hostCtx)

        override fun onTimeFormatChanged(formatKind: TimeFormatKind) {
            this.formatKind = formatKind
            clocks.forEach { it.refreshFormat(formatKind == TimeFormatKind.FULL_DAY) }
        }

        override fun onTimeZoneChanged(timeZone: IcuTimeZone) =
            clocks.forEach {
                it.onTimeZoneChanged(java.util.TimeZone.getTimeZone(timeZone.getID()))
            }

        override fun onLocaleChanged(locale: Locale) {
            val nf = NumberFormat.getInstance(locale)
            if (nf.format(FORMAT_NUMBER.toLong()) == burmeseNumerals) {
                clocks.forEach { it.setLineSpacingScale(burmeseLineSpacing) }
            } else {
                clocks.forEach { it.setLineSpacingScale(defaultLineSpacing) }
            }

            clocks.forEach { it.refreshFormat(formatKind == TimeFormatKind.FULL_DAY) }
        }

        override fun onWeatherDataChanged(data: WeatherData) {}

        override fun onAlarmDataChanged(data: AlarmData) {}

        override fun onZenDataChanged(data: ZenData) {}
    }

    inner class DefaultClockAnimations(
        val view: AnimatableClockView,
        dozeFraction: Float,
        foldFraction: Float,
    ) : ClockAnimations {
        internal val dozeState = AnimationState(dozeFraction)
        private val foldState = AnimationState(foldFraction)

        init {
            view.setAodFraction(dozeState.fraction)
            if (foldState.isActive) {
                view.animateFoldAppear(false)
            } else {
                view.animateDoze(dozeState.isActive, false)
            }
        }

        override fun enter() {
            if (!dozeState.isActive) {
                view.animateAppearOnLockscreen()
            }
        }

        override fun charge() = view.animateCharge { dozeState.isActive }

        override fun fold(fraction: Float) {
            val (hasChanged, hasJumped) = foldState.update(fraction)
            if (hasChanged) {
                view.animateFoldAppear(!hasJumped)
            }
        }

        override fun doze(fraction: Float) {
            val (hasChanged, hasJumped) = dozeState.update(fraction)
            view.setAodFraction(dozeState.fraction)
            if (hasChanged) {
                view.animateDoze(dozeState.isActive, !hasJumped)
            }
        }

        override fun onPickerCarouselSwiping(swipingFraction: Float) {
            view.translationY = 0.5f * view.bottom * (1 - swipingFraction)
        }

        override fun onPositionAnimated(anim: ClockPositionAnimationArgs) {}

        override fun onFidgetTap(x: Float, y: Float) {}

        override fun onFontAxesChanged(style: ClockAxisStyle) {}
    }

    class AnimationState(var fraction: Float) {
        var isActive: Boolean = fraction > 0.5f

        fun update(newFraction: Float): Pair<Boolean, Boolean> {
            if (newFraction == fraction) {
                return Pair(isActive, false)
            }
            val wasActive = isActive
            val hasJumped =
                (fraction == 0f && newFraction == 1f) || (fraction == 1f && newFraction == 0f)
            isActive = newFraction > fraction
            fraction = newFraction
            return Pair(wasActive != isActive, hasJumped)
        }
    }

    override fun dump(pw: PrintWriter) {
        pw.print("smallClock=")
        smallClock.view.dump(pw)

        pw.print("largeClock=")
        largeClock.view.dump(pw)
    }

    companion object {
        private const val FORMAT_NUMBER = 1234567890
    }
}
