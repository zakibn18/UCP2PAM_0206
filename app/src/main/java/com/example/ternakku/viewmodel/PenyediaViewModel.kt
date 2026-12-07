package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.AplikasiTernak

fun CreationExtras.aplikasiTernak(): AplikasiTernak = (
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak
        )

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(
                aplikasiTernak().container.repositoryTernak,
                aplikasiTernak().container.tokenManager
            )
        }
        initializer {
            HomeViewModel(
                aplikasiTernak().container.repositoryTernak,
                aplikasiTernak().container.tokenManager
            )
        }
        initializer {
            EntryViewModel(aplikasiTernak().container.repositoryTernak)
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiTernak().container.repositoryTernak
            )
        }
        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                aplikasiTernak().container.repositoryTernak
            )
        }
    }
}