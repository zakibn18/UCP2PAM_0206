package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.toPesan
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.repositori.TokenManager
import kotlinx.coroutines.launch

sealed interface StatusUiHewan {
    data class Success(val hewan: List<Hewan> = listOf()) : StatusUiHewan
    data class Error(val pesan: Pesan) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryTernak: RepositoryTernak,
    private val tokenManager: TokenManager
) : ViewModel() {

    var listHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var kataKunci by mutableStateOf("")
        private set

    // Nama pengguna yang tersimpan saat login, dipakai untuk sapaan di beranda
    val username: String? = tokenManager.getUsername()

    fun loadHewan() {
        viewModelScope.launch {
            // Loading hanya ditampilkan saat belum ada data, supaya refresh tidak berkedip
            if (listHewan !is StatusUiHewan.Success) listHewan = StatusUiHewan.Loading
            listHewan = repositoryTernak.getHewan().fold(
                onSuccess = { StatusUiHewan.Success(it) },
                onFailure = { StatusUiHewan.Error(it.toPesan()) }
            )
        }
    }

    fun updateKataKunci(kata: String) {
        kataKunci = kata
    }

    // Search: cocokkan dengan nama atau jenis (tidak peka huruf besar/kecil)
    fun filterHewan(daftar: List<Hewan>): List<Hewan> {
        val k = kataKunci.trim()
        if (k.isEmpty()) return daftar
        return daftar.filter {
            it.nama.contains(k, ignoreCase = true) || it.jenis.contains(k, ignoreCase = true)
        }
    }

    fun logout() {
        tokenManager.clear()
    }
}