package com.example.ternakku.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var sedangSimpan by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        },
        bottomBar = {
            BilahAksiBawah {
                Button(
                    onClick = {
                        if (!sedangSimpan) {
                            coroutineScope.launch {
                                sedangSimpan = true
                                val berhasil = viewModel.editHewan()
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
                        Text(stringResource(R.string.btn_simpan_perubahan))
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
