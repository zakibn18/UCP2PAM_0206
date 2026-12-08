package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUiHewan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LifecycleResumeEffect(Unit) {
        viewModel.loadHewan()
        onPauseOrDispose { }
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior,
                actions = {
                    TextButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Text(stringResource(R.string.logout))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.entry_hewan)
                )
            }
        }
    ) { innerPadding ->
        HomeBody(
            statusUi = viewModel.listHewan,
            kataKunci = viewModel.kataKunci,
            onKataKunciChange = viewModel::updateKataKunci,
            filterHewan = viewModel::filterHewan,
            onHewanClick = navigateToItemDetail,
            retryAction = viewModel::loadHewan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

@Composable
fun HomeBody(
    statusUi: StatusUiHewan,
    kataKunci: String,
    onKataKunciChange: (String) -> Unit,
    filterHewan: (List<Hewan>) -> List<Hewan>,
    onHewanClick: (Int) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = kataKunci,
            onValueChange = onKataKunciChange,
            label = { Text(stringResource(R.string.cari_hewan)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (kataKunci.isNotEmpty()) {
                    IconButton(onClick = { onKataKunciChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = stringResource(R.string.hapus_pencarian)
                        )
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_small))
        )

        when (statusUi) {
            is StatusUiHewan.Loading -> LoadingScreen(Modifier.fillMaxSize())
            is StatusUiHewan.Error -> ErrorScreen(
                pesan = statusUi.pesan.asString(),
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
            is StatusUiHewan.Success -> {
                val hasil = filterHewan(statusUi.hewan)
                when {
                    statusUi.hewan.isEmpty() -> PesanKosong(stringResource(R.string.data_kosong))
                    hasil.isEmpty() -> PesanKosong(stringResource(R.string.hasil_kosong))
                    else -> DaftarHewan(hasil, onHewanClick)
                }
            }
        }
    }
}

@Composable
private fun PesanKosong(teks: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = teks, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun DaftarHewan(
    itemHewan: List<Hewan>,
    onHewanClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(items = itemHewan, key = { it.id }) { hewan ->
            ItemHewan(
                hewan = hewan,
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.padding_small))
                    .clickable { onHewanClick(hewan.id) }
            )
        }
    }
}

@Composable
fun ItemHewan(hewan: Hewan, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.elevasi_kartu)
        )
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = hewan.nama, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.weight(1f))
                Text(
                    text = statusLabel(hewan.status),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Text(text = hewan.jenis, style = MaterialTheme.typography.titleMedium)
            Text(text = formatRupiah(hewan.harga), style = MaterialTheme.typography.titleMedium)
        }
    }
}