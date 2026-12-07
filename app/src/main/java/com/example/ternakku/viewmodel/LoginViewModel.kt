package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.Pesan
import com.example.ternakku.modeldata.toPesan
import com.example.ternakku.repositori.RepositoryTernak
import com.example.ternakku.repositori.TokenManager

data class UIStateLogin(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val pesanError: Pesan? = null
)

class LoginViewModel(
    private val repositoryTernak: RepositoryTernak,
    private val tokenManager: TokenManager
) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    fun updateEmail(email: String) {
        uiStateLogin = uiStateLogin.copy(email = email, pesanError = null)
    }

    fun updatePassword(password: String) {
        uiStateLogin = uiStateLogin.copy(password = password, pesanError = null)
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    // Return true jika login berhasil (token sudah disimpan)
    suspend fun login(): Boolean {
        val state = uiStateLogin
        if (state.email.isBlank() || state.password.isBlank()) {
            uiStateLogin = state.copy(pesanError = Pesan.Res(R.string.error_login_kosong))
            return false
        }
        uiStateLogin = state.copy(isLoading = true, pesanError = null)

        return repositoryTernak.login(state.email.trim(), state.password).fold(
            onSuccess = { res ->
                tokenManager.saveSession(res.token, res.user.username)
                uiStateLogin = uiStateLogin.copy(isLoading = false)
                true
            },
            onFailure = { e ->
                uiStateLogin = uiStateLogin.copy(isLoading = false, pesanError = e.toPesan())
                false
            }
        )
    }
}