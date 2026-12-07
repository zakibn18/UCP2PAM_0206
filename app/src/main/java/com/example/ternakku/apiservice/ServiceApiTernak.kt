package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.*
import retrofit2.Response
import retrofit2.http.*

interface ServiceApiTernak {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("hewan")
    suspend fun getHewan(): Response<ApiResponse<List<Hewan>>>

    @GET("hewan/{id}")
    suspend fun getSatuHewan(@Path("id") id: Int): Response<ApiResponse<Hewan>>

    @POST("hewan")
    suspend fun postHewan(@Body hewan: Hewan): Response<ApiResponse<Hewan>>

    @PUT("hewan/{id}")
    suspend fun editHewan(@Path("id") id: Int, @Body hewan: Hewan): Response<ApiResponse<Hewan>>

    @DELETE("hewan/{id}")
    suspend fun hapusHewan(@Path("id") id: Int): Response<ApiResponse<Unit>>
}