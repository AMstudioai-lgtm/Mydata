package com.example.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.entity.JournalEntity
import com.example.ui.theme.AppColors
import com.example.ui.theme.SurfaceCarteThemee

@Composable
fun ShellDrawerContent(
    journals: List<JournalEntity>,
    selectedJournal: JournalEntity?,
    currentPageIndex: Int,
    onSelectJournal: (String) -> Unit,
    onCreateJournal: () -> Unit,
    onRequestDeleteJournal: (JournalEntity) -> Unit,
    onNavigateToPage: (Int) -> Unit
) {
    var sectionJournauxOuverte by remember { mutableStateOf(true) }

    ModalDrawerSheet(
        drawerContainerColor = Color.Transparent,
        drawerTonalElevation = 0.dp,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier
            .width(308.dp)
            .fillMaxHeight()
            .testTag("navigation_drawer")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Vertical + WindowInsetsSides.Start
                    )
                )
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp)
        ) {
            SurfaceCarteThemee(
                shape = RoundedCornerShape(24.dp),
                couleurBase = AppColors.FondTiroir,
                epaisseurBordure = if (AppColors.EstModeVerrePoli) 1.dp else 0.dp,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp)
                ) {
                    // En-tête du tiroir avec logo monochrome blanc sur noir
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_mydata_logo),
                            contentDescription = "Logo Mydata",
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, AppColors.BordureSurNoir, RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Mydata",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextePrincipalSurNoir
                            )
                            Text(
                                text = "Bases de données & Tableaux offline",
                                fontSize = 11.sp,
                                color = AppColors.TexteSecondaireSurNoir
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // En-tête de section Databases (icônes uniformisées en gris, aucune ligne séparatrice)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { sectionJournauxOuverte = !sectionJournauxOuverte }
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = AppColors.IconeGriseSection,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Databases",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.TextePrincipalSurNoir
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (sectionJournauxOuverte) {
                                    Icons.Default.ExpandLess
                                } else {
                                    Icons.Default.ExpandMore
                                },
                                contentDescription = null,
                                tint = AppColors.IconeGriseSection,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = onCreateJournal,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("drawer_create_journal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Créer une database",
                                tint = AppColors.IconeGriseSection,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = sectionJournauxOuverte) {
                        if (journals.isEmpty()) {
                            Text(
                                text = "Aucune database existante",
                                fontSize = 12.sp,
                                color = AppColors.TexteSecondaireSurNoir,
                                modifier = Modifier.padding(start = 36.dp, top = 4.dp, bottom = 8.dp)
                            )
                        } else {
                            // Décalage vers la droite conservé + une ligne verticale unique continue à gauche
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .padding(start = 26.dp, end = 12.dp, top = 2.dp, bottom = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(1.5.dp)
                                        .fillMaxHeight()
                                        .padding(vertical = 4.dp)
                                        .background(AppColors.LigneListeJournaux)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    journals.forEach { journal ->
                                        val estSelectionne =
                                            selectedJournal?.id == journal.id && currentPageIndex == 0
                                        ElementJournalTiroir(
                                            journal = journal,
                                            estSelectionne = estSelectionne,
                                            onSelect = { onSelectJournal(journal.id) },
                                            onDelete = { onRequestDeleteJournal(journal) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Pas de ligne séparatrice entre Databases, Corbeille et Paramètres
                    ElementNavigationTiroir(
                        libelle = "Corbeille",
                        icone = Icons.Default.Delete,
                        estSelectionne = currentPageIndex == 1,
                        tagTest = "drawer_trash_button",
                        onClick = { onNavigateToPage(1) }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    ElementNavigationTiroir(
                        libelle = "Paramètres",
                        icone = Icons.Default.Settings,
                        estSelectionne = currentPageIndex == 2,
                        tagTest = "drawer_settings_button",
                        onClick = { onNavigateToPage(2) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ElementJournalTiroir(
    journal: JournalEntity,
    estSelectionne: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onSelect)
            .testTag("journal_item_${journal.id}"),
        shape = RoundedCornerShape(12.dp),
        color = if (estSelectionne) AppColors.SelecteurTiroir else Color.Transparent,
        border = null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = AppColors.IconeGriseSection,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = journal.name,
                    fontSize = 13.sp,
                    fontWeight = if (estSelectionne) FontWeight.SemiBold else FontWeight.Normal,
                    color = AppColors.TextePrincipalSurNoir,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(26.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Supprimer",
                    tint = AppColors.IconeGriseSection,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun ElementNavigationTiroir(
    libelle: String,
    icone: ImageVector,
    estSelectionne: Boolean,
    tagTest: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tagTest),
        shape = RoundedCornerShape(12.dp),
        color = if (estSelectionne) AppColors.SelecteurTiroir else Color.Transparent,
        border = null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icone,
                contentDescription = null,
                tint = AppColors.IconeGriseSection,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = libelle,
                fontSize = 14.sp,
                fontWeight = if (estSelectionne) FontWeight.SemiBold else FontWeight.Medium,
                color = AppColors.TextePrincipalSurNoir
            )
        }
    }
}
