package com.example.martinichef_grupo14.repository

import com.example.martinichef_grupo14.data.model.Post
import com.example.martinichef_grupo14.data.remote.ApiService
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

class PostRepositoryTest : StringSpec({

    "getPosts devuelve las publicaciones recibidas de la API" {
        runTest {
            // Datos de ejemplo para esta prueba.
            val publicacionesEsperadas = listOf(
                Post(
                    userId = 1,
                    id = 1,
                    title = "Consejo de cocina",
                    body = "Prepara los ingredientes antes de cocinar."
                )
            )

            // Creamos una API simulada.
            val apiSimulada = mockk<ApiService>()

            // Indicamos qué debe responder cuando se consulten los posts.
            coEvery {
                apiSimulada.getPosts()
            } returns publicacionesEsperadas

            // El repositorio utilizará nuestra API simulada.
            val repository = PostRepository(apiSimulada)

            // Ejecutamos la función que queremos comprobar.
            val resultado = repository.getPosts()

            // Comprobamos que devuelve los datos esperados.
            resultado shouldBe publicacionesEsperadas

            // Comprobamos que consultó la API exactamente una vez.
            coVerify(exactly = 1) {
                apiSimulada.getPosts()
            }
        }
    }
})