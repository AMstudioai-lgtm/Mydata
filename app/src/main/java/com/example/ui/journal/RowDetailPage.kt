package com.example.ui.journal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.entity.EntryRowEntity
import com.example.data.db.entity.PropertyEntity
import com.example.data.images.rowImagesFromJson
import com.example.data.images.rowImagesToJson
import com.example.domain.logic.TableQueryCalculator
import com.example.domain.model.IMAGES_KEY
import com.example.domain.model.LEGACY_NOTES_KEY
import com.example.domain.model.NOTES_KEY
import com.example.ui.theme.AppColors
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SurfaceCarteThemee
import com.example.ui.theme.fondApplication
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RowDetailPage(
    row: EntryRowEntity,
    properties: List<PropertyEntity>,
    onUpdateCell: (rowId: String, propId: String, value: Any?) -> Unit,
    onDeleteRow: (rowId: String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val etatDefilement = rememberScrollState()

    val valeursLigne = remember(row.valuesJson) {
        TableQueryCalculator.parseCellMap(row.valuesJson)
    }

    val proprietePrincipale = properties.firstOrNull()
    val valeurPrincipale = if (proprietePrincipale != null) {
        valeursLigne[proprietePrincipale.id].orEmpty()
    } else ""

    val imagesLigne = remember(row.valuesJson) { rowImagesFromJson(row.valuesJson) }
    val valeurNotes = remember(row.valuesJson) { TableQueryCalculator.readNotes(row.valuesJson) }

    var tamponTitre by remember {
        mutableStateOf(TextFieldValue(valeurPrincipale, TextRange(valeurPrincipale.length)))
    }
    var titreEnFocus by remember { mutableStateOf(false) }
    if (!titreEnFocus && tamponTitre.text != valeurPrincipale) {
        tamponTitre = TextFieldValue(valeurPrincipale, TextRange(valeurPrincipale.length))
    }

    var anciennesNotesEffacees by remember(row.valuesJson) {
        mutableStateOf(!valeursLigne.containsKey(LEGACY_NOTES_KEY))
    }

    var tamponNotes by remember {
        mutableStateOf(TextFieldValue(valeurNotes, TextRange(valeurNotes.length)))
    }
    var notesEnFocus by remember { mutableStateOf(false) }
    if (!notesEnFocus && tamponNotes.text != valeurNotes) {
        tamponNotes = TextFieldValue(valeurNotes, TextRange(valeurNotes.length))
    }

    val dateCreationFormatee = remember(row.createdAt) {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(row.createdAt))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .fondApplication()
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = if (AppColors.EstThemeSombre) {
                                AppColors.SurfaceCarteNoire
                            } else {
                                AppColors.FondPageHalo
                            },
                            titleContentColor = AppColors.TextePrincipalSurClair,
                            navigationIconContentColor = AppColors.IconeGriseSurClair
                        ),
                        navigationIcon = {
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.testTag("row_detail_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Retour au tableau",
                                    tint = AppColors.IconeGriseSurClair
                                )
                            }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = AppColors.IconeGriseSurClair,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (valeurPrincipale.isNotBlank()) valeurPrincipale else "Élément sans titre",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AppColors.TextePrincipalSurClair,
                                    maxLines = 1
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    onDeleteRow(row.id)
                                    onClose()
                                },
                                modifier = Modifier.testTag("row_detail_delete_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Supprimer la ligne",
                                    tint = AppColors.ErrorRedSurClair
                                )
                            }
                        }
                    )
                    if (AppColors.EstThemeSombre) {
                        HorizontalDivider(thickness = 1.dp, color = AppColors.BordureVerreBas)
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(etatDefilement)
                    .padding(20.dp)
            ) {
            if (proprietePrincipale != null) {
                Text(
                    text = "${proprietePrincipale.name} (Colonne principale)",
                    fontSize = 11.sp,
                    color = AppColors.TexteSecondaireSurClair,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                BasicTextField(
                    value = tamponTitre,
                    onValueChange = { nouvelleValeur ->
                        tamponTitre = nouvelleValeur
                        onUpdateCell(row.id, proprietePrincipale.id, nouvelleValeur.text)
                    },
                    textStyle = TextStyle(
                        color = AppColors.TextePrincipalSurClair,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(AppColors.TextePrincipalSurClair),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { titreEnFocus = it.isFocused }
                        .testTag("row_detail_title_input"),
                    decorationBox = { innerTextField ->
                        if (tamponTitre.text.isEmpty()) {
                            Text(
                                text = "Titre de l'élément…",
                                color = AppColors.TexteDiscretSurClair,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        innerTextField()
                    }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Créé le $dateCreationFormatee",
                fontSize = 11.sp,
                fontFamily = JetBrainsMonoFamily,
                color = AppColors.TexteDiscretSurClair
            )

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = AppColors.BordureSubtileSurClair)
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "PROPRIÉTÉS DE L'ÉLÉMENT",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TexteSecondaireSurClair,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Carte contenant les propriétés éditables
            SurfaceCarteThemee(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    properties.forEachIndexed { index, prop ->
                        val valeurActuelle = valeursLigne[prop.id].orEmpty()

                        val icone = when (prop.kind) {
                            "text" -> Icons.Default.TextFields
                            "number" -> Icons.Default.Numbers
                            "date" -> Icons.Default.CalendarToday
                            "select" -> Icons.AutoMirrored.Filled.FormatListBulleted
                            else -> Icons.Default.Description
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.width(130.dp)
                            ) {
                                Icon(
                                    imageVector = icone,
                                    contentDescription = null,
                                    tint = AppColors.IconeGriseSection,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = prop.name,
                                    fontSize = 13.sp,
                                    color = AppColors.TexteSecondaireSurNoir,
                                    maxLines = 1
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(AppColors.SurfaceLigneAlterneeNoire, RoundedCornerShape(6.dp))
                                    .border(1.dp, AppColors.BordureSurNoir, RoundedCornerShape(6.dp))
                                    .height(38.dp)
                            ) {
                                when (prop.kind) {
                                    "text" -> {
                                        TextCell(
                                            value = valeurActuelle,
                                            onValueChange = { onUpdateCell(row.id, prop.id, it) }
                                        )
                                    }
                                    "number" -> {
                                        NumberCell(
                                            value = valeurActuelle,
                                            onValueChange = { onUpdateCell(row.id, prop.id, it) },
                                            format = prop.format
                                        )
                                    }
                                    "date" -> {
                                        DateCell(
                                            value = valeurActuelle,
                                            onValueChange = { onUpdateCell(row.id, prop.id, it) }
                                        )
                                    }
                                    "select" -> {
                                        SelectCell(
                                            value = valeurActuelle,
                                            optionsJson = prop.optionsJson,
                                            onValueChange = { onUpdateCell(row.id, prop.id, it) }
                                        )
                                    }
                                }
                            }
                        }

                        if (index < properties.lastIndex) {
                            HorizontalDivider(
                                color = AppColors.BordureSurNoir,
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = AppColors.BordureSubtileSurClair)
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AddPhotoAlternate,
                    contentDescription = null,
                    tint = AppColors.IconeGriseSurClair,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Images",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextePrincipalSurClair
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (imagesLigne.isEmpty()) {
                        "aucune image"
                    } else {
                        "${imagesLigne.size}" + (if (imagesLigne.size > 1) " images" else " image")
                    },
                    fontSize = 11.sp,
                    fontFamily = JetBrainsMonoFamily,
                    color = AppColors.TexteDiscretSurClair
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            RowImagesSection(
                images = imagesLigne,
                onImagesChanged = { majImages ->
                    onUpdateCell(row.id, IMAGES_KEY, rowImagesToJson(majImages))
                },
                modifier = Modifier.testTag("row_detail_images_section")
            )

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = AppColors.BordureSubtileSurClair)
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Notes,
                    contentDescription = null,
                    tint = AppColors.IconeGriseSurClair,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Espace libre",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.TexteSecondaireSurClair
                )
            }
            Spacer(modifier = Modifier.height(4.dp))

            BasicTextField(
                value = tamponNotes,
                onValueChange = { nouvelleValeur ->
                    tamponNotes = nouvelleValeur
                    if (!anciennesNotesEffacees) {
                        anciennesNotesEffacees = true
                        onUpdateCell(row.id, LEGACY_NOTES_KEY, null)
                    }
                    onUpdateCell(row.id, NOTES_KEY, nouvelleValeur.text)
                },
                textStyle = TextStyle(
                    color = AppColors.TextePrincipalSurClair,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                ),
                cursorBrush = SolidColor(AppColors.TextePrincipalSurClair),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 88.dp)
                    .onFocusChanged { notesEnFocus = it.isFocused }
                    .testTag("row_notes_input"),
                decorationBox = { innerTextField ->
                    if (tamponNotes.text.isEmpty()) {
                        Text(
                            text = "Clique ici pour écrire librement : contexte, objectifs, " +
                                "détails, remarques…",
                            color = AppColors.TexteDiscretSurClair,
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )
                    }
                    innerTextField()
                }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        }
    }
}
