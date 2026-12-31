package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkKyotoScheme = darkColorScheme(
    primary = SakuraPink,
    onPrimary = Color(0xFF280615),
    primaryContainer = Color(0xFF531B3B),
    onPrimaryContainer = Color(0xFFFFD8E6),
    secondary = ElectricLavender,
    onSecondary = Color(0xFF1F0A4A),
    secondaryContainer = Color(0xFF34245C),
    onSecondaryContainer = Color(0xFFEADDFF),
    tertiary = AuroraCyan,
    onTertiary = Color(0xFF003238),
    tertiaryContainer = Color(0xFF113F49),
    onTertiaryContainer = Color(0xFFC1FAFF),
    background = KyotoObsidian,
    onBackground = KyotoTextPrimary,
    surface = KyotoMidnight,
    onSurface = KyotoTextPrimary,
    surfaceVariant = KyotoPlumSurface,
    onSurfaceVariant = KyotoTextSecondary,
    surfaceContainerLowest = Color(0xFF090712),
    surfaceContainerLow = KyotoMidnight,
    surfaceContainer = KyotoPlumSurface,
    surfaceContainerHigh = KyotoElevated,
    surfaceContainerHighest = Color(0xFF362D58),
    outline = KyotoOutline,
    outlineVariant = Color(0xFF2E264C),
    error = CoralMissed,
    onError = Color.White
)

private val LightSakuraScheme = lightColorScheme(
    primary = SakuraPinkDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9E7),
    onPrimaryContainer = Color(0xFF3B0721),
    secondary = VioletGlow,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE2FF),
    onSecondaryContainer = Color(0xFF24005A),
    tertiary = Color(0xFF00838F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC2F5FA),
    onTertiaryContainer = Color(0xFF002D33),
    background = BlossomWhite,
    onBackground = BlossomTextPrimary,
    surface = BlossomCard,
    onSurface = BlossomTextPrimary,
    surfaceVariant = BlossomSurfaceVariant,
    onSurfaceVariant = BlossomTextSecondary,
    surfaceContainerLowest = BlossomCard,
    surfaceContainerLow = Color(0xFFFFF2F7),
    surfaceContainer = BlossomSurfaceVariant,
    surfaceContainerHigh = Color(0xFFF1DFEB),
    surfaceContainerHighest = Color(0xFFEAD4E3),
    outline = BlossomOutline,
    outlineVariant = Color(0xFFF0DFEA),
    error = Color(0xFFD92D51),
    onError = Color.White
)

@Immutable
data class SakuraExtendedColors(
    val isDark: Boolean,
    val bubbleOutgoing: Color,
    val bubbleOutgoingText: Color,
    val bubbleIncoming: Color,
    val bubbleIncomingText: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val readReceiptBlue: Color,
    val onlineGreen: Color,
    val missedRed: Color,
    val goldStar: Color,
    val sakuraGradient: Brush,
    val aiRingColors: List<Color>,
    val statusUnreadColors: List<Color>
)

val LocalSakuraColors = staticCompositionLocalOf {
    SakuraExtendedColors(
        isDark = true,
        bubbleOutgoing = BubbleOutgoingDark,
        bubbleOutgoingText = KyotoTextPrimary,
        bubbleIncoming = BubbleIncomingDark,
        bubbleIncomingText = KyotoTextPrimary,
        glassSurface = Color(0xCC1B1531),
        glassBorder = Color(0x33FFFFFF),
        readReceiptBlue = AuroraCyan,
        onlineGreen = MatchaMint,
        missedRed = CoralMissed,
        goldStar = WarmAmber,
        sakuraGradient = Brush.linearGradient(listOf(SakuraPink, ElectricLavender)),
        aiRingColors = listOf(SakuraPink, ElectricLavender, AuroraCyan, SakuraPink),
        statusUnreadColors = listOf(SakuraPink, WarmAmber, ElectricLavender, AuroraCyan)
    )
}

val SakuraShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SakuraChatTheme(
    darkTheme: Boolean = true,
    useIosRoundedFont: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkKyotoScheme else LightSakuraScheme
    val extendedColors = if (darkTheme) {
        SakuraExtendedColors(
            isDark = true,
            bubbleOutgoing = BubbleOutgoingDark,
            bubbleOutgoingText = KyotoTextPrimary,
            bubbleIncoming = BubbleIncomingDark,
            bubbleIncomingText = KyotoTextPrimary,
            glassSurface = Color(0xD91A1430),
            glassBorder = Color(0x2EFFFFFF),
            readReceiptBlue = AuroraCyan,
            onlineGreen = MatchaMint,
            missedRed = CoralMissed,
            goldStar = WarmAmber,
            sakuraGradient = Brush.linearGradient(listOf(SakuraPink, ElectricLavender)),
            aiRingColors = listOf(SakuraPink, ElectricLavender, AuroraCyan, SakuraPink),
            statusUnreadColors = listOf(SakuraPink, WarmAmber, ElectricLavender, AuroraCyan)
        )
    } else {
        SakuraExtendedColors(
            isDark = false,
            bubbleOutgoing = BubbleOutgoingLight,
            bubbleOutgoingText = BlossomTextPrimary,
            bubbleIncoming = BubbleIncomingLight,
            bubbleIncomingText = BlossomTextPrimary,
            glassSurface = Color(0xE8FFFFFF),
            glassBorder = Color(0x33D83F7F),
            readReceiptBlue = Color(0xFF0097A7),
            onlineGreen = Color(0xFF16A34A),
            missedRed = Color(0xFFE11D48),
            goldStar = Color(0xFFD97706),
            sakuraGradient = Brush.linearGradient(listOf(SakuraPinkDark, VioletGlow)),
            aiRingColors = listOf(SakuraPinkDark, VioletGlow, Color(0xFF00B8D4), SakuraPinkDark),
            statusUnreadColors = listOf(SakuraPinkDark, Color(0xFFFF7043), VioletGlow, Color(0xFF00B8D4))
        )
    }

    CompositionLocalProvider(LocalSakuraColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = sakuraTypography(useIosRounded = useIosRoundedFont),
            shapes = SakuraShapes,
            content = content
        )
    }
}
