package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.ternakku.R
import java.text.NumberFormat
import java.util.Locale

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.loading),
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
        )
    }
}

@Composable
fun ErrorScreen(
    pesan: String,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = pesan, modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)))
        Button(onClick = retryAction) {
            Text(stringResource(R.string.retry))
        }
    }
}

// Harga: 45000000 -> "Rp 45.000.000"
@Composable
fun formatRupiah(harga: Int): String {
    val angka = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(harga)
    return stringResource(R.string.harga_format, angka)
}

// "tersedia"/"terjual" adalah nilai dari API, bukan teks tampilan
@Composable
fun statusLabel(status: String): String = when (status) {
    "tersedia" -> stringResource(R.string.status_tersedia)
    "terjual" -> stringResource(R.string.status_terjual)
    else -> status
}