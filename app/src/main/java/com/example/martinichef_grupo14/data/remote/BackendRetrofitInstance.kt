package com.example.martinichef_grupo14.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object BackendRetrofitInstance {
    private const val BASE_URL = "http://127.0.0.1:8080/"
    private val cliente =
        OkHttpClient.Builder()
            .addInterceptor { cadena ->
                val peticion = cadena.request().newBuilder()
                SesionActual.token?.let { peticion.header("Authorization", "Bearer $it") }
                cadena.proceed(peticion.build())
            }
            .build()
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val recetasApi: RecetasApiService by lazy { retrofit.create(RecetasApiService::class.java) }
    val cuentasApi: CuentaApiService by lazy { retrofit.create(CuentaApiService::class.java) }
}
