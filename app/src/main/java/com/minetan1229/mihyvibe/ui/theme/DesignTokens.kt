package com.minetan1229.mihyvibe.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minetan1229.mihyvibe.R

// WHY: Hallmark Floor (Gate 1, 7a, 48) centralizes all color, typography, and spacing tokens without pure white/black.
object DesignTokens {
    val Canvas = Color(0xFFFDF4F6)
    val ScrimSoft = Color(0xCCFDF4F6)
    val Surface = Color(0xFFFFF7F9)
    val SurfaceMuted = Color(0xFFF5E3E8)
    val BorderHairline = Color(0xFFE6CBD2)
    val InkPrimary = Color(0xFF2B1C22)
    val InkSecondary = Color(0xFF6E555E)
    val AccentRose = Color(0xFFC94A6A)
    val AccentRoseSoft = Color(0xFFE095A8)
    val ThreadCrimson = Color(0xFFC63357)
    val AccentOnRose = Color(0xFFFFF7F9)
    val OrbOverlayIdle = Color(0x472B1C22)
    val OrbOverlayRunning = Color(0x66C94A6A)
    val SliderTrackInactive = Color(0xFFEBD4DA)
    val WarningSurface = Color(0xFFFBEAE2)
    val WarningInk = Color(0xFF7A341E)

    // WHY: IBM Plex Sans JP unifies Latin, tabular numerals, and Japanese geometry to eliminate CJK fallback mismatch.
    val UiFontFamily = FontFamily(
        Font(R.font.ibm_plex_sans_jp_medium, FontWeight.Medium),
        Font(R.font.ibm_plex_sans_jp_semibold, FontWeight.SemiBold),
        Font(R.font.ibm_plex_sans_jp_bold, FontWeight.Bold)
    )

    // WHY: Disabling legacy Android CJK font padding and trimming line height centers Japanese glyphs cleanly in controls.
    private val FlatPlatformStyle = PlatformTextStyle(includeFontPadding = false)
    private val CenteredLineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )

    val BrandTitleStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 23.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.3).sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val SplashTitleStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 33.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val AuthorCreditStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val AuthorFooterStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.5.sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val StatusStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum",
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val ChipLabelStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val BannerBodyStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.15.sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val OrbActionStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.4.sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val OrbMetaStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.3.sp,
        fontFeatureSettings = "tnum",
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val SectionLabelStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val NumericReadoutStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        fontFeatureSettings = "tnum",
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val PresetLabelStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val SegmentLabelStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val CompactSegmentLabelStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.15.sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val LockHintStyle = TextStyle(
        fontFamily = UiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        platformStyle = FlatPlatformStyle,
        lineHeightStyle = CenteredLineHeightStyle
    )

    val ScreenPadding = 20.dp
    val SectionSpacing = 12.dp
    val ControlRadius = 10.dp
    val ChipRadius = 8.dp
    val PrimaryButtonSize = 164.dp
    val VisualizerSize = 272.dp
    val HairlineWidth = 1.dp
}
