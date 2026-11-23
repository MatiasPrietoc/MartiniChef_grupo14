package com.example.martinichef_grupo14.repository

import com.example.martinichef_grupo14.data.model.RecetaDto
import com.example.martinichef_grupo14.data.model.RecetaRequestDto
import com.example.martinichef_grupo14.data.remote.RecetasApiService
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

class RecetasRemotasRepositoryTest : StringSpec({

    val datos = RecetaRequestDto(
        titulo = "Tostadas con palta",
        descripcion = "Una preparación rápida.",
        tiempoMinutos = 5,
        ingredientes = listOf("Pan", "Palta"),
        pasos = listOf("Tostar el pan.", "Agregar la palta.")
    )

    val receta = RecetaDto(
        id = 1L,
        titulo = datos.titulo,
        descripcion = datos.descripcion,
        tiempoMinutos = datos.tiempoMinutos,
        ingredientes = datos.ingredientes,
        pasos = datos.pasos
    )

    "listar devuelve las recetas recibidas" {
        runTest {
            val api = mockk<RecetasApiService>()
            coEvery { api.listar() } returns listOf(receta)

            val repository = RecetasRemotasRepository(api)

            repository.listar() shouldBe listOf(receta)
        }
    }

    "obtener consulta la receta por su identificador" {
        runTest {
            val api = mockk<RecetasApiService>()
            coEvery { api.obtener(1L) } returns receta

            val repository = RecetasRemotasRepository(api)

            repository.obtener(1L) shouldBe receta
            coVerify(exactly = 1) { api.obtener(1L) }
        }
    }

    "crear envia los datos y devuelve la receta creada" {
        runTest {
            val api = mockk<RecetasApiService>()
            coEvery { api.crear(datos) } returns receta

            val repository = RecetasRemotasRepository(api)

            repository.crear(datos) shouldBe receta
            coVerify(exactly = 1) { api.crear(datos) }
        }
    }

    "actualizar envia el identificador y los cambios" {
        runTest {
            val api = mockk<RecetasApiService>()
            val cambios = datos.copy(tiempoMinutos = 8)
            val actualizada = receta.copy(tiempoMinutos = 8)

            coEvery {
                api.actualizar(1L, cambios)
            } returns actualizada

            val repository = RecetasRemotasRepository(api)

            repository.actualizar(1L, cambios) shouldBe actualizada
            coVerify(exactly = 1) {
                api.actualizar(1L, cambios)
            }
        }
    }

    "eliminar acepta una respuesta exitosa sin contenido" {
        runTest {
            val api = mockk<RecetasApiService>()

            coEvery {
                api.eliminar(1L)
            } returns Response.success<Unit>(204, null)

            val repository = RecetasRemotasRepository(api)

            repository.eliminar(1L)

            coVerify(exactly = 1) { api.eliminar(1L) }
        }
    }

    "eliminar informa el error si el servidor rechaza la operacion" {
        runTest {
            val api = mockk<RecetasApiService>()

            coEvery {
                api.eliminar(99L)
            } returns Response.error<Unit>(
                404,
                "{}".toResponseBody()
            )

            val repository = RecetasRemotasRepository(api)

            val error = shouldThrow<HttpException> {
                repository.eliminar(99L)
            }

            error.code() shouldBe 404
        }
    }
})