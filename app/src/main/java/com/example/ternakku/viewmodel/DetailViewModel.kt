package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.toPesan
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val hewan: Hewan) : StatusUIDetail
    data class Error(val pesan: Pesan) : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTernak: RepositoryTernak
) : ViewModel() {

    private val idHewan: Int = checkNotNull(
        savedStateHandle.get<Int>(DestinasiDetail.itemIdArg)
            ?: savedStateHandle.get<String>(DestinasiDetail.itemIdArg)?.toIntOrNull()
    )

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    var pesanError by mutableStateOf<Pesan?>(null)
        private set

    fun getSatuHewan() {
        viewModelScope.launch {
            if (statusUIDetail !is StatusUIDetail.Success) statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = repositoryTernak.getSatuHewan(idHewan).fold(
                onSuccess = { StatusUIDetail.Success(it) },
                onFailure = { StatusUIDetail.Error(it.toPesan()) }
            )
        }
    }

    // Return true jika berhasil dihapus
    suspend fun hapusHewan(): Boolean {
        return repositoryTernak.hapusHewan(idHewan).fold(
            onSuccess = { pesanError = null; true },
            onFailure = { pesanError = it.toPesan(); false }
        )
    }
}