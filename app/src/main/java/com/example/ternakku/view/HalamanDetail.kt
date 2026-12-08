package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            if (status is StatusUIDetail.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(status.hewan.id) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.btn_edit)
                    )
                }
            }
        }
    ) { innerPadding ->
        BodyDetailHewan(
            statusUIDetail = status,
            pesanError = viewModel.pesanError,
            onDelete = {
                coroutineScope.launch {
                    if (viewModel.hapusHewan()) navigateBack()
                }
            },
            retryAction = viewModel::getSatuHewan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        )
    }
}

@Composable
private fun BodyDetailHewan(
    statusUIDetail: StatusUIDetail,
    pesanError: Pesan?,
    onDelete: () -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        when (statusUIDetail) {
            is StatusUIDetail.Loading -> LoadingScreen(Modifier.fillMaxWidth())
            is StatusUIDetail.Error -> ErrorScreen(
                pesan = statusUIDetail.pesan.asString(),
                retryAction = retryAction,
                modifier = Modifier.fillMaxWidth()
            )
            is StatusUIDetail.Success -> {
                DetailDataHewan(hewan = statusUIDetail.hewan, modifier = Modifier.fillMaxWidth())

                pesanError?.let {
                    Text(text = it.asString(), color = MaterialTheme.colorScheme.error)
                }

                OutlinedButton(
                    onClick = { konfirmasiHapus = true },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_hapus))
                }

                if (konfirmasiHapus) {
                    DialogKonfirmasiHapus(
                        onKonfirmasi = {
                            konfirmasiHapus = false
                            onDelete()
                        },
                        onBatal = { konfirmasiHapus = false }
                    )
                }
            }
        }
    }
}

@Composable
fun DetailDataHewan(hewan: Hewan, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            BarisDetailData(stringResource(R.string.label_nama), hewan.nama)
            BarisDetailData(stringResource(R.string.label_jenis), hewan.jenis)
            BarisDetailData(
                stringResource(R.string.label_tanggal_lahir),
                hewan.tanggalLahir ?: stringResource(R.string.tidak_ada_data)
            )
            BarisDetailData(stringResource(R.string.label_harga), formatRupiah(hewan.harga))
            BarisDetailData(stringResource(R.string.label_status), statusLabel(hewan.status))
        }
    }
}

@Composable
private fun BarisDetailData(label: String, nilai: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(text = label)
        Spacer(modifier = Modifier.weight(1f))
        Text(text = nilai, fontWeight = FontWeight.Bold)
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
        title = { Text(stringResource(R.string.dialog_hapus_judul)) },
        text = { Text(stringResource(R.string.dialog_hapus_pesan)) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onBatal) { Text(stringResource(R.string.tidak)) }
        },
        confirmButton = {
            TextButton(onClick = onKonfirmasi) { Text(stringResource(R.string.ya)) }
        }
    )
}