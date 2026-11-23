package com.example.martinichef_grupo14.repository

import com.example.martinichef_grupo14.data.model.RecetaDto
import com.example.martinichef_grupo14.data.model.RecetaRequestDto
import com.example.martinichef_grupo14.data.remote.BackendRetrofitInstance
import com.example.martinichef_grupo14.data.remote.RecetasApiService
import retrofit2.HttpException

class RecetasRemotasRepository(
    private val api: RecetasApiService =
        BackendRetrofitInstance.recetasApi
) {

    suspend fun listar(): List<RecetaDto> {
        return api.listar()
    }

    suspend fun obtener(id: Long): RecetaDto {
        return api.obtener(id)
    }

    suspend fun crear(
        receta: RecetaRequestDto
    ): RecetaDto {
        return api.crear(receta)
    }

    suspend fun actualizar(
        id: Long,
        receta: RecetaRequestDto
    ): RecetaDto {
        return api.actualizar(id, receta)
    }

    suspend fun eliminar(id: Long) {
        val respuesta = api.eliminar(id)

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }
    }
}