package com.example.martinichef_grupo14.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object BackendRetrofitInstance {

    private const val BASE_URL = "http://127.0.0.1:8080/"

    val recetasApi: RecetasApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RecetasApiService::class.java)
    }
}