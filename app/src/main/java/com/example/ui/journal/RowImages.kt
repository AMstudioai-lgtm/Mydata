package com.example.ui.journal

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.images.RowImageFileStore
import com.example.domain.model.RowImage
import com.example.ui.theme.AppColors
import com.example.ui.theme.SurfaceCarteThemee
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun RowImagesSection(
    images: List<RowImage>,
    onImagesChanged: (List<RowImage>) -> Unit,
    modifier: Modifier = Modifier
) {
    val contexte = LocalContext.current
    val scopeCoroutine = rememberCoroutineScope()
    var menuSourceOuvert by remember { mutableStateOf(false) }
    var fichierCaptureEnAttente by remember { mutableStateOf<File?>(null) }

    val lanceurGalerie = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { selection ->
        if (selection.isNotEmpty()) {
            scopeCoroutine.launch {
                val importees = selection.mapNotNull { uri -> RowImageFileStore.importImage(contexte, uri) }
                if (importees.isNotEmpty()) onImagesChanged(images + importees.map { RowImage(uri = it) })
            }
        }
    }

    val lanceurCamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { succes ->
        val fichier = fichierCaptureEnAttente
        fichierCaptureEnAttente = null
        if (succes && fichier != null && fichier.exists()) {
            onImagesChanged(images + RowImage(uri = Uri.fromFile(fichier).toString()))
        } else {
            fichier?.delete()
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            ZoneAjoutImage(
                onClick = { menuSourceOuvert = true },
                libelle = if (images.isEmpty()) "Ajouter une image" else "Ajouter une autre image"
            )

            DropdownMenu(
                expanded = menuSourceOuvert,
                onDismissRequest = { menuSourceOuvert = false },
                modifier = Modifier.background(AppColors.SurfaceCarteNoire)
            ) {
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = AppColors.IconeGriseSection,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Depuis l'appareil", color = AppColors.TextePrincipalSurNoir, fontSize = 13.sp)
                        }
                    },
                    onClick = {
                        menuSourceOuvert = false
                        lanceurGalerie.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null,
                                tint = AppColors.IconeGriseSection,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Appareil photo", color = AppColors.TextePrincipalSurNoir, fontSize = 13.sp)
                        }
                    },
                    onClick = {
                        menuSourceOuvert = false
                        val fichier = RowImageFileStore.newCaptureFile(contexte)
                        fichierCaptureEnAttente = fichier
                        lanceurCamera.launch(RowImageFileStore.captureUri(contexte, fichier))
                    }
                )
            }
        }

        images.forEachIndexed { index, image ->
            key(image.uri ?: image.remote ?: index) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        when {
                            image.uri != null -> MiniatureImage(
                                uri = image.uri,
                                modifier = Modifier.fillMaxWidth()
                            )
                            image.remote != null -> EspaceImageCloud(modifier = Modifier.fillMaxWidth())
                            else -> EspaceImageIndisponible(modifier = Modifier.fillMaxWidth())
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(26.dp)
                                .background(AppColors.SurfaceCarteNoire.copy(alpha = 0.85f), CircleShape)
                                .border(1.dp, AppColors.BordureSurNoir, CircleShape)
                                .clickable {
                                    onImagesChanged(images.filterIndexed { i, _ -> i != index })
                                }
                                .testTag("row_image_delete_${index}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Supprimer l'image",
                                tint = AppColors.TextePrincipalSurNoir,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    ChampLegendeImage(
                        legende = image.caption,
                        index = index,
                        onLegendeChangee = { nouvelleLegende ->
                            onImagesChanged(
                                images.mapIndexed { i, item ->
                                    if (i == index) item.copy(caption = nouvelleLegende) else item
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoneAjoutImage(onClick: () -> Unit, libelle: String, modifier: Modifier = Modifier) {
    val sourceInteraction = remember { MutableInteractionSource() }
    val estPresse by sourceInteraction.collectIsPressedAsState()
    val fondZone = if (estPresse) AppColors.SurfaceLigneAlterneeNoire else AppColors.SurfaceCarteNoire

    SurfaceCarteThemee(
        shape = RoundedCornerShape(10.dp),
        couleurBase = fondZone,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(interactionSource = sourceInteraction, indication = null, onClick = onClick)
            .testTag("row_images_add_zone")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.AddPhotoAlternate,
                contentDescription = null,
                tint = AppColors.IconeGriseSection,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = libelle,
                color = AppColors.TextePrincipalSurNoir,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ChampLegendeImage(
    legende: String,
    index: Int,
    onLegendeChangee: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var tamponLegende by remember { mutableStateOf(TextFieldValue(legende, TextRange(legende.length))) }
    var estFocus by remember { mutableStateOf(false) }
    if (!estFocus && tamponLegende.text != legende) {
        tamponLegende = TextFieldValue(legende, TextRange(legende.length))
    }

    SurfaceCarteThemee(
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        BasicTextField(
            value = tamponLegende,
            onValueChange = { nouvelleValeur ->
                tamponLegende = nouvelleValeur
                onLegendeChangee(nouvelleValeur.text)
            },
            textStyle = TextStyle(
                color = AppColors.TextePrincipalSurNoir,
                fontSize = 13.sp
            ),
            cursorBrush = SolidColor(AppColors.TextePrincipalSurNoir),
            singleLine = false,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .onFocusChanged { estFocus = it.isFocused }
                .testTag("row_image_caption_${index}"),
            decorationBox = { innerTextField ->
                if (tamponLegende.text.isEmpty()) {
                    Text(
                        text = "Légende…",
                        color = AppColors.TexteDiscretSurNoir,
                        fontSize = 13.sp
                    )
                }
                innerTextField()
            }
        )
    }
}

@Composable
private fun MiniatureImage(uri: String, modifier: Modifier = Modifier) {
    val contexte = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, uri) {
        value = RowImageFileStore.loadThumbnail(contexte, uri)
    }

    val imageChargee = bitmap
    if (imageChargee != null) {
        Image(
            bitmap = imageChargee.asImageBitmap(),
            contentDescription = "Image de la ligne",
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
    } else {
        EspaceImageIndisponible(modifier = modifier)
    }
}

@Composable
private fun EspaceImageCloud(modifier: Modifier = Modifier) {
    SurfaceCarteThemee(
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = AppColors.IconeGriseSection,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Image cloud",
                    color = AppColors.TexteSecondaireSurNoir,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun EspaceImageIndisponible(modifier: Modifier = Modifier) {
    SurfaceCarteThemee(
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BrokenImage,
                    contentDescription = null,
                    tint = AppColors.IconeGriseSection,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Image indisponible",
                    color = AppColors.TexteSecondaireSurNoir,
                    fontSize = 11.sp
                )
            }
        }
    }
}
