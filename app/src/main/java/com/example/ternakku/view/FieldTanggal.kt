package com.example.ternakku.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.ternakku.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

// DatePicker bekerja dengan milidetik UTC, jadi konversinya juga memakai UTC
@RequiresApi(Build.VERSION_CODES.O)
private fun Long.toTanggalString(): String =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate().toString() // YYYY-MM-DD

@RequiresApi(Build.VERSION_CODES.O)
private fun String.toMillisOrNull(): Long? = try {
    LocalDate.parse(this).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
} catch (e: Exception) {
    null
}

// Tanggal lahir tidak boleh di masa depan
@OptIn(ExperimentalMaterial3Api::class)
private val tanggalLahirBoleh = object : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        utcTimeMillis <= System.currentTimeMillis() + 86_400_000L
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldTanggal(
    tanggal: String,
    onTanggalChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var tampilDialog by rememberSaveable { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    // Kolom read-only menelan klik, jadi kita dengarkan lewat interactionSource
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaksi ->
            if (interaksi is PressInteraction.Release) tampilDialog = true
        }
    }

    OutlinedTextField(
        value = formatTanggalIndonesia(tanggal) ?: "",
        onValueChange = {},
        readOnly = true,
        enabled = enabled,
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        label = { Text(stringResource(R.string.label_tanggal_lahir)) },
        supportingText = { Text(stringResource(R.string.petunjuk_tanggal)) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = stringResource(R.string.pilih_tanggal)
            )
        },
        interactionSource = interactionSource,
        modifier = modifier
    )

    if (tampilDialog) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = tanggal.toMillisOrNull(),
            selectableDates = tanggalLahirBoleh
        )
        DatePickerDialog(
            onDismissRequest = { tampilDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { onTanggalChange(it.toTanggalString()) }
                    tampilDialog = false
                }) {
                    Text(stringResource(R.string.btn_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialog = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}