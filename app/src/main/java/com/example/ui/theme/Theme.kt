package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private fun creerSchemaNoir(palette: PaletteCouleurs) = darkColorScheme(
    primary = palette.Accent,
    onPrimary = palette.OnAccent,
    primaryContainer = palette.SurfaceCarteNoire,
    onPrimaryContainer = palette.TextePrincipalSurNoir,
    secondary = palette.TexteSecondaireSurNoir,
    onSecondary = palette.OnAccent,
    background = palette.FondPage,
    onBackground = palette.TextePrincipalSurClair,
    surface = palette.SurfaceCarteNoire,
    onSurface = palette.TextePrincipalSurNoir,
    surfaceVariant = palette.SurfaceLigneAlterneeNoire,
    onSurfaceVariant = palette.TexteSecondaireSurNoir,
    outline = palette.BordureSurNoir,
    error = palette.ErrorRed,
    onError = palette.TexteSurAlerte
)

private val FormesApplication = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    val paletteActive = PaletteNoir
    val schemaCouleur = creerSchemaNoir(paletteActive)

    CompositionLocalProvider(LocalPaletteCouleurs provides paletteActive) {
        MaterialTheme(
            colorScheme = schemaCouleur,
            typography = Typography,
            shapes = FormesApplication,
            content = content
        )
    }
}
