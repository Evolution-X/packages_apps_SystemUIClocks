/*
 * SPDX-FileCopyrightText: 2024-2026 The LibreMobileOS Foundation
 * SPDX-License-Identifier: Apache-2.0
 */

package com.libremobileos.clock

import com.android.systemui.clocks.handwritten.R

// Replaced clocks keep their original ID strings so existing selections survive the font swap.
// The constant names reflect the replacement font.
const val MANROPE_CLOCK_ID = "AlbertSansClock"
const val OXANIUM_CLOCK_ID = "RidgeClock"
const val BODONI_MODA_CLOCK_ID = "BeautyClock"
const val DOTO_CLOCK_ID = "NothingDotClock"
const val CAVEAT_CLOCK_ID = "IndieFlowerClock"
const val COURIER_PRIME_CLOCK_ID = "SpecialEliteClock"
const val RUBIK_DOODLE_SHADOW_CLOCK_ID = "BungeeOutlineClock"
const val RUBIK_BEASTLY_CLOCK_ID = "MysteryQuestClock"
const val RUBIK_SCRIBBLE_CLOCK_ID = "CabinSketchClock"
const val RUBIK_MARKER_HATCH_CLOCK_ID = "BlakaClock"
const val RUBIK_GEMSTONES_CLOCK_ID = "AccuratistClock"
const val MAJOR_MONO_DISPLAY_CLOCK_ID = "AsimovianClock"

const val MONOFETT_CLOCK_ID = "MonofettClock"
const val VT323_CLOCK_ID = "VT323Clock"
const val GASOEK_ONE_CLOCK_ID = "GasoekOneClock"
const val SAIRA_STENCIL_ONE_CLOCK_ID = "SairaStencilOneClock"
const val RUBIK_BUBBLES_CLOCK_ID = "RubikBubblesClock"
const val RUBIK_VINYL_CLOCK_ID = "RubikVinylClock"

const val SYNE_CLOCK_ID = "SyneClock"
const val BRICOLAGE_GROTESQUE_CLOCK_ID = "BricolageGrotesqueClock"
const val SYNE_MONO_CLOCK_ID = "SyneMonoClock"
const val MICRO5_CLOCK_ID = "Micro5Clock"
const val BEVAN_CLOCK_ID = "BevanClock"

const val SFPRO_CLOCK_ID = "SFProClock"
const val RUBIK_ISO_CLOCK_ID = "FolditClock"
const val RUBIK_GLITCH_CLOCK_ID = "RubikGlitchClock"
const val RUBIK_WET_PAINT_CLOCK_ID = "RubikWetPaintClock"

const val HANDJET_CLOCK_ID = "HandjetClock"
const val JERSEY20_CLOCK_ID = "Jersey20Clock"
const val BLACK_OPS_ONE_CLOCK_ID = "BlackOpsOneClock"
const val RUBIK_MOONROCKS_CLOCK_ID = "RubikMoonrocksClock"
const val RUBIK_SPRAY_PAINT_CLOCK_ID = "RubikSprayPaintClock"
const val GRANDSTANDER_CLOCK_ID = "GrandstanderClock"
const val SPACE_MONO_CLOCK_ID = "SpaceMonoClock"
const val FJALLA_ONE_CLOCK_ID = "FjallaOneClock"

