package com.example.proyecto_final.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor // <-- Importación necesaria

// URL Base de tu API ORIGINAL (MockAPI)
private const val BASE_URL_ORIGINAL = "https://690f856745e65ab24ac417f1.mockapi.io/" // VERIFICAR
// URL Base de la API de Postres (TheMealDB)
private const val BASE_URL_MEALDB = "https://www.themealdb.com/api/json/v1/1/"

// Objeto Cliente HTTP para habilitar el logging
private val loggingClient: OkHttpClient = run {
    val interceptor = HttpLoggingInterceptor()
    interceptor.setLevel(HttpLoggingInterceptor.Level.BODY) // Nivel de logging: muestra cuerpo y cabeceras

    OkHttpClient.Builder()
        .addInterceptor(interceptor)
        .build()
}

object RetrofitClient {

    // Instancia de Retrofit para tu API ORIGINAL
    private val retrofitOriginal: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_ORIGINAL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(loggingClient) // <-- Usamos el cliente con logging
            .build()
    }

    // Instancia de Retrofit para la API de POSTRES
    private val retrofitMealDB: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_MEALDB)
            .addConverterFactory(GsonConverterFactory.create())
            .client(loggingClient) // <-- Usamos el cliente con logging
            .build()
    }

    // ... (originalApiService y mealDbApiService se mantienen iguales) ...

    val originalApiService: ApiService by lazy {
        retrofitOriginal.create(ApiService::class.java)
    }

    val mealDbApiService: ApiService by lazy {
        retrofitMealDB.create(ApiService::class.java)
    }
}