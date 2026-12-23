/*
 * SPDX-FileCopyrightText: 2022 The Android Open Source Project
 * SPDX-FileCopyrightText: 2024-2026 The LibreMobileOS Foundation
 * SPDX-License-Identifier: Apache-2.0
 */

package com.libremobileos.clock

import com.android.systemui.clocks.handwritten.R
import android.content.Context
import androidx.core.content.res.ResourcesCompat
import com.android.internal.annotations.Keep
import com.android.systemui.plugins.annotations.Requires
import com.android.systemui.plugins.keyguard.ui.clocks.ClockAssets
import com.android.systemui.plugins.keyguard.ui.clocks.ClockController
import com.android.systemui.plugins.keyguard.ui.clocks.ClockMessageBuffers
import com.android.systemui.plugins.keyguard.ui.clocks.ClockMetadata
import com.android.systemui.plugins.keyguard.ui.clocks.ClockPickerConfig
import com.android.systemui.plugins.keyguard.ui.clocks.ClockProviderEventListener
import com.android.systemui.plugins.keyguard.ui.clocks.ClockProviderPlugin
import com.android.systemui.plugins.keyguard.ui.clocks.ClockSettings
import java.util.concurrent.Executor

private val TAG = LMOClockProvider::class.simpleName

@Keep // Proguard should not remove this class as it's the plugin entrypoint
@Requires(target = ClockProviderPlugin::class, version = ClockProviderPlugin.VERSION)
class LMOClockProvider : ClockProviderPlugin {

    private var messageBuffers: ClockMessageBuffers? = null

    private lateinit var pluginContext: Context

    @Suppress("UNUSED_PARAMETER")
    override fun onCreate(sysuiCtx: Context, pluginCtx: Context) {
        pluginContext = pluginCtx
    }

    override fun initialize(
        bgExecutor: Executor,
        buffers: ClockMessageBuffers?,
        eventListener: ClockProviderEventListener,
    ) {
        messageBuffers = buffers
    }

    override fun getClocks(): List<ClockMetadata> = LMO_CLOCKS.map { ClockMetadata(it) }

    override fun createClock(
        ctx: Context,
        settings: ClockSettings,
        assets: ClockAssets?,
    ): ClockController {
        val clockId = settings.clockId
        if (clockId == null || !LMO_CLOCKS.contains(clockId)) {
            throw IllegalArgumentException("${settings.clockId} is unsupported by $TAG")
        }

        return LMOClockController(
            clockId,
            ctx,
            pluginContext,
            settings,
            messageBuffers,
        )
    }

    override fun getClockPickerConfig(settings: ClockSettings): ClockPickerConfig {
        val clockId = settings.clockId
        if (clockId == null || !LMO_CLOCKS.contains(clockId) ||
            !this::pluginContext.isInitialized
        ) {
            throw IllegalArgumentException("${settings.clockId} is unsupported by $TAG")
        }
        val typeface =
            ResourcesCompat.getFont(pluginContext, LMOClockCatalog.fontRes(clockId))
        val thumbnail =
            if (typeface != null) {
                ClockFontThumbnailDrawable(pluginContext.resources, typeface)
            } else {
                ResourcesCompat.getDrawable(
                    pluginContext.resources,
                    R.drawable.clock_default_thumbnail,
                    null
                ) ?: throw NullPointerException("Default clock thumbnail is null")
            }

        return ClockPickerConfig(
            clockId,
            pluginContext.getString(LMOClockCatalog.nameRes(clockId)),
            pluginContext.getString(LMOClockCatalog.descriptionRes(clockId)),
            thumbnail,
            isReactiveToTone = true,
            axes = emptyList(),
            presetConfig = null,
        )
    }
}