val LMO_CLOCKS = listOf(
    MANROPE_CLOCK_ID,
    SFPRO_CLOCK_ID,
    OXANIUM_CLOCK_ID,
    BODONI_MODA_CLOCK_ID,
    DOTO_CLOCK_ID,
    CAVEAT_CLOCK_ID,
    COURIER_PRIME_CLOCK_ID,
    RUBIK_DOODLE_SHADOW_CLOCK_ID,
    RUBIK_BEASTLY_CLOCK_ID,
    RUBIK_SCRIBBLE_CLOCK_ID,
    RUBIK_MARKER_HATCH_CLOCK_ID,
    RUBIK_GEMSTONES_CLOCK_ID,
    MAJOR_MONO_DISPLAY_CLOCK_ID,
    RUBIK_ISO_CLOCK_ID,
    RUBIK_GLITCH_CLOCK_ID,
    RUBIK_WET_PAINT_CLOCK_ID,
    MONOFETT_CLOCK_ID,
    VT323_CLOCK_ID,
    GASOEK_ONE_CLOCK_ID,
    SAIRA_STENCIL_ONE_CLOCK_ID,
    RUBIK_BUBBLES_CLOCK_ID,
    RUBIK_VINYL_CLOCK_ID,
    SYNE_CLOCK_ID,
    BRICOLAGE_GROTESQUE_CLOCK_ID,
    SYNE_MONO_CLOCK_ID,
    MICRO5_CLOCK_ID,
    BEVAN_CLOCK_ID,
    HANDJET_CLOCK_ID,
    JERSEY20_CLOCK_ID,
    BLACK_OPS_ONE_CLOCK_ID,
    RUBIK_MOONROCKS_CLOCK_ID,
    RUBIK_SPRAY_PAINT_CLOCK_ID,
    GRANDSTANDER_CLOCK_ID,
    SPACE_MONO_CLOCK_ID,
    FJALLA_ONE_CLOCK_ID,
)

/** How a clock face is drawn while the screen is in AOD. */
enum class AodMode {
    OUTLINE,
    FILLED,
}

/** AOD rendering policy for a clock face. */
data class AodStyle(
    val mode: AodMode,
    val outlineWidthFactor: Float = 0.025f,
)

/**
 * Central mapping between a clock id and the plugin resources used to render it.
 *
 * Keeping this in one place avoids the name/description/font/line-spacing tables drifting apart
 * between the provider, controller and view.
 */
internal object LMOClockCatalog {
    fun nameRes(clockId: String): Int = when (clockId) {
        MANROPE_CLOCK_ID -> R.string.clock_manrope_name
        SFPRO_CLOCK_ID -> R.string.clock_sfpro_name
        OXANIUM_CLOCK_ID -> R.string.clock_oxanium_name
        BODONI_MODA_CLOCK_ID -> R.string.clock_bodonimoda_name
        DOTO_CLOCK_ID -> R.string.clock_doto_name
        CAVEAT_CLOCK_ID -> R.string.clock_caveat_name
        COURIER_PRIME_CLOCK_ID -> R.string.clock_courierprime_name
        RUBIK_DOODLE_SHADOW_CLOCK_ID -> R.string.clock_rubik_doodle_shadow_name
        RUBIK_BEASTLY_CLOCK_ID -> R.string.clock_rubik_beastly_name
        RUBIK_SCRIBBLE_CLOCK_ID -> R.string.clock_rubik_scribble_name
        RUBIK_MARKER_HATCH_CLOCK_ID -> R.string.clock_rubik_marker_hatch_name
        RUBIK_GEMSTONES_CLOCK_ID -> R.string.clock_rubik_gemstones_name
        MAJOR_MONO_DISPLAY_CLOCK_ID -> R.string.clock_majormonodisplay_name
        RUBIK_ISO_CLOCK_ID -> R.string.clock_rubikiso_name
        RUBIK_GLITCH_CLOCK_ID -> R.string.clock_rubik_glitch_name
        RUBIK_WET_PAINT_CLOCK_ID -> R.string.clock_rubik_wet_paint_name
        MONOFETT_CLOCK_ID -> R.string.clock_monofett_name
        VT323_CLOCK_ID -> R.string.clock_vt323_name
        GASOEK_ONE_CLOCK_ID -> R.string.clock_gasoekone_name
        SAIRA_STENCIL_ONE_CLOCK_ID -> R.string.clock_sairastencilone_name
        RUBIK_BUBBLES_CLOCK_ID -> R.string.clock_rubik_bubbles_name
        RUBIK_VINYL_CLOCK_ID -> R.string.clock_rubik_vinyl_name
        SYNE_CLOCK_ID -> R.string.clock_syne_name
        BRICOLAGE_GROTESQUE_CLOCK_ID -> R.string.clock_bricolagegrotesque_name
        SYNE_MONO_CLOCK_ID -> R.string.clock_synemono_name
        MICRO5_CLOCK_ID -> R.string.clock_micro5_name
        BEVAN_CLOCK_ID -> R.string.clock_bevan_name
        HANDJET_CLOCK_ID -> R.string.clock_handjet_name
        JERSEY20_CLOCK_ID -> R.string.clock_jersey20_name
        BLACK_OPS_ONE_CLOCK_ID -> R.string.clock_blackopsone_name
        RUBIK_MOONROCKS_CLOCK_ID -> R.string.clock_rubik_moonrocks_name
        RUBIK_SPRAY_PAINT_CLOCK_ID -> R.string.clock_rubik_spray_paint_name
        GRANDSTANDER_CLOCK_ID -> R.string.clock_grandstander_name
        SPACE_MONO_CLOCK_ID -> R.string.clock_spacemono_name
        FJALLA_ONE_CLOCK_ID -> R.string.clock_fjallaone_name
        else -> R.string.app_name
    }

