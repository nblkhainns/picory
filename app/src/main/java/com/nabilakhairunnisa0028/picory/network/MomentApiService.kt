package com.nabilakhairunnisa0028.picory.network

import com.nabilakhairunnisa0028.picory.model.Moment
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private const val BASE_URL = "https://momentory.infinityfreeapp.com/"

private  val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()
private val retrofit = Retrofit.Builder()
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .baseUrl(BASE_URL)
    .build()

interface MomentApiService {
    @GET("get_moments.php")
    suspend fun getMoments(
        @Query("user_email") userEmail: String
    ): List<Moment>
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
