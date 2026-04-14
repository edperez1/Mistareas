package ni.edu.uam.mistareas.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

// Solo usaremos paleta clara para este ejemplo
private val LightColorScheme = lightColorScheme(
    primary = PrimaryTierra,
    secondary = SecondaryTierra,
    tertiary = TertiaryTierra,
    background = BackgroundTierra,
    surface = SurfaceTierra
)

@Composable
fun MisTareasTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        (view.context as Activity).window.statusBarColor = colorScheme.primary.toArgb()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}