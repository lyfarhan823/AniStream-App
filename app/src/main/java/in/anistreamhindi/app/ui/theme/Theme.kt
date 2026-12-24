package `in`.anistreamhindi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import `in`.anistreamhindi.app.R

// Exact AniStream colors from https://anistreamhindi.in/
val BgBase = Color(0xFF040508)
val BgDeep = Color(0xFF05060B)
val BgDetail = Color(0xFF07080D)
val SurfaceDark = Color(0xFF0A0C14)
val Surface2 = Color(0xFF101322)
val SurfaceCard = Color(0xFF0D0F1A)
val GlassPanel = Color(0x9E141623)       // rgba(20, 22, 35, 0.62)
val GlassCard = Color(0xAD141622)        // rgba(20, 22, 34, 0.68)
val GlassHeader = Color(0xD9080910)      // rgba(8, 9, 16, 0.85)
val GlassDock = Color(0xE608080A)        // rgba(8, 8, 10, 0.90)
val ModalCardBg = Color(0xE60D0F1A)      // rgba(13, 15, 26, 0.90)

val BorderHairline = Color(0x14FFFFFF)   // rgba(255,255,255,0.08)
val BorderGlass = Color(0x2EFFFFFF)      // rgba(255,255,255,0.18)
val BorderGlassSoft = Color(0x1FFFFFFF)  // rgba(255,255,255,0.12)
val BorderAccent = Color(0x59FF003C)     // rgba(255,0,60,0.35)

val AccentPrimary = Color(0xFFFF003C)
val AccentSecondary = Color(0xFFFF2A5F)
val AccentWatch = Color(0xFFFF2A6D)
val AccentBorderLeft = Color(0xFFFF174B)
val AccentSoftText = Color(0xFFFF3B68)
val AccentBadgeText = Color(0xFFFF416B)

val TextPrimary = Color(0xFFFFFFFF)
val TextBody = Color(0xFFD1D5DB)
val TextAnnouncement = Color(0xFFB7BBCA)
val TextHeroDesc = Color(0xFFA4A9BE)
val TextMuted = Color(0xFF8E94A9)
val TextPlaceholder = Color(0xFF646A7E)

val StatusOngoing = Color(0xFF00B862)
val StatusCompleted = Color(0xE6040508)
val TelegramBlue = Color(0xFF229ED9)
val TelegramSub = Color(0xFFA5D2EB)
val AmberNotice = Color(0xFFF59E0B)

// Ambient radial glows
val GlowPurple = Color(0x2E752896)
val GlowCrimson = Color(0x29FF003C)
val GlowBlue = Color(0x1F2D46A0)

val AccentGradient = Brush.linearGradient(
    colors = listOf(AccentPrimary, AccentSecondary)
)

val TelegramBannerGradient = Brush.linearGradient(
    colors = listOf(Color(0x30FF003C), Color(0xA31E233A))
)

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
)

private val AniStreamColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = Color.White,
    secondary = AccentSecondary,
    onSecondary = Color.White,
    background = BgBase,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = Surface2,
    onSurfaceVariant = TextMuted,
    outline = BorderGlass
)

private val AniStreamTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.8).sp,
        color = TextPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.4).sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = TextPrimary
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        color = TextBody
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        color = TextMuted
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = TextPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 9.sp,
        lineHeight = 11.sp,
        color = TextPrimary
    )
)

@Composable
fun AniStreamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AniStreamColorScheme,
        typography = AniStreamTypography,
        content = content
    )
}
