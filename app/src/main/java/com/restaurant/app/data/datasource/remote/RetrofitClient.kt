package com.restaurant.app.data.datasource.remote

import com.restaurant.app.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/*
 * CLIENTE RETROFIT (Capa data/datasource/remote).
 *
 * Configura OkHttpClient con timeouts de 15 segundos e interceptor de logs de red (HttpLoggingInterceptor).
 * Construye la instancia Singleton de Retrofit apuntando a la URL base de Mapbox.
 */
object RetrofitClient {

    private const val BASE_URL = "https://api.mapbox.com/"

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: GeocodingApiService by lazy {
        retrofit.create(GeocodingApiService::class.java)
    }
}
