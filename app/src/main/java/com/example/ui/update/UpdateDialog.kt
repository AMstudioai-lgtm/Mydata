package com.example.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.update.UpdateInfo
import com.example.ui.theme.AppColors
import com.example.ui.theme.SurfaceCarteThemee

@Composable
fun UpdateDialog(info: UpdateInfo, onDownload: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        SurfaceCarteThemee(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Mise à jour disponible",
                    color = AppColors.TextePrincipalSurNoir,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "La version ${info.version} est disponible.\n\n" +
                        "Vos données locales sont conservées si vous mettez à jour " +
                        "sans désinstaller l'application.",
                    color = AppColors.TexteSecondaireSurNoir,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Plus tard", color = AppColors.TexteSecondaireSurNoir)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onDownload,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.BoutonSurCarteNoire,
                            contentColor = AppColors.TexteBoutonSurCarteNoire
                        )
                    ) {
                        Text("Télécharger")
                    }
                }
            }
        }
    }
}
