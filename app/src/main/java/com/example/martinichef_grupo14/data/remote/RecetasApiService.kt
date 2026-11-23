package com.example.martinichef_grupo14.data.remote

import com.example.martinichef_grupo14.data.model.RecetaDto
import com.example.martinichef_grupo14.data.model.RecetaRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RecetasApiService {

    @GET("api/recetas")
    suspend fun listar(): List<RecetaDto>

    @GET("api/recetas/{id}")
    suspend fun obtener(
        @Path("id") id: Long
    ): RecetaDto

    @POST("api/recetas")
    suspend fun crear(
        @Body receta: RecetaRequestDto
    ): RecetaDto

    @PUT("api/recetas/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body receta: RecetaRequestDto
    ): RecetaDto

    @DELETE("api/recetas/{id}")
    suspend fun eliminar(
        @Path("id") id: Long
    ): Response<Unit>
}