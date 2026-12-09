package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.auth.AuthState
import com.example.ui.shell.fonduZoomInEntree
import com.example.ui.theme.AppColors
import com.example.ui.theme.SurfaceCarteThemee
import com.example.ui.theme.fondApplication

@Composable
fun AuthScreen(
    authState: AuthState,
    isSubmitting: Boolean,
    errorMessage: String?,
    onGoogleSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    isAuthConfigured: Boolean = true,
    onContinueOffline: (() -> Unit)? = null,
    animerEntree: Boolean = false,
    revelerContenu: Boolean = true
) {
    Scaffold(
        containerColor = Color.Transparent,
        modifier = modifier
            .fondApplication()
            .testTag("auth_screen")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (authState is AuthState.Loading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = AppColors.TextePrincipalSurClair,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Vérification de votre session…",
                        color = AppColors.TexteSecondaireSurClair,
                        fontSize = 13.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 420.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Zone identitaire centrée dans l'espace principal
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fonduZoomInEntree(
                                    animationActive = animerEntree,
                                    revelationDeclenchee = revelerContenu,
                                    delaiMs = 0,
                                    echelleInitiale = 0.92f,
                                    dureeMs = 450
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_mydata_logo),
                                contentDescription = "Logo Mydata",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(1.dp, AppColors.BordureSurNoir, RoundedCornerShape(18.dp))
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "Mydata",
                                color = AppColors.TextePrincipalSurClair,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Connectez-vous avec votre compte Google pour sauvegarder et synchroniser vos tables dans le cloud.",
                                color = AppColors.TexteSecondaireSurClair,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Vos tables existantes créées localement seront automatiquement rattachées à votre compte lors de la connexion.",
                                color = AppColors.TexteDiscretSurClair,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Zone d'actions basse : deux pilules empilées
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!isAuthConfigured) {
                            Text(
                                text = "La connexion Google n'est pas disponible sur cette version de l'application.",
                                color = AppColors.WarningAmber,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            )
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Text(
                                text = errorMessage,
                                color = AppColors.ErrorRed,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .testTag("auth_error_text")
                            )
                        }

                        val googleActif = !isSubmitting && isAuthConfigured
                        Button(
                            onClick = onGoogleSignIn,
                            enabled = googleActif,
                            shape = CircleShape,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (googleActif) {
                                    AppColors.BordurePiluleGoogle
                                } else {
                                    AppColors.BordurePiluleGoogle.copy(alpha = 0.45f)
                                }
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.FondPiluleGoogle,
                                contentColor = AppColors.TextePiluleGoogle,
                                disabledContainerColor = AppColors.FondPiluleGoogle.copy(alpha = 0.55f),
                                disabledContentColor = AppColors.TextePiluleGoogle.copy(alpha = 0.55f)
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .fonduZoomInEntree(
                                    animationActive = animerEntree,
                                    revelationDeclenchee = revelerContenu,
                                    delaiMs = 110,
                                    echelleInitiale = 0.94f,
                                    dureeMs = 400
                                )
                                .testTag("google_sign_in_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = AppColors.TextePiluleGoogle,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Connexion en cours…",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_google_logo),
                                        contentDescription = null,
                                        alpha = if (isAuthConfigured) 1f else 0.6f,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Continuer avec Google",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (onContinueOffline != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            SurfaceCarteThemee(
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .fonduZoomInEntree(
                                        animationActive = animerEntree,
                                        revelationDeclenchee = revelerContenu,
                                        delaiMs = 200,
                                        echelleInitiale = 0.94f,
                                        dureeMs = 400
                                    )
                                    .clip(CircleShape)
                                    .clickable(enabled = !isSubmitting) { onContinueOffline() }
                                    .testTag("continue_offline_button")
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Continuer sans connexion",
                                        color = AppColors.TextePrincipalSurNoir,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
