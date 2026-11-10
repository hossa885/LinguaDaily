package language.learning.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF14112B)
val Violet = Color(0xFF7C5CFF)
val Pink = Color(0xFFFF6FA5)
val Mint = Color(0xFF5CE1C6)
val Gold = Color(0xFFFFC857)

private val Scheme = darkColorScheme(
    primary = Violet, secondary = Pink, tertiary = Mint,
    background = Ink, surface = Ink, onPrimary = Color.White,
    onBackground = Color.White, onSurface = Color.White,
)

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}

/** Deep indigo-to-violet backdrop used on every screen. */
@Composable
fun GradientBackground(content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF1B1546), Color(0xFF2E1F6B), Color(0xFF4A2478)))
        )
    ) { content() }
}
