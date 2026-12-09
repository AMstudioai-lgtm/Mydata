package com.example.ui.shell

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AppColors
import com.example.ui.theme.fondApplication
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CourbeZoomInDoux = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val CourbeSortieVoile = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * Voile d'ouverture affiché à chaque lancement :
 * l'icône Mydata apparaît au centre, marque une brève respiration,
 * puis s'efface en douceur pendant que l'écran cible démarre son fondu zoom-in.
 */
@Composable
fun VoileOuvertureIntro(
    pretPourRevelation: Boolean,
    onDeclencherRevelation: () -> Unit,
    onIntroTerminee: () -> Unit,
    modifier: Modifier = Modifier
) {
    val opaciteIcone = remember { Animatable(0f) }
    val echelleIcone = remember { Animatable(0.86f) }
    val opaciteVoile = remember { Animatable(1f) }
    val pretEffectif by rememberUpdatedState(pretPourRevelation)

    LaunchedEffect(Unit) {
        val animationOpacite = launch {
            opaciteIcone.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }
        val animationEchelle = launch {
            echelleIcone.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        animationOpacite.join()
        animationEchelle.join()

        // Courte respiration pour laisser l'icône bien lisible (~180 ms)
        delay(180L)

        // Si la vérification initiale de session est encore en cours, on l'attend brièvement
        var attenteMs = 0L
        while (!pretEffectif && attenteMs < 700L) {
            delay(30L)
            attenteMs += 30L
        }

        // Déclenche le fondu zoom-in de la page cible en chevauchement doux avec la sortie du voile
        onDeclencherRevelation()

        val sortieVoile = launch {
            opaciteVoile.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 280, easing = CourbeSortieVoile)
            )
        }
        val sortieIcone = launch {
            echelleIcone.animateTo(
                targetValue = 1.08f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
        sortieVoile.join()
        sortieIcone.join()

        onIntroTerminee()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = opaciteVoile.value }
            .fondApplication()
            .testTag("voile_ouverture_intro"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_mydata_logo),
            contentDescription = "Logo Mydata",
            modifier = Modifier
                .size(84.dp)
                .graphicsLayer {
                    alpha = opaciteIcone.value
                    scaleX = echelleIcone.value
                    scaleY = echelleIcone.value
                }
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, AppColors.BordureSurNoir, RoundedCornerShape(20.dp))
        )
    }
}

/**
 * Applique un fondu + zoom-in GPU (via graphicsLayer) avec un délai optionnel pour les cascades.
 * Lorsque [animationActive] est faux, l'élément reste immédiatement visible sans transition.
 */
fun Modifier.fonduZoomInEntree(
    animationActive: Boolean,
    revelationDeclenchee: Boolean,
    delaiMs: Int = 0,
    echelleInitiale: Float = 0.93f,
    dureeMs: Int = 440
): Modifier = composed {
    if (!animationActive) {
        return@composed this
    }

    val opacite = remember { Animatable(if (revelationDeclenchee) 1f else 0f) }
    val echelle = remember { Animatable(if (revelationDeclenchee) 1f else echelleInitiale) }

    LaunchedEffect(revelationDeclenchee) {
        if (revelationDeclenchee) {
            if (delaiMs > 0) {
                delay(delaiMs.toLong())
            }
            val animAlpha = launch {
                opacite.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = dureeMs - 40, easing = FastOutSlowInEasing)
                )
            }
            val animZoom = launch {
                echelle.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = dureeMs, easing = CourbeZoomInDoux)
                )
            }
            animAlpha.join()
            animZoom.join()
        }
    }

    this.graphicsLayer {
        alpha = opacite.value
        scaleX = echelle.value
        scaleY = echelle.value
    }
}
