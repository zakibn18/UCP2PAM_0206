package com.example.ternakku.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.StatusHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var sedangSimpan by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        bottomBar = {
            BilahAksiBawah {
                Button(
                    onClick = {
                        if (!sedangSimpan) {
                            coroutineScope.launch {
                                sedangSimpan = true
                                val berhasil = viewModel.addHewan()
                                sedangSimpan = false
                                if (berhasil) navigateBack()
                            }
                        }
                    },
                    enabled = viewModel.uiStateHewan.isEntryValid && !sedangSimpan,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .weight(1f)
                        .height(dimensionResource(R.dimen.tinggi_tombol))
                ) {
                    if (sedangSimpan) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_progress)),
                            strokeWidth = dimensionResource(R.dimen.ketebalan_progress),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(stringResource(R.string.btn_simpan))
                    }
                }
            }
        }
    ) { innerPadding ->
        FormHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            pesanError = viewModel.pesanError,
            onHewanValueChange = viewModel::updateUiState,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.spasi_lg))
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FormHewanBody(
    uiStateHewan: UIStateHewan,
    pesanError: Pesan?,
    onHewanValueChange: (DetailHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    val detailHewan = uiStateHewan.detailHewan

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_lg))
    ) {
        KartuBagian {
            JudulBagian(teks = stringResource(R.string.bagian_data_hewan))
            Spacer(Modifier.height(dimensionResource(R.dimen.spasi_xs)))
            Text(
                text = stringResource(R.string.bagian_data_hewan_sub),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spasi_lg)))
            FormHewan(
                detailHewan = detailHewan,
                onValueChange = onHewanValueChange,
                modifier = Modifier.fillMaxWidth()
            )
        }

        KartuBagian {
            JudulBagian(teks = stringResource(R.string.bagian_status))
            Spacer(Modifier.height(dimensionResource(R.dimen.spasi_sm)))
            PilihanStatus(
                status = detailHewan.status,
                onStatusChange = { onHewanValueChange(detailHewan.copy(status = it)) }
            )
        }

        pesanError?.let {
            PesanKesalahan(teks = it.asString())
        }

        Text(
            text = stringResource(R.string.wajib_diisi),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spasi_xs))
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FormHewan(
    detailHewan: DetailHewan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_md))
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.label_nama)) },
            placeholder = { Text(stringResource(R.string.contoh_nama)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            shape = MaterialTheme.shapes.small
        )
        OutlinedTextField(
            value = detailHewan.jenis,
            onValueChange = { onValueChange(detailHewan.copy(jenis = it)) },
            label = { Text(stringResource(R.string.label_jenis)) },
            placeholder = { Text(stringResource(R.string.contoh_jenis)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            shape = MaterialTheme.shapes.small
        )
        FieldTanggal(
            tanggal = detailHewan.tanggalLahir,
            onTanggalChange = { onValueChange(detailHewan.copy(tanggalLahir = it)) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detailHewan.harga,
            // hanya angka yang diterima, maksimal 9 digit agar aman untuk Int
            onValueChange = {
                onValueChange(detailHewan.copy(harga = it.filter(Char::isDigit).take(9)))
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            label = { Text(stringResource(R.string.label_harga)) },
            placeholder = { Text(stringResource(R.string.contoh_harga)) },
            prefix = {
                Text(
                    text = stringResource(R.string.label_rupiah),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            supportingText = {
                val angka = detailHewan.harga.toIntOrNull()
                if (angka != null && angka > 0) {
                    Text(
                        text = formatRupiah(angka),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(stringResource(R.string.harga_bantuan))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            shape = MaterialTheme.shapes.small
        )
    }
}

/** Dua pilihan status dengan area sentuh penuh (>= 48dp) dan indikator centang. */
@Composable
fun PilihanStatus(
    status: String,
    onStatusChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_md))
    ) {
        StatusHewan.semua.forEach { opsi ->
            val dipilih = status == opsi
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .selectable(
                        selected = dipilih,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onStatusChange(opsi) }
                    ),
                shape = MaterialTheme.shapes.small,
                color = if (dipilih) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                contentColor = if (dipilih) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                border = BorderStroke(
                    width = if (dipilih) 1.5.dp else 1.dp,
                    color = if (dipilih) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = dimensionResource(R.dimen.spasi_md)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dipilih) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(dimensionResource(R.dimen.ikon_sm))
                        )
                        Spacer(Modifier.width(dimensionResource(R.dimen.spasi_xs)))
                    }
                    Text(
                        text = statusLabel(opsi),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
