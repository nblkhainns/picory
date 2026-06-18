package com.nabilakhairunnisa0028.picory.network

import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private const val BASE_URL = "https://momentory.infinityfreeapp.com/"


private val retrofit = Retrofit.Builder()
    .addConverterFactory(ScalarsConverterFactory.create())
    .baseUrl(BASE_URL)
    .build()

interface PictureApiService {
    @GET("get_moments.php")
    suspend fun getMoments(
        @Query("user_email") userEmail: String
    ): String
}

object PictureApi {
    val service: PictureApiService by lazy {
        retrofit.create(PictureApiService::class.java)
    }
}