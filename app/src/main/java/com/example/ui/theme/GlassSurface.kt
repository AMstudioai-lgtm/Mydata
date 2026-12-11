package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Applique le fond sombre uni de l'application (gris ardoise bleuté sans effet glass).
 */
fun Modifier.fondApplication(): Modifier = composed {
    this.background(AppColors.FondPage)
}

/**
 * Conteneur de carte opaque avec bordure nette, sans effet de verre poli.
 */
@Composable
fun SurfaceCarteThemee(
    shape: Shape,
    modifier: Modifier = Modifier,
    couleurBase: Color = AppColors.SurfaceCarteNoire,
    epaisseurBordure: Dp = 1.dp,
    content: @Composable () -> Unit
) {
    Surface(
        shape = shape,
        color = couleurBase,
        border = if (epaisseurBordure > 0.dp) {
            BorderStroke(epaisseurBordure, AppColors.BordureSurNoir)
        } else {
            null
        },
        modifier = modifier,
        content = content
    )
}
