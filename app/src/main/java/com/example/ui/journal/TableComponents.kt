package com.example.ui.journal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.LastPage
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.entity.EntryRowEntity
import com.example.data.db.entity.PropertyEntity
import com.example.domain.logic.formatNumberValue
import com.example.domain.model.CalculationMode
import com.example.domain.model.ColumnNumberStats
import com.example.ui.theme.AppColors
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
internal fun TableHeaderRow(
    properties: List<PropertyEntity>,
    primaryColumnWidth: Dp,
    regularColumnWidth: Dp,
    actionColumnWidth: Dp,
    sortPropertyId: String?,
    sortAscending: Boolean?,
    onToggleSort: (String) -> Unit,
    onDeleteProperty: (String) -> Unit,
    onEditProperty: (PropertyEntity) -> Unit,
    onMoveProperty: (String, Int) -> Unit,
    onMovePropertyToFront: (String) -> Unit,
    onMovePropertyToBack: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val estVerrePoli = AppColors.EstModeVerrePoli
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .background(if (estVerrePoli) Color.Transparent else AppColors.SurfaceCarteNoire)
                .height(48.dp)
                .then(
                    if (estVerrePoli) Modifier else Modifier.border(1.dp, AppColors.BordureSurNoir)
                )
        ) {
            properties.forEachIndexed { index, prop ->
                val estPremiere = index == 0
                val largeur = if (estPremiere) primaryColumnWidth else regularColumnWidth

                CelluleEnteteColonne(
                    propriete = prop,
                    index = index,
                    estDerniere = index == properties.lastIndex,
                    largeur = largeur,
                    idColonneTri = sortPropertyId,
                    triAscendant = sortAscending,
                    onToggleSort = onToggleSort,
                    onEditProperty = onEditProperty,
                    onDeleteProperty = onDeleteProperty,
                    onMoveProperty = onMoveProperty,
                    onMovePropertyToFront = onMovePropertyToFront,
                    onMovePropertyToBack = onMovePropertyToBack
                )
            }

            Box(
                modifier = Modifier
                    .width(actionColumnWidth)
                    .height(48.dp)
                    .then(
                        if (estVerrePoli) Modifier else Modifier.border(0.5.dp, AppColors.BordureSurNoir)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#",
                    color = AppColors.TexteDiscretSurNoir,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (estVerrePoli) {
            HorizontalDivider(thickness = 1.dp, color = AppColors.BordureVerreBas)
        }
    }
}

@Composable
private fun CelluleEnteteColonne(
    propriete: PropertyEntity,
    index: Int,
    estDerniere: Boolean,
    largeur: Dp,
    idColonneTri: String?,
    triAscendant: Boolean?,
    onToggleSort: (String) -> Unit,
    onEditProperty: (PropertyEntity) -> Unit,
    onDeleteProperty: (String) -> Unit,
    onMoveProperty: (String, Int) -> Unit,
    onMovePropertyToFront: (String) -> Unit,
    onMovePropertyToBack: (String) -> Unit
) {
    val estPremiere = index == 0
    var menuOuvert by remember { mutableStateOf(false) }

    val libelleType = when (propriete.kind) {
        "text" -> "txt"
        "number" -> "num"
        "date" -> "date"
        "select" -> "sel"
        else -> propriete.kind
    }

    val estVerrePoli = AppColors.EstModeVerrePoli
    Box(
        modifier = Modifier
            .width(largeur)
            .height(48.dp)
            .then(
                if (estVerrePoli) Modifier else Modifier.border(0.5.dp, AppColors.BordureSurNoir)
            )
            .clickable { onToggleSort(propriete.id) }
            .padding(horizontal = 8.dp)
            .testTag("column_header_$index"),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (estPremiere) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Colonne principale",
                    tint = AppColors.IconeGriseSection,
                    modifier = Modifier
                        .size(13.dp)
                        .padding(end = 2.dp)
                )
            }

            Text(
                text = propriete.name + when {
                    propriete.id == idColonneTri && triAscendant == true -> " ▲"
                    propriete.id == idColonneTri && triAscendant == false -> " ▼"
                    else -> ""
                },
                color = AppColors.TextePrincipalSurNoir,
                fontSize = 13.sp,
                fontWeight = if (estPremiere) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = if (estPremiere) "PRI" else libelleType.uppercase(),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = if (estPremiere) AppColors.TexteSecondaireSurNoir else AppColors.TexteDiscretSurNoir
            )

            Box {
                IconButton(
                    onClick = { menuOuvert = true },
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("column_menu_button_${index}")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options de colonne",
                        tint = AppColors.IconeGriseSection,
                        modifier = Modifier.size(14.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuOuvert,
                    onDismissRequest = { menuOuvert = false },
                    modifier = Modifier.background(AppColors.SurfaceCarteNoire)
                ) {
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = AppColors.IconeGriseSection,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Modifier", color = AppColors.TextePrincipalSurNoir, fontSize = 12.sp)
                            }
                        },
                        onClick = {
                            onEditProperty(propriete)
                            menuOuvert = false
                        }
                    )

                    HorizontalDivider(color = AppColors.BordureSurNoir)

                    if (!estPremiere) {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.FirstPage,
                                        contentDescription = null,
                                        tint = AppColors.IconeGriseSection,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Passer tout devant", color = AppColors.TextePrincipalSurNoir, fontSize = 12.sp)
                                }
                            },
                            onClick = {
                                onMovePropertyToFront(propriete.id)
                                menuOuvert = false
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        tint = AppColors.IconeGriseSection,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Déplacer à gauche", color = AppColors.TextePrincipalSurNoir, fontSize = 12.sp)
                                }
                            },
                            onClick = {
                                onMoveProperty(propriete.id, -1)
                                menuOuvert = false
                            }
                        )
                    }

                    if (!estDerniere) {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = AppColors.IconeGriseSection,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Déplacer à droite", color = AppColors.TextePrincipalSurNoir, fontSize = 12.sp)
                                }
                            },
                            onClick = {
                                onMoveProperty(propriete.id, 1)
                                menuOuvert = false
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.LastPage,
                                        contentDescription = null,
                                        tint = AppColors.IconeGriseSection,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Passer tout derrière", color = AppColors.TextePrincipalSurNoir, fontSize = 12.sp)
                                }
                            },
                            onClick = {
                                onMovePropertyToBack(propriete.id)
                                menuOuvert = false
                            }
                        )
                    }

                    HorizontalDivider(color = AppColors.BordureSurNoir)

                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = null,
                                    tint = AppColors.ErrorRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Supprimer la colonne", color = AppColors.ErrorRed, fontSize = 12.sp)
                            }
                        },
                        onClick = {
                            onDeleteProperty(propriete.id)
                            menuOuvert = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun TableFooterRow(
    properties: List<PropertyEntity>,
    rows: List<EntryRowEntity>,
    calculationMode: CalculationMode,
    numberStats: Map<String, ColumnNumberStats>,
    primaryColumnWidth: Dp,
    regularColumnWidth: Dp,
    actionColumnWidth: Dp,
    onToggleCalculation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estVerrePoli = AppColors.EstModeVerrePoli
    Column(modifier = modifier) {
        if (estVerrePoli) {
            HorizontalDivider(thickness = 1.dp, color = AppColors.BordureVerreBas)
        }
        Row(
            modifier = Modifier
                .background(if (estVerrePoli) Color.Transparent else AppColors.SurfaceCarteNoire)
                .height(44.dp)
                .then(
                    if (estVerrePoli) Modifier else Modifier.border(1.dp, AppColors.BordureSurNoir)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            properties.forEachIndexed { colIndex, prop ->
                val estPremiere = colIndex == 0
                val largeur = if (estPremiere) primaryColumnWidth else regularColumnWidth

                Box(
                    modifier = Modifier
                        .width(largeur)
                        .height(44.dp)
                        .then(
                            if (estVerrePoli) Modifier else Modifier.border(0.5.dp, AppColors.BordureSurNoir)
                        )
                        .padding(horizontal = 8.dp)
                        .clickable(onClick = onToggleCalculation),
                    contentAlignment = Alignment.CenterStart
                ) {
                if (prop.kind == "number") {
                    val stats = numberStats[prop.id] ?: ColumnNumberStats()
                    val texteAffiche = if (calculationMode == CalculationMode.SUM) {
                        "Σ " + formatNumberValue(stats.sum, prop.format)
                    } else {
                        "moy " + formatNumberValue(stats.avg, prop.format)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = texteAffiche,
                            color = AppColors.TextePrincipalSurNoir,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (calculationMode == CalculationMode.SUM) "SUM" else "AVG",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.sp,
                            color = AppColors.TexteSecondaireSurNoir
                        )
                    }
                } else if (estPremiere) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = AppColors.SurfaceLigneAlterneeNoire,
                        border = BorderStroke(1.dp, AppColors.BordureSurNoir),
                        modifier = Modifier
                            .clickable(onClick = onToggleCalculation)
                            .testTag("footer_calc_mode_toggle")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = null,
                                tint = AppColors.IconeGriseSection,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (calculationMode == CalculationMode.SUM) "Mode: Somme" else "Mode: Moyenne",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = AppColors.TextePrincipalSurNoir
                            )
                        }
                    }
                } else {
                    Text(
                        text = "—",
                        color = AppColors.TexteDiscretSurNoir,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .width(actionColumnWidth)
                .height(44.dp)
                .then(
                    if (estVerrePoli) Modifier else Modifier.border(0.5.dp, AppColors.BordureSurNoir)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${rows.size}",
                color = AppColors.TexteSecondaireSurNoir,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
        }
    }
}
