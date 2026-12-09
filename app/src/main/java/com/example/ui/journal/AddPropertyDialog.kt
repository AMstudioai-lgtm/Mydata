package com.example.ui.journal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.domain.model.FORMAT_DOLLAR
import com.example.domain.model.FORMAT_PERCENT
import com.example.domain.model.FORMAT_PLAIN
import com.example.ui.theme.AppColors
import com.example.ui.theme.SurfaceCarteThemee

@Composable
fun AddPropertyDialog(
    onDismiss: () -> Unit,
    onAddProperty: (name: String, kind: String, options: List<String>, format: String?) -> Unit
) {
    var nomPropriete by remember { mutableStateOf("") }
    var typeSelectionne by remember { mutableStateOf("text") }
    var texteOptions by remember { mutableStateOf("Gain, Perte, Break-Even") }
    var formatSelectionne by remember { mutableStateOf(FORMAT_PLAIN) }
    var menuTypeOuvert by remember { mutableStateOf(false) }
    var menuFormatOuvert by remember { mutableStateOf(false) }
    var messageErreur by remember { mutableStateOf<String?>(null) }

    val libellesTypes = mapOf(
        "text" to "Texte",
        "number" to "Nombre",
        "date" to "Date",
        "select" to "Sélection"
    )

    val libellesFormats = mapOf(
        FORMAT_PLAIN to "Nom libre",
        FORMAT_PERCENT to "Pourcentage",
        FORMAT_DOLLAR to "Dollars"
    )

    Dialog(onDismissRequest = onDismiss) {
        SurfaceCarteThemee(
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_property_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Nouvelle propriété",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextePrincipalSurNoir
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = nomPropriete,
                    onValueChange = {
                        nomPropriete = it
                        messageErreur = null
                    },
                    label = { Text("Nom de la colonne") },
                    placeholder = { Text("ex: P&L ($), Stratégie, Lot") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.TextePrincipalSurNoir,
                        unfocusedBorderColor = AppColors.BordureSurNoir,
                        focusedTextColor = AppColors.TextePrincipalSurNoir,
                        unfocusedTextColor = AppColors.TextePrincipalSurNoir,
                        focusedLabelColor = AppColors.TexteSecondaireSurNoir,
                        unfocusedLabelColor = AppColors.TexteDiscretSurNoir,
                        focusedPlaceholderColor = AppColors.TexteDiscretSurNoir,
                        unfocusedPlaceholderColor = AppColors.TexteDiscretSurNoir,
                        cursorColor = AppColors.TextePrincipalSurNoir,
                        focusedContainerColor = AppColors.SurfaceChampSurNoir,
                        unfocusedContainerColor = AppColors.SurfaceChampSurNoir
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("property_name_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Type de données",
                    fontSize = 12.sp,
                    color = AppColors.TexteSecondaireSurNoir
                )
                Spacer(modifier = Modifier.height(4.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { menuTypeOuvert = true }
                            .testTag("property_type_selector"),
                        shape = RoundedCornerShape(6.dp),
                        color = AppColors.SurfaceChampSurNoir,
                        border = BorderStroke(1.dp, AppColors.BordureSurNoir)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = libellesTypes[typeSelectionne] ?: "Texte",
                                color = AppColors.TextePrincipalSurNoir,
                                fontSize = 14.sp
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Choisir",
                                tint = AppColors.IconeGriseSection
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuTypeOuvert,
                        onDismissRequest = { menuTypeOuvert = false },
                        modifier = Modifier
                            .background(AppColors.SurfaceCarteNoire)
                            .testTag("property_type_dropdown")
                    ) {
                        libellesTypes.forEach { (cleType, libelle) ->
                            DropdownMenuItem(
                                text = { Text(libelle, color = AppColors.TextePrincipalSurNoir) },
                                onClick = {
                                    typeSelectionne = cleType
                                    menuTypeOuvert = false
                                }
                            )
                        }
                    }
                }

                if (typeSelectionne == "number") {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Format",
                        fontSize = 12.sp,
                        color = AppColors.TexteSecondaireSurNoir,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { menuFormatOuvert = true }
                                .testTag("property_format_selector"),
                            shape = RoundedCornerShape(6.dp),
                            color = AppColors.SurfaceChampSurNoir,
                            border = BorderStroke(1.dp, AppColors.BordureSurNoir)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = libellesFormats[formatSelectionne] ?: "Nom libre",
                                    color = AppColors.TextePrincipalSurNoir,
                                    fontSize = 14.sp
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Choisir",
                                    tint = AppColors.IconeGriseSection
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = menuFormatOuvert,
                            onDismissRequest = { menuFormatOuvert = false },
                            modifier = Modifier
                                .background(AppColors.SurfaceCarteNoire)
                                .testTag("property_format_dropdown")
                        ) {
                            libellesFormats.forEach { (cleFormat, libelle) ->
                                DropdownMenuItem(
                                    text = { Text(libelle, color = AppColors.TextePrincipalSurNoir) },
                                    onClick = {
                                        formatSelectionne = cleFormat
                                        menuFormatOuvert = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (typeSelectionne == "select") {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = texteOptions,
                        onValueChange = { texteOptions = it },
                        label = { Text("Options (séparées par des virgules)") },
                        placeholder = { Text("Long, Short") },
                        singleLine = false,
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.TextePrincipalSurNoir,
                            unfocusedBorderColor = AppColors.BordureSurNoir,
                            focusedTextColor = AppColors.TextePrincipalSurNoir,
                            unfocusedTextColor = AppColors.TextePrincipalSurNoir,
                            focusedLabelColor = AppColors.TexteSecondaireSurNoir,
                            unfocusedLabelColor = AppColors.TexteDiscretSurNoir,
                            focusedPlaceholderColor = AppColors.TexteDiscretSurNoir,
                            unfocusedPlaceholderColor = AppColors.TexteDiscretSurNoir,
                            cursorColor = AppColors.TextePrincipalSurNoir,
                            focusedContainerColor = AppColors.SurfaceChampSurNoir,
                            unfocusedContainerColor = AppColors.SurfaceChampSurNoir
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("property_options_input")
                    )
                }

                if (messageErreur != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = messageErreur ?: "",
                        color = AppColors.ErrorRed,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, AppColors.BordureSurNoir),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AppColors.TexteSecondaireSurNoir
                        )
                    ) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (nomPropriete.isBlank()) {
                                messageErreur = "Veuillez entrer un nom de colonne"
                                return@Button
                            }
                            val optionsParsees = if (typeSelectionne == "select") {
                                texteOptions.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                            } else {
                                emptyList()
                            }
                            if (typeSelectionne == "select" && optionsParsees.isEmpty()) {
                                messageErreur = "Veuillez ajouter au moins une option"
                                return@Button
                            }
                            val formatFinal = if (typeSelectionne == "number") formatSelectionne else null
                            onAddProperty(nomPropriete, typeSelectionne, optionsParsees, formatFinal)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.BoutonSurCarteNoire,
                            contentColor = AppColors.TexteBoutonSurCarteNoire
                        ),
                        modifier = Modifier.testTag("property_confirm_button")
                    ) {
                        Text("Ajouter")
                    }
                }
            }
        }
    }
}
