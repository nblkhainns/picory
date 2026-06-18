package com.nabilakhairunnisa0028.picory.network

import com.nabilakhairunnisa0028.picory.model.Moment
import com.nabilakhairunnisa0028.picory.model.MomentRequest
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

private const val SUPABASE_URL = "https://oqxmdrklfbfrwkyzffkt.supabase.co/"
private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im9xeG1kcmtsZmJmcndreXpmZmt0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODE3OTQzMzIsImV4cCI6MjA5NzM3MDMzMn0.teI48W_ODETx4uEbwTsOSdGY-QEyKldzcCnD-QvALZQ"
private const val BUCKET_NAME = "moment-images"

private val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

private val client = OkHttpClient.Builder()
    .addInterceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("apikey", SUPABASE_KEY)
            .addHeader("Authorization", "Bearer $SUPABASE_KEY")
            .build()

        chain.proceed(request)
    }
    .build()
private val retrofit = Retrofit.Builder()
    .client(client)
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .baseUrl(SUPABASE_URL)
    .build()

interface MomentApiService {

    @GET("rest/v1/moments")
    suspend fun getMoments(
        @Query("select") select: String = "*",
        @Query("user_email") userEmail: String,
        @Query("order") order: String = "created_at.desc"
    ): List<Moment>

    @POST("rest/v1/moments")
    suspend fun addMoment(
        @Header("Prefer") prefer: String = "return=representation",
        @Body moment: MomentRequest
    ): List<Moment>

    @PATCH("rest/v1/moments")
    suspend fun updateMoment(
        @Query("id") id: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body moment: MomentRequest
    ): List<Moment>

    @DELETE("rest/v1/moments")
    suspend fun deleteMoment(
        @Query("id") id: String
    ): Response<Unit>

    @PUT
    suspend fun uploadImage(
        @Url url: String,
        @Header("Content-Type") contentType: String = "image/jpeg",
        @Header("x-upsert") upsert: String = "true",
        @Body image: RequestBody
    ): Response<Unit>
}

object MomentApi {
    val service: MomentApiService by lazy {
        retrofit.create(MomentApiService::class.java)
    }

    fun getUploadUrl(fileName: String): String {
        return "${SUPABASE_URL}storage/v1/object/$BUCKET_NAME/$fileName"
    }

    fun getImageUrl(fileName: String): String {
        return "${SUPABASE_URL}storage/v1/object/public/$BUCKET_NAME/$fileName"
    }
}

enum class ApiStatus {
    LOADING,
    SUCCESS,
    FAILED
}