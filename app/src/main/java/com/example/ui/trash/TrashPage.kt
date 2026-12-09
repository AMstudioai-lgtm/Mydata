package com.example.ui.trash

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.db.entity.EntryRowEntity
import com.example.data.db.entity.JournalEntity
import com.example.domain.logic.TableQueryCalculator
import com.example.ui.theme.AppColors
import com.example.ui.theme.SurfaceCarteThemee

@Composable
fun TrashPage(
    trashedJournals: List<JournalEntity>,
    allJournals: List<JournalEntity>,
    trashedRows: List<EntryRowEntity>,
    onRestoreJournal: (String) -> Unit,
    onPurgeJournal: (String) -> Unit,
    onRestoreRow: (String) -> Unit,
    onPurgeRow: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var journalAPurger by remember { mutableStateOf<JournalEntity?>(null) }
    var ligneAPurger by remember { mutableStateOf<EntryRowEntity?>(null) }

    if (trashedJournals.isEmpty() && trashedRows.isEmpty()) {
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
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = AppColors.IconeGriseSection,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Corbeille vide",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextePrincipalSurClair
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Les tables et lignes supprimées apparaîtront ici.",
                    fontSize = 13.sp,
                    color = AppColors.TexteSecondaireSurClair
                )
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Tables supprimées (${trashedJournals.size})",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextePrincipalSurClair
        )
        if (trashedJournals.isEmpty()) {
            Text(
                text = "Aucune table supprimée.",
                fontSize = 13.sp,
                color = AppColors.TexteDiscretSurClair
            )
        } else {
            trashedJournals.forEachIndexed { index, journal ->
                SurfaceCarteThemee(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("trashed_journal_$index")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = journal.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.TextePrincipalSurNoir,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onRestoreJournal(journal.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.BoutonSurCarteNoire,
                                contentColor = AppColors.TexteBoutonSurCarteNoire
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("restore_journal_button_$index")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestoreFromTrash,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Restaurer", fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { journalAPurger = journal },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.ErrorRed,
                                contentColor = AppColors.TexteSurAlerte
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("purge_journal_button_$index")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Supprimer définitivement", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Text(
            text = "Lignes supprimées (${trashedRows.size})",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextePrincipalSurClair
        )
        if (trashedRows.isEmpty()) {
            Text(
                text = "Aucune ligne supprimée.",
                fontSize = 13.sp,
                color = AppColors.TexteDiscretSurClair
            )
        } else {
            trashedRows.forEachIndexed { index, row ->
                val nomTable = allJournals.find { it.id == row.journalId }?.name ?: "Table inconnue"
                SurfaceCarteThemee(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("trashed_row_$index")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Text(
                            text = nomTable,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.TextePrincipalSurNoir,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = TableQueryCalculator.rowPreview(row.valuesJson),
                            fontSize = 13.sp,
                            color = AppColors.TexteSecondaireSurNoir,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row {
                            Button(
                                onClick = { onRestoreRow(row.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppColors.BoutonSurCarteNoire,
                                    contentColor = AppColors.TexteBoutonSurCarteNoire
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("restore_row_button_$index")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestoreFromTrash,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Restaurer", fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { ligneAPurger = row },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppColors.ErrorRed,
                                    contentColor = AppColors.TexteSurAlerte
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("purge_row_button_$index")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteForever,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Supprimer définitivement", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (journalAPurger != null) {
        Dialog(onDismissRequest = { journalAPurger = null }) {
            SurfaceCarteThemee(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Supprimer définitivement « ${journalAPurger!!.name} » ?",
                        color = AppColors.TextePrincipalSurNoir,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Cette action est irréversible, avec toutes ses lignes et propriétés.",
                        color = AppColors.TexteSecondaireSurNoir,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { journalAPurger = null }) {
                            Text("Annuler", color = AppColors.TexteSecondaireSurNoir)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onPurgeJournal(journalAPurger!!.id)
                                journalAPurger = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.ErrorRed,
                                contentColor = AppColors.TexteSurAlerte
                            )
                        ) {
                            Text("Supprimer définitivement")
                        }
                    }
                }
            }
        }
    }

    if (ligneAPurger != null) {
        Dialog(onDismissRequest = { ligneAPurger = null }) {
            SurfaceCarteThemee(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Supprimer définitivement cette ligne ?",
                        color = AppColors.TextePrincipalSurNoir,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Cette action est irréversible.",
                        color = AppColors.TexteSecondaireSurNoir,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { ligneAPurger = null }) {
                            Text("Annuler", color = AppColors.TexteSecondaireSurNoir)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onPurgeRow(ligneAPurger!!.id)
                                ligneAPurger = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.ErrorRed,
                                contentColor = AppColors.TexteSurAlerte
                            )
                        ) {
                            Text("Supprimer définitivement")
                        }
                    }
                }
            }
        }
    }
}
