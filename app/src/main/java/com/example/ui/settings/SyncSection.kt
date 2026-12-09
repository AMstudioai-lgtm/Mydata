package com.example.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.auth.AuthState
import com.example.data.sync.SyncOutcome
import com.example.data.sync.SyncStatus
import com.example.ui.theme.AppColors
import com.example.ui.theme.SurfaceCarteThemee
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val formatDateSynchro = SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.FRANCE)

@Composable
fun SyncSection(
    authState: AuthState,
    syncStatus: SyncStatus,
    lastOutcome: SyncOutcome?,
    onSync: () -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    SurfaceCarteThemee(
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CloudSync,
                    contentDescription = null,
                    tint = AppColors.IconeGriseSection,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Synchronisation cloud",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextePrincipalSurNoir
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val estConnecte = authState is AuthState.LoggedIn

            if (!estConnecte) {
                Text(
                    text = "Connectez-vous pour activer la synchronisation entre vos appareils.",
                    fontSize = 12.sp,
                    color = AppColors.TexteSecondaireSurNoir
                )
                return@Column
            }

            LigneStatutSynchro(statutSynchro = syncStatus)

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Vos tables, colonnes et lignes sont synchronisées sur Firebase Firestore " +
                    "(la version la plus récente gagne en cas de conflit). Les photos restent stockées " +
                    "localement et incluses dans l'export ZIP.",
                fontSize = 11.sp,
                color = AppColors.TexteDiscretSurNoir,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onSync,
                enabled = !syncStatus.isSyncing,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.BoutonSurCarteNoire,
                    contentColor = AppColors.TexteBoutonSurCarteNoire,
                    disabledContainerColor = AppColors.SurfaceLigneAlterneeNoire,
                    disabledContentColor = AppColors.TexteDiscretSurNoir
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("sync_button")
            ) {
                if (syncStatus.isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.TexteBoutonSurCarteNoire
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(syncStatus.phase.ifBlank { "Synchronisation…" })
                } else {
                    Text("Synchroniser maintenant")
                }
            }

            val retourSynchro = lastOutcome
            if (retourSynchro is SyncOutcome.Success) {
                TexteRetourSynchro(
                    texte = "Synchronisé : ${retourSynchro.pushed} envoi(s), ${retourSynchro.pulled} réception(s).",
                    estPositif = true,
                    onFermer = onDismissFeedback
                )
            } else if (retourSynchro is SyncOutcome.Failure) {
                TexteRetourSynchro(
                    texte = retourSynchro.message,
                    estPositif = false,
                    onFermer = onDismissFeedback
                )
            } else if (retourSynchro is SyncOutcome.Skipped) {
                TexteRetourSynchro(
                    texte = retourSynchro.reason,
                    estPositif = false,
                    onFermer = onDismissFeedback
                )
            }
        }
    }
}

@Composable
private fun LigneStatutSynchro(statutSynchro: SyncStatus) {
    val icone = when {
        statutSynchro.isSyncing -> Icons.Default.CloudSync
        statutSynchro.error != null -> Icons.Default.CloudOff
        statutSynchro.lastSyncAt > 0 -> Icons.Default.CloudDone
        else -> Icons.Default.CloudOff
    }
    val teinte = when {
        statutSynchro.error != null -> AppColors.ErrorRed
        statutSynchro.lastSyncAt > 0 -> AppColors.SuccessGreen
        else -> AppColors.TexteDiscretSurNoir
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            tint = teinte,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = when {
                statutSynchro.isSyncing -> statutSynchro.phase.ifBlank { "Synchronisation…" }
                statutSynchro.error != null -> "Dernière synchro en erreur"
                statutSynchro.lastSyncAt > 0 -> "Dernière synchro : ${formatDateSynchro.format(Date(statutSynchro.lastSyncAt))}"
                else -> "Jamais synchronisé"
            },
            fontSize = 12.sp,
            color = AppColors.TexteSecondaireSurNoir
        )
    }
}

@Composable
private fun TexteRetourSynchro(texte: String, estPositif: Boolean, onFermer: () -> Unit) {
    Spacer(modifier = Modifier.height(10.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = texte,
            fontSize = 11.sp,
            color = if (estPositif) AppColors.SuccessGreen else AppColors.ErrorRed,
            modifier = Modifier.weight(1f)
        )
        PetitBoutonTexte(onClick = onFermer, texte = "OK")
    }
}

@Composable
private fun PetitBoutonTexte(onClick: () -> Unit, texte: String) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.TexteSecondaireSurNoir),
        border = BorderStroke(1.dp, AppColors.BordureSurNoir),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(texte, fontSize = 11.sp)
    }
}