    fun descriptionRes(clockId: String): Int = when (clockId) {
        MANROPE_CLOCK_ID -> R.string.clock_manrope_description
        SFPRO_CLOCK_ID -> R.string.clock_sfpro_description
        OXANIUM_CLOCK_ID -> R.string.clock_oxanium_description
        BODONI_MODA_CLOCK_ID -> R.string.clock_bodonimoda_description
        DOTO_CLOCK_ID -> R.string.clock_doto_description
        CAVEAT_CLOCK_ID -> R.string.clock_caveat_description
        COURIER_PRIME_CLOCK_ID -> R.string.clock_courierprime_description
        RUBIK_DOODLE_SHADOW_CLOCK_ID -> R.string.clock_rubik_doodle_shadow_description
        RUBIK_BEASTLY_CLOCK_ID -> R.string.clock_rubik_beastly_description
        RUBIK_SCRIBBLE_CLOCK_ID -> R.string.clock_rubik_scribble_description
        RUBIK_MARKER_HATCH_CLOCK_ID -> R.string.clock_rubik_marker_hatch_description
        RUBIK_GEMSTONES_CLOCK_ID -> R.string.clock_rubik_gemstones_description
        MAJOR_MONO_DISPLAY_CLOCK_ID -> R.string.clock_majormonodisplay_description
        RUBIK_ISO_CLOCK_ID -> R.string.clock_rubikiso_description
        RUBIK_GLITCH_CLOCK_ID -> R.string.clock_rubik_glitch_description
        RUBIK_WET_PAINT_CLOCK_ID -> R.string.clock_rubik_wet_paint_description
        MONOFETT_CLOCK_ID -> R.string.clock_monofett_description
        VT323_CLOCK_ID -> R.string.clock_vt323_description
        GASOEK_ONE_CLOCK_ID -> R.string.clock_gasoekone_description
        SAIRA_STENCIL_ONE_CLOCK_ID -> R.string.clock_sairastencilone_description
        RUBIK_BUBBLES_CLOCK_ID -> R.string.clock_rubik_bubbles_description
        RUBIK_VINYL_CLOCK_ID -> R.string.clock_rubik_vinyl_description
        SYNE_CLOCK_ID -> R.string.clock_syne_description
        BRICOLAGE_GROTESQUE_CLOCK_ID -> R.string.clock_bricolagegrotesque_description
        SYNE_MONO_CLOCK_ID -> R.string.clock_synemono_description
        MICRO5_CLOCK_ID -> R.string.clock_micro5_description
        BEVAN_CLOCK_ID -> R.string.clock_bevan_description
        HANDJET_CLOCK_ID -> R.string.clock_handjet_description
        JERSEY20_CLOCK_ID -> R.string.clock_jersey20_description
        BLACK_OPS_ONE_CLOCK_ID -> R.string.clock_blackopsone_description
        RUBIK_MOONROCKS_CLOCK_ID -> R.string.clock_rubik_moonrocks_description
        RUBIK_SPRAY_PAINT_CLOCK_ID -> R.string.clock_rubik_spray_paint_description
        GRANDSTANDER_CLOCK_ID -> R.string.clock_grandstander_description
        SPACE_MONO_CLOCK_ID -> R.string.clock_spacemono_description
        FJALLA_ONE_CLOCK_ID -> R.string.clock_fjallaone_description
        else -> R.string.clock_manrope_description
    }

