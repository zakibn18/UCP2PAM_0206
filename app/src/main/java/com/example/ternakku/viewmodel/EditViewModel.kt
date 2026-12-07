package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.toHewan
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.toPesan
import com.example.ternakku.modeldata.toUiStateHewan
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTernak: RepositoryTernak
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var pesanError by mutableStateOf<Pesan?>(null)
        private set

    private val idHewan: Int = checkNotNull(
        savedStateHandle.get<Int>(DestinasiEdit.itemIdArg)
            ?: savedStateHandle.get<String>(DestinasiEdit.itemIdArg)?.toIntOrNull()
    )

    init {
        viewModelScope.launch {
            repositoryTernak.getSatuHewan(idHewan).fold(
                onSuccess = { uiStateHewan = it.toUiStateHewan(isEntryValid = true) },
                onFailure = { pesanError = it.toPesan() }
            )
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = detailHewan.isValid()
        )
    }

    // Return true jika berhasil diperbarui
    suspend fun editHewan(): Boolean {
        val detail = uiStateHewan.detailHewan
        if (!detail.isValid()) return false

        return repositoryTernak.editHewan(idHewan, detail.toHewan()).fold(
            onSuccess = { pesanError = null; true },
            onFailure = { pesanError = it.toPesan(); false }
        )
    }
}