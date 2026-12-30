package pk.edu.mnsuam.kissan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B5E20),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0A2E0E),
    secondary = Color(0xFFF57F17),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFECB3),
    onSecondaryContainer = Color(0xFF3E2700),
    background = Color(0xFFF6FBF6),
    onBackground = Color(0xFF142016),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF142016),
    surfaceVariant = Color(0xFFE3EEE4),
    onSurfaceVariant = Color(0xFF3D5240)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF0A2E0E),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFFFFD54F),
    onSecondary = Color(0xFF3E2700),
    secondaryContainer = Color(0xFF6B4800),
    onSecondaryContainer = Color(0xFFFFECB3),
    background = Color(0xFF0F1811),
    onBackground = Color(0xFFE2ECE4),
    surface = Color(0xFF162218),
    onSurface = Color(0xFFE2ECE4),
    surfaceVariant = Color(0xFF253528),
    onSurfaceVariant = Color(0xFFB5C9B8)
)

@Composable
fun KissanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