    fun fontRes(clockId: String): Int = when (clockId) {
        MANROPE_CLOCK_ID -> R.font.manrope
        SFPRO_CLOCK_ID -> R.font.sfpro_semibold_rounded
        OXANIUM_CLOCK_ID -> R.font.oxanium
        BODONI_MODA_CLOCK_ID -> R.font.bodonimoda
        DOTO_CLOCK_ID -> R.font.doto
        CAVEAT_CLOCK_ID -> R.font.caveat
        COURIER_PRIME_CLOCK_ID -> R.font.courierprime
        RUBIK_DOODLE_SHADOW_CLOCK_ID -> R.font.rubikdoodleshadow
        RUBIK_BEASTLY_CLOCK_ID -> R.font.rubikbeastly
        RUBIK_SCRIBBLE_CLOCK_ID -> R.font.rubikscribble
        RUBIK_MARKER_HATCH_CLOCK_ID -> R.font.rubikmarkerhatch
        RUBIK_GEMSTONES_CLOCK_ID -> R.font.rubikgemstones
        MAJOR_MONO_DISPLAY_CLOCK_ID -> R.font.majormonodisplay
        RUBIK_ISO_CLOCK_ID -> R.font.rubikiso
        RUBIK_GLITCH_CLOCK_ID -> R.font.rubikglitch
        RUBIK_WET_PAINT_CLOCK_ID -> R.font.rubikwetpaint
        MONOFETT_CLOCK_ID -> R.font.monofett
        VT323_CLOCK_ID -> R.font.vt323
        GASOEK_ONE_CLOCK_ID -> R.font.gasoekone
        SAIRA_STENCIL_ONE_CLOCK_ID -> R.font.sairastencilone
        RUBIK_BUBBLES_CLOCK_ID -> R.font.rubikbubbles
        RUBIK_VINYL_CLOCK_ID -> R.font.rubikvinyl
        SYNE_CLOCK_ID -> R.font.syne
        BRICOLAGE_GROTESQUE_CLOCK_ID -> R.font.bricolagegrotesque
        SYNE_MONO_CLOCK_ID -> R.font.synemono
        MICRO5_CLOCK_ID -> R.font.micro5
        BEVAN_CLOCK_ID -> R.font.bevan
        HANDJET_CLOCK_ID -> R.font.handjet
        JERSEY20_CLOCK_ID -> R.font.jersey20
        BLACK_OPS_ONE_CLOCK_ID -> R.font.blackopsone
        RUBIK_MOONROCKS_CLOCK_ID -> R.font.rubikmoonrocks
        RUBIK_SPRAY_PAINT_CLOCK_ID -> R.font.rubikspraypaint
        GRANDSTANDER_CLOCK_ID -> R.font.grandstander
        SPACE_MONO_CLOCK_ID -> R.font.spacemono
        FJALLA_ONE_CLOCK_ID -> R.font.fjallaone
        else -> R.font.manrope
    }

