package com.example.ui.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.entity.EntryRowEntity
import com.example.data.db.entity.PropertyEntity
import com.example.data.db.toDomain
import com.example.domain.logic.TableQueryCalculator
import com.example.domain.model.CalculationMode
import com.example.ui.theme.AppColors
import com.example.ui.theme.SurfaceCarteThemee

@Composable
fun TableView(
    properties: List<PropertyEntity>,
    rows: List<EntryRowEntity>,
    onUpdateCell: (rowId: String, propId: String, value: Any?) -> Unit,
    onDeleteRow: (rowId: String) -> Unit,
    onDeleteProperty: (propId: String) -> Unit,
    onEditProperty: (PropertyEntity) -> Unit,
    onMoveProperty: (propId: String, delta: Int) -> Unit,
    onMovePropertyToFront: (propId: String) -> Unit,
    onMovePropertyToBack: (propId: String) -> Unit,
    onOpenRow: (EntryRowEntity) -> Unit,
    sortPropertyId: String? = null,
    sortAscending: Boolean? = null,
    onToggleSort: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val defilementHorizontal = rememberScrollState()
    val defilementVertical = rememberScrollState()

    val largeurColonnePrincipale = 160.dp
    val largeurColonneStandard = 140.dp
    val largeurColonneActions = 52.dp

    var modeCalcul by remember { mutableStateOf(CalculationMode.SUM) }

    val statistiquesNombres = remember(properties, rows) {
        TableQueryCalculator.computeNumberStats(
            properties = properties.map { it.toDomain() },
            rows = rows.map { it.toDomain() }
        )
    }

    SurfaceCarteThemee(
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TableHeaderRow(
                properties = properties,
                primaryColumnWidth = largeurColonnePrincipale,
                regularColumnWidth = largeurColonneStandard,
                actionColumnWidth = largeurColonneActions,
                sortPropertyId = sortPropertyId,
                sortAscending = sortAscending,
                onToggleSort = onToggleSort,
                onDeleteProperty = onDeleteProperty,
                onEditProperty = onEditProperty,
                onMoveProperty = onMoveProperty,
                onMovePropertyToFront = onMovePropertyToFront,
                onMovePropertyToBack = onMovePropertyToBack,
                modifier = Modifier.horizontalScroll(defilementHorizontal)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (rows.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aucune ligne. Clique sur '+ Ligne' pour commencer.",
                            color = AppColors.TexteSecondaireSurNoir,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .verticalScroll(defilementVertical)
                            .horizontalScroll(defilementHorizontal)
                    ) {
                        val estVerrePoli = AppColors.EstModeVerrePoli
                        rows.forEachIndexed { indexLigne, row ->
                            val valeursLigne = remember(row.valuesJson) {
                                TableQueryCalculator.parseCellMap(row.valuesJson)
                            }
                            val fondLigne = if (estVerrePoli) {
                                if (indexLigne % 2 == 0) Color.Transparent else AppColors.SurfaceLigneAlterneeNoire
                            } else {
                                if (indexLigne % 2 == 0) AppColors.SurfaceCarteNoire else AppColors.SurfaceLigneAlterneeNoire
                            }

                            Column {
                                Row(
                                    modifier = Modifier
                                        .height(44.dp)
                                        .background(fondLigne)
                                        .then(
                                            if (estVerrePoli) {
                                                Modifier
                                            } else {
                                                Modifier.border(0.5.dp, AppColors.BordureSurNoir)
                                            }
                                        )
                                ) {
                                    properties.forEachIndexed { indexColonne, prop ->
                                        val estPremiere = indexColonne == 0
                                        val largeur = if (estPremiere) largeurColonnePrincipale else largeurColonneStandard
                                        val valeurCellule = valeursLigne[prop.id].orEmpty()

                                        Box(
                                            modifier = Modifier
                                                .width(largeur)
                                                .height(44.dp)
                                                .then(
                                                    if (estVerrePoli) {
                                                        Modifier
                                                    } else {
                                                        Modifier.border(0.5.dp, AppColors.BordureSurNoir)
                                                    }
                                                )
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(modifier = Modifier.weight(1f)) {
                                                    when (prop.kind) {
                                                        "text" -> TextCell(
                                                            value = valeurCellule,
                                                            onValueChange = { onUpdateCell(row.id, prop.id, it) }
                                                        )
                                                        "number" -> NumberCell(
                                                            value = valeurCellule,
                                                            onValueChange = { onUpdateCell(row.id, prop.id, it) },
                                                            format = prop.format
                                                        )
                                                        "date" -> DateCell(
                                                            value = valeurCellule,
                                                            onValueChange = { onUpdateCell(row.id, prop.id, it) }
                                                        )
                                                        "select" -> SelectCell(
                                                            value = valeurCellule,
                                                            optionsJson = prop.optionsJson,
                                                            onValueChange = { onUpdateCell(row.id, prop.id, it) }
                                                        )
                                                    }
                                                }

                                                if (estPremiere) {
                                                    IconButton(
                                                        onClick = { onOpenRow(row) },
                                                        modifier = Modifier
                                                            .size(30.dp)
                                                            .padding(end = 4.dp)
                                                            .testTag("open_row_pencil_button_${indexLigne}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Edit,
                                                            contentDescription = "Ouvrir la page de l'élément",
                                                            tint = AppColors.IconeGriseSection,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(largeurColonneActions)
                                            .height(44.dp)
                                            .then(
                                                if (estVerrePoli) {
                                                    Modifier
                                                } else {
                                                    Modifier.border(0.5.dp, AppColors.BordureSurNoir)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        IconButton(
                                            onClick = { onDeleteRow(row.id) },
                                            modifier = Modifier
                                                .size(32.dp)
                                                .testTag("delete_row_button_${indexLigne}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Supprimer ligne",
                                                tint = AppColors.IconeGriseSection,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                                if (estVerrePoli) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = AppColors.BordureVerreBas
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.imePadding()) {
                TableFooterRow(
                    properties = properties,
                    rows = rows,
                    calculationMode = modeCalcul,
                    numberStats = statistiquesNombres,
                    primaryColumnWidth = largeurColonnePrincipale,
                    regularColumnWidth = largeurColonneStandard,
                    actionColumnWidth = largeurColonneActions,
                    onToggleCalculation = { modeCalcul = modeCalcul.toggle() },
                    modifier = Modifier.horizontalScroll(defilementHorizontal)
                )
            }
        }
    }
}
