package com.example.ui.journal

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.logic.TableQueryCalculator
import com.example.domain.logic.parseNumberInput
import com.example.domain.model.FORMAT_DOLLAR
import com.example.domain.model.FORMAT_PERCENT
import com.example.ui.theme.AppColors
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Calendar
import java.util.Locale

@Composable
fun TextCell(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var tamponTexte by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    var estFocus by remember { mutableStateOf(false) }

    if (!estFocus && tamponTexte.text != value) {
        tamponTexte = TextFieldValue(value, TextRange(value.length))
    }

    Box(
        modifier = modifier
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .fillMaxSize(),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = tamponTexte,
            onValueChange = { nouvelleValeur ->
                tamponTexte = nouvelleValeur
            },
            singleLine = true,
            textStyle = TextStyle(
                color = AppColors.TextePrincipalSurNoir,
                fontSize = 13.sp
            ),
            cursorBrush = SolidColor(AppColors.TextePrincipalSurNoir),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    onValueChange(tamponTexte.text)
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { etatFocus ->
                    estFocus = etatFocus.isFocused
                    if (!etatFocus.isFocused && tamponTexte.text != value) {
                        onValueChange(tamponTexte.text)
                    }
                }
                .testTag("text_cell_input"),
            decorationBox = { innerTextField ->
                if (tamponTexte.text.isEmpty()) {
                    Text(
                        text = "—",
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
fun NumberCell(
    value: String,
    onValueChange: (Double?) -> Unit,
    modifier: Modifier = Modifier,
    format: String? = null
) {
    var tamponNombre by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    var estFocus by remember { mutableStateOf(false) }

    if (!estFocus && tamponNombre.text != value) {
        tamponNombre = TextFieldValue(value, TextRange(value.length))
    }

    Box(
        modifier = modifier
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .fillMaxSize(),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (format == FORMAT_DOLLAR) {
                Text(
                    text = "$",
                    color = AppColors.TexteSecondaireSurNoir,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(2.dp))
            }

            BasicTextField(
                value = tamponNombre,
                onValueChange = { nouvelleValeur ->
                    tamponNombre = nouvelleValeur
                },
                singleLine = true,
                textStyle = TextStyle(
                    color = AppColors.TextePrincipalSurNoir,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(AppColors.TextePrincipalSurNoir),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        onValueChange(parseNumberInput(tamponNombre.text))
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onFocusChanged { etatFocus ->
                        estFocus = etatFocus.isFocused
                        if (!etatFocus.isFocused && tamponNombre.text != value) {
                            onValueChange(parseNumberInput(tamponNombre.text))
                        }
                    }
                    .testTag("number_cell_input"),
                decorationBox = { innerTextField ->
                    if (tamponNombre.text.isEmpty()) {
                        Text(
                            text = "0.0",
                            color = AppColors.TexteDiscretSurNoir,
                            fontSize = 13.sp
                        )
                    }
                    innerTextField()
                }
            )

            if (format == FORMAT_PERCENT) {
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "%",
                    color = AppColors.TexteSecondaireSurNoir,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun DateCell(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val contexte = LocalContext.current
    val calendrier = remember { Calendar.getInstance() }

    val afficherSelecteurDate = {
        val morceauxDate = value.split("-")
        var annee = calendrier.get(Calendar.YEAR)
        var mois = calendrier.get(Calendar.MONTH)
        var jour = calendrier.get(Calendar.DAY_OF_MONTH)

        if (morceauxDate.size == 3) {
            morceauxDate[0].toIntOrNull()?.let { annee = it }
            morceauxDate[1].toIntOrNull()?.let { mois = it - 1 }
            morceauxDate[2].toIntOrNull()?.let { jour = it }
        }

        DatePickerDialog(
            contexte,
            { _, anneeChoisie, moisChoisi, jourChoisi ->
                val dateFormatee = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    anneeChoisie,
                    moisChoisi + 1,
                    jourChoisi
                )
                onValueChange(dateFormatee)
            },
            annee,
            mois,
            jour
        ).show()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable { afficherSelecteurDate() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("date_cell_picker"),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = "Choisir date",
                tint = if (value.isNotEmpty()) AppColors.IconeGriseSection else AppColors.TexteDiscretSurNoir,
                modifier = Modifier.height(13.dp)
            )
            Text(
                text = value.ifEmpty { "Choisir" },
                color = if (value.isNotEmpty()) AppColors.TextePrincipalSurNoir else AppColors.TexteDiscretSurNoir,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SelectCell(
    value: String,
    optionsJson: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var menuOuvert by remember { mutableStateOf(false) }

    val listeOptions = remember(optionsJson) {
        TableQueryCalculator.parseSelectOptions(optionsJson)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable { menuOuvert = true }
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("select_cell_dropdown"),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val estPositif = value.equals("Gain", ignoreCase = true) || value.equals("Long", ignoreCase = true)
            val estNegatif = value.equals("Perte", ignoreCase = true) || value.equals("Short", ignoreCase = true)

            val couleurValeur = when {
                estPositif -> AppColors.SuccessGreen
                estNegatif -> AppColors.ErrorRed
                value.isNotEmpty() -> AppColors.TextePrincipalSurNoir
                else -> AppColors.TexteDiscretSurNoir
            }

            Text(
                text = value.ifEmpty { "Choisir…" },
                color = couleurValeur,
                fontSize = 12.sp,
                fontWeight = if (value.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Options",
                tint = AppColors.IconeGriseSection,
                modifier = Modifier.height(14.dp)
            )
        }

        DropdownMenu(
            expanded = menuOuvert,
            onDismissRequest = { menuOuvert = false },
            modifier = Modifier.background(AppColors.SurfaceCarteNoire)
        ) {
            listeOptions.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = AppColors.TextePrincipalSurNoir,
                            fontSize = 13.sp
                        )
                    },
                    onClick = {
                        onValueChange(option)
                        menuOuvert = false
                    }
                )
            }
        }
    }
}
