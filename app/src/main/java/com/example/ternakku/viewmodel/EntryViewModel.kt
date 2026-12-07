package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.toHewan
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.toPesan
import com.example.ternakku.repositori.RepositoryTernak

class EntryViewModel(
    private val repositoryTernak: RepositoryTernak
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var pesanError by mutableStateOf<Pesan?>(null)
        private set

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = detailHewan.isValid()
        )
    }

    // Return true jika berhasil disimpan
    suspend fun addHewan(): Boolean {
        val detail = uiStateHewan.detailHewan
        if (!detail.isValid()) return false

        return repositoryTernak.postHewan(detail.toHewan()).fold(
            onSuccess = { pesanError = null; true },
            onFailure = { pesanError = it.toPesan(); false }
        )
    }
}