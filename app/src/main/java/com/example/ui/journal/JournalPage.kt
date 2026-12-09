package com.example.ui.journal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.db.entity.EntryRowEntity
import com.example.data.db.entity.JournalEntity
import com.example.data.db.entity.PropertyEntity
import com.example.data.db.toDomain
import com.example.domain.logic.TableQueryCalculator
import com.example.ui.theme.AppColors
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SurfaceCarteThemee

@Composable
fun JournalPage(
    selectedJournal: JournalEntity?,
    properties: List<PropertyEntity>,
    rows: List<EntryRowEntity>,
    hasAnyJournals: Boolean,
    onCreateJournal: () -> Unit,
    onDeleteJournal: (String) -> Unit,
    onAddProperty: (name: String, kind: String, options: List<String>, format: String?) -> Unit,
    onDeleteProperty: (String) -> Unit,
    onUpdateProperty: (propertyId: String, name: String, kind: String, options: List<String>, format: String?) -> Unit,
    onAddRow: () -> Unit,
    onUpdateCell: (rowId: String, propId: String, value: Any?) -> Unit,
    onDeleteRow: (rowId: String) -> Unit,
    onMoveProperty: (propId: String, delta: Int) -> Unit,
    onMovePropertyToFront: (propId: String) -> Unit,
    onMovePropertyToBack: (propId: String) -> Unit,
    onOpenRow: (EntryRowEntity) -> Unit,
    query: String = "",
    onQueryChange: (String) -> Unit = {},
    sortPropertyId: String? = null,
    sortAscending: Boolean? = null,
    onToggleSort: (String) -> Unit = {},
    onRenameJournal: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var afficherDialogueAjoutPropriete by remember { mutableStateOf(false) }
    var proprieteAEditer by remember { mutableStateOf<PropertyEntity?>(null) }
    var afficherConfirmationSuppression by remember { mutableStateOf(false) }
    var afficherDialogueRenommage by remember { mutableStateOf(false) }

    var requeteLocale by remember(query) { mutableStateOf(query) }
    var idTriLocal by remember(sortPropertyId) { mutableStateOf(sortPropertyId) }
    var triAscendantLocal by remember(sortAscending) { mutableStateOf(sortAscending) }
    val requeteEffective = requeteLocale
    val lignesVisibles = remember(rows, properties, requeteEffective, idTriLocal, triAscendantLocal) {
        val visibleDomain = TableQueryCalculator.visibleRows(
            rows = rows.map { it.toDomain() },
            properties = properties.map { it.toDomain() },
            query = requeteEffective,
            sortPropertyId = idTriLocal,
            sortAscending = triAscendantLocal
        )
        val parId = rows.associateBy { it.id }
        visibleDomain.mapNotNull { parId[it.id] }
    }

    if (!hasAnyJournals || selectedJournal == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                SurfaceCarteThemee(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.LibraryBooks,
                            contentDescription = null,
                            tint = AppColors.IconeGriseSection,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Aucune base de données",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextePrincipalSurClair
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Crée ta première base de données dynamique pour gérer et analyser toutes tes données.",
                    fontSize = 13.sp,
                    color = AppColors.TexteSecondaireSurClair,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(0.85f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onCreateJournal,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Accent,
                        contentColor = AppColors.OnAccent
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("create_database_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Créer une database",
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxSize()
        ) {
            // Carte d'en-tête de la base de données
            SurfaceCarteThemee(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.LibraryBooks,
                            contentDescription = null,
                            tint = AppColors.IconeGriseSection,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = selectedJournal.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.TextePrincipalSurNoir
                        )
                        IconButton(
                            onClick = { afficherDialogueRenommage = true },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("rename_journal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Renommer la database",
                                tint = AppColors.IconeGriseSection,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${lignesVisibles.size}",
                            fontSize = 12.sp,
                            fontFamily = JetBrainsMonoFamily,
                            color = AppColors.TexteSecondaireSurNoir
                        )
                    }

                    IconButton(
                        onClick = { afficherConfirmationSuppression = true },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("delete_journal_header_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Supprimer la database",
                            tint = AppColors.IconeGriseSection,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Recherche plein-texte sur fond blanc avec bordure noire/grise nette
            if (properties.isNotEmpty()) {
                OutlinedTextField(
                    value = requeteEffective,
                    onValueChange = {
                        requeteLocale = it
                        onQueryChange(it)
                    },
                    placeholder = {
                        Text(
                            text = "Rechercher…",
                            color = AppColors.TexteDiscretSurClair,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = AppColors.IconeGriseSurClair,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = AppColors.TextePrincipalSurClair,
                        fontSize = 13.sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (AppColors.EstThemeSombre) {
                            AppColors.BordureVerreHaut
                        } else {
                            AppColors.BordureSurClair
                        },
                        unfocusedBorderColor = if (AppColors.EstThemeSombre) {
                            AppColors.BordureVerreBas
                        } else {
                            AppColors.BordureSubtileSurClair
                        },
                        cursorColor = AppColors.TextePrincipalSurClair,
                        focusedContainerColor = if (AppColors.EstThemeSombre) {
                            AppColors.SurfaceCarteNoire
                        } else {
                            AppColors.FondPageHalo
                        },
                        unfocusedContainerColor = if (AppColors.EstThemeSombre) {
                            AppColors.SurfaceCarteNoire
                        } else {
                            AppColors.FondPageHalo
                        }
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("table_search_field")
                )
            }

            // Corps : état vide noir ou tableau aux lignes noires
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                if (properties.isEmpty()) {
                    SurfaceCarteThemee(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ViewColumn,
                                contentDescription = null,
                                tint = AppColors.IconeGriseSection,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Table vide",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = AppColors.TextePrincipalSurNoir
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ajoute ta première propriété pour configurer les colonnes de ton journal.",
                                fontSize = 13.sp,
                                color = AppColors.TexteSecondaireSurNoir,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { afficherDialogueAjoutPropriete = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppColors.BoutonSurCarteNoire,
                                    contentColor = AppColors.TexteBoutonSurCarteNoire
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("add_first_property_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ajouter propriété")
                            }
                        }
                    }
                } else {
                    TableView(
                        properties = properties,
                        rows = lignesVisibles,
                        onUpdateCell = onUpdateCell,
                        onDeleteRow = onDeleteRow,
                        onDeleteProperty = onDeleteProperty,
                        onEditProperty = { proprieteAEditer = it },
                        onMoveProperty = onMoveProperty,
                        onMovePropertyToFront = onMovePropertyToFront,
                        onMovePropertyToBack = onMovePropertyToBack,
                        onOpenRow = onOpenRow,
                        sortPropertyId = idTriLocal,
                        sortAscending = triAscendantLocal,
                        onToggleSort = { propId ->
                            if (idTriLocal != propId) {
                                idTriLocal = propId
                                triAscendantLocal = true
                            } else when (triAscendantLocal) {
                                true -> triAscendantLocal = false
                                else -> {
                                    idTriLocal = null
                                    triAscendantLocal = null
                                }
                            }
                            onToggleSort(propId)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Barre de commande inférieure
            SurfaceCarteThemee(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { afficherDialogueAjoutPropriete = true },
                        border = BorderStroke(1.dp, AppColors.BordureSurNoir),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = AppColors.SurfaceLigneAlterneeNoire,
                            contentColor = AppColors.TextePrincipalSurNoir
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("add_property_command_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewColumn,
                            contentDescription = null,
                            tint = AppColors.IconeGriseSection,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Propriété",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = onAddRow,
                        enabled = properties.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.BoutonSurCarteNoire,
                            contentColor = AppColors.TexteBoutonSurCarteNoire,
                            disabledContainerColor = AppColors.SurfaceLigneAlterneeNoire,
                            disabledContentColor = AppColors.TexteDiscretSurNoir
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("add_row_command_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ligne",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    if (afficherDialogueAjoutPropriete) {
        AddPropertyDialog(
            onDismiss = { afficherDialogueAjoutPropriete = false },
            onAddProperty = onAddProperty
        )
    }

    if (proprieteAEditer != null) {
        EditPropertyDialog(
            property = proprieteAEditer!!,
            onDismiss = { proprieteAEditer = null },
            onUpdateProperty = onUpdateProperty
        )
    }

    if (afficherConfirmationSuppression && selectedJournal != null) {
        Dialog(onDismissRequest = { afficherConfirmationSuppression = false }) {
            SurfaceCarteThemee(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Supprimer ${selectedJournal.name} ?",
                        color = AppColors.TextePrincipalSurNoir,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Suppression définitive, avec toutes ses lignes et propriétés.",
                        color = AppColors.TexteSecondaireSurNoir,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { afficherConfirmationSuppression = false }
                        ) {
                            Text("Annuler", color = AppColors.TexteSecondaireSurNoir)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onDeleteJournal(selectedJournal.id)
                                afficherConfirmationSuppression = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.ErrorRed,
                                contentColor = AppColors.TexteSurAlerte
                            )
                        ) {
                            Text("Supprimer")
                        }
                    }
                }
            }
        }
    }

    if (afficherDialogueRenommage && selectedJournal != null) {
        var texteRenommage by remember(selectedJournal.id) { mutableStateOf(selectedJournal.name) }
        Dialog(onDismissRequest = { afficherDialogueRenommage = false }) {
            SurfaceCarteThemee(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Renommer la database",
                        color = AppColors.TextePrincipalSurNoir,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = texteRenommage,
                        onValueChange = { texteRenommage = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = AppColors.TextePrincipalSurNoir,
                            fontSize = 14.sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.TextePrincipalSurNoir,
                            unfocusedBorderColor = AppColors.BordureSurNoir,
                            cursorColor = AppColors.TextePrincipalSurNoir,
                            focusedContainerColor = AppColors.SurfaceChampSurNoir,
                            unfocusedContainerColor = AppColors.SurfaceChampSurNoir
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rename_journal_field")
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { afficherDialogueRenommage = false }
                        ) {
                            Text("Annuler", color = AppColors.TexteSecondaireSurNoir)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onRenameJournal(selectedJournal.id, texteRenommage.trim())
                                afficherDialogueRenommage = false
                            },
                            enabled = texteRenommage.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.BoutonSurCarteNoire,
                                contentColor = AppColors.TexteBoutonSurCarteNoire,
                                disabledContainerColor = AppColors.SurfaceLigneAlterneeNoire,
                                disabledContentColor = AppColors.TexteDiscretSurNoir
                            ),
                            modifier = Modifier.testTag("rename_journal_confirm")
                        ) {
                            Text("Renommer")
                        }
                    }
                }
            }
        }
    }
}