    /**
     * Per-font line spacing multipliers, tuned to leave a consistent visual gap between the hour
     * and minute lines of the large clock.
     */
    fun lineSpacingRes(clockId: String): Int = when (clockId) {
        MANROPE_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_manrope
        SFPRO_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_sfpro
        OXANIUM_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_oxanium
        BODONI_MODA_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_bodonimoda
        DOTO_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_doto
        CAVEAT_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_caveat
        COURIER_PRIME_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_courierprime
        RUBIK_DOODLE_SHADOW_CLOCK_ID ->
            R.dimen.keyguard_clock_line_spacing_scale_rubikdoodleshadow
        RUBIK_BEASTLY_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_rubikbeastly
        RUBIK_SCRIBBLE_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_rubikscribble
        RUBIK_MARKER_HATCH_CLOCK_ID ->
            R.dimen.keyguard_clock_line_spacing_scale_rubikmarkerhatch
        RUBIK_GEMSTONES_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_rubikgemstones
        MAJOR_MONO_DISPLAY_CLOCK_ID ->
            R.dimen.keyguard_clock_line_spacing_scale_majormonodisplay
        RUBIK_ISO_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_rubikiso
        RUBIK_GLITCH_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_rubikglitch
        RUBIK_WET_PAINT_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_rubikwetpaint
        MONOFETT_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_monofett
        VT323_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_vt323
        GASOEK_ONE_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_gasoekone
        SAIRA_STENCIL_ONE_CLOCK_ID ->
            R.dimen.keyguard_clock_line_spacing_scale_sairastencilone
        RUBIK_BUBBLES_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_rubikbubbles
        RUBIK_VINYL_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_rubikvinyl
        SYNE_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_syne
        BRICOLAGE_GROTESQUE_CLOCK_ID ->
            R.dimen.keyguard_clock_line_spacing_scale_bricolagegrotesque
        SYNE_MONO_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_synemono
        MICRO5_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_micro5
        BEVAN_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_bevan
        HANDJET_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_handjet
        JERSEY20_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_jersey20
        BLACK_OPS_ONE_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_blackopsone
        RUBIK_MOONROCKS_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_rubikmoonrocks
        RUBIK_SPRAY_PAINT_CLOCK_ID ->
            R.dimen.keyguard_clock_line_spacing_scale_rubikspraypaint
        GRANDSTANDER_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_grandstander
        SPACE_MONO_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_spacemono
        FJALLA_ONE_CLOCK_ID -> R.dimen.keyguard_clock_line_spacing_scale_fjallaone
        else -> R.dimen.lmo_keyguard_clock_line_spacing_scale
    }

    // Thick or textured faces switch to an outline on AOD. Only genuinely thin or
    // already-outlined faces keep their fill.
    fun aodStyle(clockId: String): AodStyle = when (clockId) {
        MANROPE_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        SFPRO_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        OXANIUM_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.028f)
        BODONI_MODA_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.022f)
        COURIER_PRIME_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.022f)
        MAJOR_MONO_DISPLAY_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.022f)
        RUBIK_ISO_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.028f)
        DOTO_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        RUBIK_BEASTLY_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.028f)
        RUBIK_GLITCH_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        RUBIK_WET_PAINT_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        RUBIK_MARKER_HATCH_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        RUBIK_GEMSTONES_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        MONOFETT_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        GASOEK_ONE_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        SAIRA_STENCIL_ONE_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        RUBIK_BUBBLES_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        RUBIK_VINYL_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        SYNE_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        BRICOLAGE_GROTESQUE_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        SYNE_MONO_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        BEVAN_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        HANDJET_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.022f)
        JERSEY20_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        BLACK_OPS_ONE_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        RUBIK_MOONROCKS_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        RUBIK_SPRAY_PAINT_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        GRANDSTANDER_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        SPACE_MONO_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.022f)
        FJALLA_ONE_CLOCK_ID -> AodStyle(AodMode.OUTLINE, outlineWidthFactor = 0.025f)
        CAVEAT_CLOCK_ID,
        VT323_CLOCK_ID,
        MICRO5_CLOCK_ID,
        RUBIK_DOODLE_SHADOW_CLOCK_ID,
        RUBIK_SCRIBBLE_CLOCK_ID -> AodStyle(AodMode.FILLED)
        else -> AodStyle(AodMode.FILLED)
    }
}
