package com.example.ternakku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUIDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LifecycleResumeEffect(Unit) {
        viewModel.getSatuHewan()
        onPauseOrDispose { }
    }

    val coroutineScope = rememberCoroutineScope()
    val status = viewModel.statusUIDetail
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }
    var sedangHapus by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        bottomBar = {
            if (status is StatusUIDetail.Success) {
                BilahAksiBawah {
                    OutlinedButton(
                        onClick = { konfirmasiHapus = true },
                        enabled = !sedangHapus,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.spasi_md)),
                        modifier = Modifier
                            .weight(0.42f)
                            .height(dimensionResource(R.dimen.tinggi_tombol))
                    ) {
                        if (sedangHapus) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_progress)),
                                strokeWidth = dimensionResource(R.dimen.ketebalan_progress),
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.ikon_sm))
                            )
                            Spacer(Modifier.width(dimensionResource(R.dimen.spasi_sm)))
                            Text(stringResource(R.string.btn_hapus))
                        }
                    }

                    Button(
                        onClick = { navigateToEditItem(status.hewan.id) },
                        enabled = !sedangHapus,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(0.58f)
                            .height(dimensionResource(R.dimen.tinggi_tombol))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.ikon_sm))
                            )
                            Spacer(Modifier.width(dimensionResource(R.dimen.spasi_sm)))
                            Text(stringResource(R.string.btn_edit))
                        }
                }
            }
        }
    ) { innerPadding ->
        BodyDetailHewan(
            statusUIDetail = status,
            pesanError = viewModel.pesanError,
            retryAction = viewModel::getSatuHewan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.spasi_lg))
        )
    }

    if (konfirmasiHapus) {
        DialogKonfirmasiHapus(
            onKonfirmasi = {
                konfirmasiHapus = false
                if (!sedangHapus) {
                    coroutineScope.launch {
                        sedangHapus = true
                        val berhasil = viewModel.hapusHewan()
                        sedangHapus = false
                        if (berhasil) navigateBack()
                    }
                }
            },
            onBatal = { konfirmasiHapus = false }
        )
    }
}

@Composable
private fun BodyDetailHewan(
    statusUIDetail: StatusUIDetail,
    pesanError: Pesan?,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_lg))
    ) {
        when (statusUIDetail) {
            is StatusUIDetail.Loading -> LoadingScreen(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(R.dimen.spasi_3xl))
            )

            is StatusUIDetail.Error -> ErrorScreen(
                pesan = statusUIDetail.pesan.asString(),
                retryAction = retryAction,
                modifier = Modifier.fillMaxWidth()
            )

            is StatusUIDetail.Success -> {
                DetailDataHewan(hewan = statusUIDetail.hewan, modifier = Modifier.fillMaxWidth())

                KartuBagian {
                    JudulBagian(teks = stringResource(R.string.bagian_informasi))
                    Spacer(Modifier.height(dimensionResource(R.dimen.spasi_sm)))
                    BarisDetailData(
                        label = stringResource(R.string.label_tanggal_lahir),
                        nilai = formatTanggalIndonesia(statusUIDetail.hewan.tanggalLahir)
                            ?: stringResource(R.string.tidak_ada_data)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    BarisDetailData(
                        label = stringResource(R.string.label_id_hewan),
                        nilai = "#${statusUIDetail.hewan.id}"
                    )
                }

                pesanError?.let { PesanKesalahan(teks = it.asString()) }
            }
        }
    }
}

@Composable
fun DetailDataHewan(hewan: Hewan, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.spasi_xl)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_lg))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarInisial(
                    nama = hewan.nama,
                    ukuran = dimensionResource(R.dimen.avatar_lg)
                )
                Spacer(Modifier.width(dimensionResource(R.dimen.spasi_lg)))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_xs))
                ) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = hewan.jenis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_harga),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    )
                    Text(
                        text = formatRupiah(hewan.harga),
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                StatusBadge(status = hewan.status)
            }
        }
    }
}

@Composable
private fun BarisDetailData(label: String, nilai: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.spasi_md)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.spasi_md)))
        Text(
            text = nilai,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun DialogKonfirmasiHapus(
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onBatal,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            KotakIkon(
                ikon = Icons.Default.Warning,
                warnaKontainer = MaterialTheme.colorScheme.errorContainer,
                warnaIsi = MaterialTheme.colorScheme.onErrorContainer,
                ukuran = 48.dp
            )
        },
        title = {
            Text(
                text = stringResource(R.string.dialog_hapus_judul),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = stringResource(R.string.dialog_hapus_pesan),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text(stringResource(R.string.btn_batal))
            }
        },
        confirmButton = {
            TextButton(
                onClick = onKonfirmasi,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(stringResource(R.string.yakin_hapus))
            }
        }
    )
}
