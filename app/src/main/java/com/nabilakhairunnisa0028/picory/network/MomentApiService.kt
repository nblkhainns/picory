package com.nabilakhairunnisa0028.picory.network

import com.nabilakhairunnisa0028.picory.model.Moment
import com.nabilakhairunnisa0028.picory.model.MomentResponse
import com.nabilakhairunnisa0028.picory.model.OpStatus
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

private const val BASE_URL = "https://momentory.infinityfreeapp.com/"

private  val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

private val client = OkHttpClient.Builder()
    .addInterceptor { chain ->
        val request = chain.request().newBuilder()
            .header(
                "User-Agent",
                "Mozilla/5.0 (Android) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36"
            )
            .header("Accept", "application/json")
            .build()

        chain.proceed(request)
    }
    .build()

private val retrofit = Retrofit.Builder()
    .client(client)
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .baseUrl(BASE_URL)
    .build()

interface MomentApiService {
    @GET("get_moments.php")
    suspend fun getMoments(
        @Query("user_email") userEmail: String
    ): MomentResponse

    @Multipart
    @POST("add_moment.php")
    suspend fun addMoment(
        @Part("user_email") userEmail: RequestBody,
        @Part("title") title: RequestBody,
        @Part("caption") caption: RequestBody,
        @Part image: MultipartBody.Part
    ): OpStatus
}

object MomentApi {
    val service: MomentApiService by lazy {
        retrofit.create(MomentApiService::class.java)
    }

    fun getMomentUrl(moment: Moment): String {
        return moment.image_url ?: ""
    }
}

enum class ApiStatus { LOADING, SUCCESS, FAILED }
