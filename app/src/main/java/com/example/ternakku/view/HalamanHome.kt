package com.example.ternakku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.StatusHewan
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
    val deskripsiTambah = stringResource(R.string.entry_hewan)
    val namaPengguna = viewModel.username
        ?.takeIf { it.isNotBlank() }
        ?.replaceFirstChar { it.uppercaseChar() }
        ?: stringResource(R.string.pengguna_default)
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.app_name),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(R.string.logout),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = navigateToItemEntry,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.ikon_sm))
                    )
                },
                text = { Text(stringResource(R.string.tambah_hewan)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp),
                modifier = Modifier.semantics {
                    contentDescription = deskripsiTambah
                }
            )
        }
    ) { innerPadding ->
        HomeBody(
            statusUi = viewModel.listHewan,
            kataKunci = viewModel.kataKunci,
            onKataKunciChange = viewModel::updateKataKunci,
            filterHewan = viewModel::filterHewan,
            onHewanClick = navigateToItemDetail,
            retryAction = viewModel::loadHewan,
            username = namaPengguna,
            onTambah = navigateToItemEntry,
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
    username: String,
    onTambah: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semuaHewan = (statusUi as? StatusUiHewan.Success)?.hewan.orEmpty()
    val hasil = if (statusUi is StatusUiHewan.Success) filterHewan(statusUi.hewan) else emptyList()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = dimensionResource(R.dimen.spasi_lg),
            end = dimensionResource(R.dimen.spasi_lg),
            top = dimensionResource(R.dimen.spasi_sm),
            bottom = dimensionResource(R.dimen.ruang_bawah_fab)
        ),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_md))
    ) {
        item(key = "ringkasan") {
            KartuRingkasan(
                username = username,
                semuaHewan = semuaHewan,
                sedangMemuat = statusUi is StatusUiHewan.Loading
            )
        }

        item(key = "pencarian") {
            BilahPencarian(
                kataKunci = kataKunci,
                onKataKunciChange = onKataKunciChange
            )
        }

        when (statusUi) {
            is StatusUiHewan.Loading -> item(key = "memuat") {
                SkeletonDaftar(modifier = Modifier.fillMaxWidth())
            }

            is StatusUiHewan.Error -> item(key = "galat") {
                ErrorScreen(
                    pesan = statusUi.pesan.asString(),
                    retryAction = retryAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimensionResource(R.dimen.spasi_xl))
                )
            }

            is StatusUiHewan.Success -> {
                item(key = "judul-daftar") {
                    JudulBagian(
                        teks = stringResource(R.string.daftar_hewan),
                        modifier = Modifier.padding(top = dimensionResource(R.dimen.spasi_sm)),
                        trailing = {
                            val jumlah = if (kataKunci.isBlank()) semuaHewan.size else hasil.size
                            Text(
                                text = stringResource(R.string.jumlah_hewan, jumlah),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }

                when {
                    semuaHewan.isEmpty() -> item(key = "kosong") {
                        EmptyState(
                            ikon = Icons.AutoMirrored.Filled.List,
                            judul = stringResource(R.string.data_kosong),
                            deskripsi = stringResource(R.string.data_kosong_sub),
                            aksiLabel = stringResource(R.string.entry_hewan),
                            onAksi = onTambah,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = dimensionResource(R.dimen.spasi_2xl))
                        )
                    }

                    hasil.isEmpty() -> item(key = "tidak-ditemukan") {
                        EmptyState(
                            ikon = Icons.Default.Search,
                            judul = stringResource(R.string.hasil_kosong),
                            deskripsi = stringResource(R.string.hasil_kosong_sub),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = dimensionResource(R.dimen.spasi_2xl))
                        )
                    }

                    else -> items(items = hasil, key = { it.id }) { hewan ->
                        ItemHewan(
                            hewan = hewan,
                            onClick = { onHewanClick(hewan.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuRingkasan(
    username: String,
    semuaHewan: List<Hewan>,
    sedangMemuat: Boolean,
    modifier: Modifier = Modifier
) {
    val jumlahTersedia = semuaHewan.count { it.status == StatusHewan.TERSEDIA }
    val jumlahTerjual = semuaHewan.count { it.status == StatusHewan.TERJUAL }
    val nilaiRekap = { jumlah: Int -> if (sedangMemuat) "—" else jumlah.toString() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Box {
            // Aksen lingkaran dekoratif, tetap tenang agar tidak mengganggu teks.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 48.dp, y = (-56).dp)
                    .size(160.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                        shape = CircleShape
                    )
            )

            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.spasi_xl)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_lg))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_xs))) {
                    Text(
                        text = stringResource(R.string.sapaan_pengguna, username),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    )
                    Text(
                        text = stringResource(R.string.home_judul_kartu),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = stringResource(R.string.home_sub_judul),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spasi_sm))
                ) {
                    StatistikKecil(
                        label = stringResource(R.string.statistik_total),
                        nilai = nilaiRekap(semuaHewan.size)
                    )
                    StatistikKecil(
                        label = stringResource(R.string.statistik_tersedia),
                        nilai = nilaiRekap(jumlahTersedia)
                    )
                    StatistikKecil(
                        label = stringResource(R.string.statistik_terjual),
                        nilai = nilaiRekap(jumlahTerjual)
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.StatistikKecil(label: String, nilai: String) {
    Surface(
        modifier = Modifier.weight(1f),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.spasi_md),
                vertical = dimensionResource(R.dimen.spasi_sm)
            )
        ) {
            Text(text = nilai, style = MaterialTheme.typography.titleLarge)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun BilahPencarian(
    kataKunci: String,
    onKataKunciChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = kataKunci,
        onValueChange = onKataKunciChange,
        placeholder = {
            Text(
                text = stringResource(R.string.cari_hewan),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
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
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            cursorColor = MaterialTheme.colorScheme.primary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun ItemHewan(
    hewan: Hewan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.spasi_lg)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarInisial(nama = hewan.nama)

            Spacer(Modifier.width(dimensionResource(R.dimen.spasi_md)))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = hewan.jenis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.spasi_xs)))
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.width(dimensionResource(R.dimen.spasi_sm)))

            StatusBadge(status = hewan.status)
        }
    }
}
