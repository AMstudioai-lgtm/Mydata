package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Applique le fond principal de l'application :
 * - En mode Clair : fond blanc uni.
 * - En mode Noir : dégradé gris ardoise bleuté discret pour révéler la translucidité du verre poli.
 */
fun Modifier.fondApplication(): Modifier = composed {
    if (AppColors.EstModeVerrePoli) {
        this.background(
            Brush.verticalGradient(
                colors = listOf(
                    AppColors.FondPageHalo,
                    AppColors.FondPage,
                    AppColors.FondPageBas
                )
            )
        )
    } else {
        this.background(AppColors.FondPage)
    }
}

/**
 * Conteneur de carte adapté au thème actif :
 * - En mode Clair : surface mate opaque classique.
 * - En mode Noir : surface semi-translucide avec léger reflet supérieur et fin contour lumineux (verre poli).
 */
@Composable
fun SurfaceCarteThemee(
    shape: Shape,
    modifier: Modifier = Modifier,
    couleurBase: Color = AppColors.SurfaceCarteNoire,
    epaisseurBordure: Dp = 1.dp,
    content: @Composable () -> Unit
) {
    if (AppColors.EstModeVerrePoli) {
        Surface(
            shape = shape,
            color = Color.Transparent,
            modifier = modifier
                .clip(shape)
                .background(couleurBase, shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AppColors.RefletVerreHaut,
                            Color.Transparent
                        )
                    ),
                    shape
                )
                .border(
                    width = epaisseurBordure,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            AppColors.BordureVerreHaut,
                            AppColors.BordureVerreBas
                        )
                    ),
                    shape = shape
                ),
            content = content
        )
    } else {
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
}
