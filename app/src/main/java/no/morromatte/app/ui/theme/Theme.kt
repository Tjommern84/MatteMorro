package no.morromatte.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Barnevennlig palett
val SunYellow   = Color(0xFFFFD600)
val SkyBlue     = Color(0xFF29B6F6)
val GrassGreen  = Color(0xFF66BB6A)
val CoralRed    = Color(0xFFEF5350)
val PurpleFun   = Color(0xFFAB47BC)
val OrangeFun   = Color(0xFFFF7043)
val MintGreen   = Color(0xFF26C6DA)
val PinkFun     = Color(0xFFEC407A)

// Game-mode accent colours (matching GameMode.colorHex)
val ColorClassic     = GrassGreen
val ColorTimesTable  = PurpleFun
val ColorLightning   = SunYellow
val ColorSurvival    = CoralRed
val ColorCountdown   = OrangeFun
val ColorMistake     = SkyBlue
val ColorDuel        = PinkFun
val ColorDaily       = MintGreen

val BackgroundLight = Color(0xFFFFF9E6)

private val KidColorScheme = lightColorScheme(
    primary = SkyBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB3E5FC),
    secondary = GrassGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC8E6C9),
    tertiary = PurpleFun,
    onTertiary = Color.White,
    background = BackgroundLight,
    surface = Color.White,
    onBackground = Color(0xFF1A1A1A),
    onSurface = Color(0xFF1A1A1A),
    error = CoralRed,
    onError = Color.White,
)

@Composable
fun MatteMorroTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KidColorScheme,
        typography = KidTypography,
        content = content
    )
}
