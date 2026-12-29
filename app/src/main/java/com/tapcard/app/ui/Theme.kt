package com.tapcard.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tapcard.app.R
import com.tapcard.app.data.Tints

val Vazir = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

object TapType {
    val largeTitle = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 40.sp)
    val title = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 32.sp)
    val section = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 27.sp)
    val headline = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 26.sp)
    val sentence = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 25.sp)
    val body = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Normal, fontSize = 15.5.sp, lineHeight = 25.sp)
    val callout = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 23.sp)
    val footnote = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 20.sp)
    val caption = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp)
    val pill = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.Medium, fontSize = 14.5.sp, lineHeight = 21.sp)
    val button = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp)
    val tileTitle = TextStyle(fontFamily = Vazir, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp)
}

private val TapTypography = Typography(
    titleLarge = TapType.title,
    titleMedium = TapType.headline,
    titleSmall = TapType.section,
    bodyLarge = TapType.body,
    bodyMedium = TapType.callout,
    bodySmall = TapType.caption,
    labelLarge = TapType.button,
    labelMedium = TapType.footnote,
    labelSmall = TapType.caption
)

@Immutable
data class TapColors(
    val isDark: Boolean,
    val canvas: Color,
    val surface1: Color,
    val surface2: Color,
    val surface3: Color,
    val hairline: Color,
    val hairlineStrong: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val sky: Color,
    val steel: Color,
    val violet: Color,
    val skyInk: Color,
    val steelInk: Color,
    val violetInk: Color,
    val pillSkyBg: Color,
    val pillSteelBg: Color,
    val pillVioletBg: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val onAccent: Color
) {
    fun tint(name: String): Color = when (name) {
        Tints.STEEL -> steel
        Tints.VIOLET -> violet
        else -> sky
    }

    fun tintInk(name: String): Color = when (name) {
        Tints.STEEL -> steelInk
        Tints.VIOLET -> violetInk
        else -> skyInk
    }

    fun pillBg(tone: String): Color = when (tone) {
        Tints.STEEL -> pillSteelBg
        Tints.VIOLET -> pillVioletBg
        else -> pillSkyBg
    }

    fun pillFg(tone: String): Color = when (tone) {
        Tints.STEEL -> steelInk
        Tints.VIOLET -> violetInk
        else -> skyInk
    }

    fun tintBrush(name: String): Brush {
        val base = tint(name)
        return Brush.verticalGradient(listOf(lerp(base, Color.White, 0.16f), base))
    }
}

val DarkTapColors = TapColors(
    isDark = true,
    canvas = Color(0xFF0B0B0F),
    surface1 = Color(0xFF15151A),
    surface2 = Color(0xFF1C1C22),
    surface3 = Color(0xFF26262E),
    hairline = Color(0x14FFFFFF),
    hairlineStrong = Color(0x29FFFFFF),
    ink = Color(0xFFF5F5F7),
    ink2 = Color(0xFFA3A3AD),
    ink3 = Color(0xFF6B6B76),
    sky = Color(0xFF38BDF8),
    steel = Color(0xFF4A7BB7),
    violet = Color(0xFF8B5CF6),
    skyInk = Color(0xFF7DD3FC),
    steelInk = Color(0xFFA9C7EC),
    violetInk = Color(0xFFC4B5FD),
    pillSkyBg = Color(0x3338BDF8),
    pillSteelBg = Color(0x3D4A7BB7),
    pillVioletBg = Color(0x408B5CF6),
    success = Color(0xFF30D158),
    warning = Color(0xFFFF9F0A),
    danger = Color(0xFFFF453A),
    onAccent = Color(0xFF04121C)
)

val LightTapColors = TapColors(
    isDark = false,
    canvas = Color(0xFFF5F7FA),
    surface1 = Color(0xFFFFFFFF),
    surface2 = Color(0xFFEEF2F6),
    surface3 = Color(0xFFE2E8F0),
    hairline = Color(0x14000000),
    hairlineStrong = Color(0x29000000),
    ink = Color(0xFF0B0B10),
    ink2 = Color(0xFF5B6270),
    ink3 = Color(0xFF858C9A),
    sky = Color(0xFF38BDF8),
    steel = Color(0xFF4A7BB7),
    violet = Color(0xFF8B5CF6),
    skyInk = Color(0xFF0369A1),
    steelInk = Color(0xFF2F5E96),
    violetInk = Color(0xFF6D28D9),
    pillSkyBg = Color(0xFFE0F2FE),
    pillSteelBg = Color(0xFFE3ECF7),
    pillVioletBg = Color(0xFFEDE9FE),
    success = Color(0xFF1F9D4D),
    warning = Color(0xFFC97A00),
    danger = Color(0xFFE03131),
    onAccent = Color(0xFF04121C)
)

val LocalTapColors = staticCompositionLocalOf { DarkTapColors }

@Composable
fun TapTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) DarkTapColors else LightTapColors
    val scheme = if (dark) {
        darkColorScheme(
            primary = colors.sky,
            onPrimary = colors.onAccent,
            primaryContainer = colors.surface3,
            onPrimaryContainer = colors.ink,
            secondary = colors.violet,
            onSecondary = Color.White,
            tertiary = colors.steel,
            background = colors.canvas,
            onBackground = colors.ink,
            surface = colors.surface1,
            onSurface = colors.ink,
            surfaceVariant = colors.surface2,
            onSurfaceVariant = colors.ink2,
            outline = colors.hairlineStrong,
            outlineVariant = colors.hairline,
            error = colors.danger,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = colors.sky,
            onPrimary = colors.onAccent,
            primaryContainer = colors.surface3,
            onPrimaryContainer = colors.ink,
            secondary = colors.violet,
            onSecondary = Color.White,
            tertiary = colors.steel,
            background = colors.canvas,
            onBackground = colors.ink,
            surface = colors.surface1,
            onSurface = colors.ink,
            surfaceVariant = colors.surface2,
            onSurfaceVariant = colors.ink2,
            outline = colors.hairlineStrong,
            outlineVariant = colors.hairline,
            error = colors.danger,
            onError = Color.White
        )
    }
    CompositionLocalProvider(LocalTapColors provides colors) {
        MaterialTheme(colorScheme = scheme, typography = TapTypography, content = content)
    }
}

@Composable
fun rememberIsDark(themeMode: String): Boolean = when (themeMode) {
    "dark" -> true
    "light" -> false
    else -> isSystemInDarkTheme()
}
