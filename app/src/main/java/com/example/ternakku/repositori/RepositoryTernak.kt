package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.Response
import java.io.IOException

// Ambil pesan error dari backend: { message } atau { errors: [{ msg }] }
private fun <T> Response<T>.errorMessage(): String {
    return try {
        val json = Json.parseToJsonElement(errorBody()?.string() ?: "").jsonObject
        json["message"]?.jsonPrimitive?.content
            ?: json["errors"]?.jsonArray?.firstOrNull()?.jsonObject?.get("msg")?.jsonPrimitive?.content
            ?: "Error ${code()}"
    } catch (e: Exception) {
        "Error ${code()}"
    }
}

// Bungkus pemanggilan API menjadi Result agar ViewModel mudah menangani error
private suspend fun <T> safeCall(call: suspend () -> Response<T>): Result<T> {
    return try {
        val res = call()
        val body = res.body()
        if (res.isSuccessful && body != null) Result.success(body)
        else Result.failure(Exception(res.errorMessage()))
    } catch (e: IOException) {
        Result.failure(Exception("Tidak dapat terhubung ke server"))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
    }
}

interface RepositoryTernak {
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun getHewan(): Result<List<Hewan>>
    suspend fun getSatuHewan(id: Int): Result<Hewan>
    suspend fun postHewan(hewan: Hewan): Result<String>
    suspend fun editHewan(id: Int, hewan: Hewan): Result<String>
    suspend fun hapusHewan(id: Int): Result<String>
}

class JaringanRepositoryTernak(
    private val api: ServiceApiTernak
) : RepositoryTernak {
    override suspend fun login(email: String, password: String) =
        safeCall { api.login(LoginRequest(email, password)) }

    override suspend fun getHewan() =
        safeCall { api.getHewan() }.map { it.data ?: emptyList() }

    override suspend fun getSatuHewan(id: Int) =
        safeCall { api.getSatuHewan(id) }.mapCatching { it.data!! }

    override suspend fun postHewan(hewan: Hewan) =
        safeCall { api.postHewan(hewan) }.map { it.message }

    override suspend fun editHewan(id: Int, hewan: Hewan) =
        safeCall { api.editHewan(id, hewan) }.map { it.message }

    override suspend fun hapusHewan(id: Int) =
        safeCall { api.hapusHewan(id) }.map { it.message }
}