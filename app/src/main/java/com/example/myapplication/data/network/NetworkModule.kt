package com.example.myapplication.data.network

import android.content.Context
import com.example.myapplication.data.repository.BaseUrlRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class NetworkModule(private val context: Context, private val baseUrlRepository: BaseUrlRepository) {

    private val moshi = Moshi.Builder()
        .add(ApiResponseAdapterFactory())
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    fun getApiService(baseUrl: String): ApiService {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ApiService::class.java)
    }

    // This is a helper to get the service using the current base URL from repository
    // Note: In a real app, you might want to observe the flow and update the service.
    suspend fun getCurrentApiService(): ApiService {
        val url = baseUrlRepository.baseUrl.first()
        return getApiService(url)
    }
}
