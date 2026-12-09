package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.auth.AuthState
import com.example.ui.theme.AppColors

@Composable
fun AuthButton(
    authState: AuthState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (libelle, icone) = when (authState) {
        is AuthState.LoggedIn -> {
            val brut = authState.session.displayName?.takeIf { it.isNotBlank() }
                ?: authState.session.email
            val affiche = if (brut.length > 18) brut.take(15) + "…" else brut
            affiche to Icons.Default.AccountCircle
        }
        else -> "Google" to Icons.AutoMirrored.Filled.Login
    }

    OutlinedButton(
        onClick = onClick,
        modifier = modifier.testTag("auth_button"),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (AppColors.EstThemeSombre) AppColors.BordureVerreHaut else AppColors.BordureSurNoir
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (AppColors.EstThemeSombre) {
                AppColors.SurfaceLigneAlterneeNoire
            } else {
                AppColors.SurfaceCarteNoire
            },
            contentColor = AppColors.TextePrincipalSurNoir
        ),
        contentPadding = ButtonDefaults.ContentPadding
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icone,
                contentDescription = libelle,
                tint = AppColors.IconeGriseSection,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = libelle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
