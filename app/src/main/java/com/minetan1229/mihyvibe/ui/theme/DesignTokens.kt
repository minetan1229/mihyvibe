package com.minetan1229.mihyvibe.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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

    val DisplayFontFamily = FontFamily(
        Font(R.font.space_grotesk_semibold, FontWeight.SemiBold)
    )

    val BodyFontFamily = FontFamily(
        Font(R.font.zen_kaku_medium, FontWeight.Medium),
        Font(R.font.zen_kaku_bold, FontWeight.Bold)
    )

    val BrandTitleStyle = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.4).sp
    )

    val SplashTitleStyle = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.6).sp
    )

    val AuthorCreditStyle = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp
    )

    val AuthorFooterStyle = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.6.sp
    )

    val StatusStyle = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )

    val ChipLabelStyle = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )

    val BannerBodyStyle = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp
    )

    val OrbActionStyle = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    )

    val OrbMetaStyle = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp,
        fontFeatureSettings = "tnum"
    )

    val SectionLabelStyle = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )

    val NumericReadoutStyle = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        fontFeatureSettings = "tnum"
    )

    val PresetLabelStyle = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
    )

    val SegmentLabelStyle = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )

    val CompactSegmentLabelStyle = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )

    val LockHintStyle = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )

    val ScreenPadding = 20.dp
    val SectionSpacing = 12.dp
    val ControlRadius = 10.dp
    val ChipRadius = 8.dp
    val PrimaryButtonSize = 164.dp
    val VisualizerSize = 272.dp
    val HairlineWidth = 1.dp
}
