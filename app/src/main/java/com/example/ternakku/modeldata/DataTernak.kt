package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class UserData(val id: String, val username: String)

@Serializable
data class LoginResponse(val message: String, val token: String, val user: UserData)

// Pembungkus respons /hewan: { success, message, data }
@Serializable
data class ApiResponse<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null
)

@Serializable
data class Hewan(
    val id: Int = 0,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String
)

// State form (pola yang sama dengan UIStateSiswa di referensi)
data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false
)

data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",      // String agar mudah diketik di TextField
    val status: String = "tersedia"
)

fun DetailHewan.toHewan(): Hewan = Hewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir.ifBlank { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

fun Hewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)

fun Hewan.toUiStateHewan(isEntryValid: Boolean = false): UIStateHewan =
    UIStateHewan(detailHewan = toDetailHewan(), isEntryValid = isEntryValid)