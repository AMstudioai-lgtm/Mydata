package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private fun creerSchemaClair(palette: PaletteCouleurs) = lightColorScheme(
    primary = palette.Accent,
    onPrimary = palette.OnAccent,
    primaryContainer = palette.SurfaceClairSecondaire,
    onPrimaryContainer = palette.TextePrincipalSurClair,
    secondary = palette.TexteSecondaireSurClair,
    onSecondary = palette.OnAccent,
    background = palette.FondPage,
    onBackground = palette.TextePrincipalSurClair,
    surface = palette.FondPage,
    onSurface = palette.TextePrincipalSurClair,
    surfaceVariant = palette.SurfaceClairSecondaire,
    onSurfaceVariant = palette.TexteSecondaireSurClair,
    outline = palette.BordureSurClair,
    error = palette.ErrorRedSurClair,
    onError = palette.TexteSurAlerte
)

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
    modeTheme: ModeTheme = ModeTheme.CLAIR,
    content: @Composable () -> Unit
) {
    val paletteActive = if (modeTheme == ModeTheme.NOIR) PaletteNoir else PaletteClair
    val schemaCouleur = if (modeTheme == ModeTheme.NOIR) {
        creerSchemaNoir(paletteActive)
    } else {
        creerSchemaClair(paletteActive)
    }

    CompositionLocalProvider(LocalPaletteCouleurs provides paletteActive) {
        MaterialTheme(
            colorScheme = schemaCouleur,
            typography = Typography,
            shapes = FormesApplication,
            content = content
        )
    }
}
