package com.example.martinichef_grupo14.viewmodel

import com.example.martinichef_grupo14.data.model.Post
import com.example.martinichef_grupo14.data.remote.ApiService
import com.example.martinichef_grupo14.repository.PostRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest : StringSpec({

    "comienza cargando y luego muestra las publicaciones" {
        runTest {
            // Sustituimos el hilo principal de Android para esta prueba.
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))

            try {
                val publicaciones = listOf(
                    Post(
                        userId = 1,
                        id = 1,
                        title = "Organiza tu cocina",
                        body = "Prepara tus ingredientes antes de comenzar."
                    )
                )

                val apiSimulada = mockk<ApiService>()

                coEvery {
                    apiSimulada.getPosts()
                } returns publicaciones

                val repository = PostRepository(apiSimulada)
                val viewModel = PostViewModel(repository)

                // Antes de completar la consulta, debe estar cargando.
                viewModel.uiState.value shouldBe PostUiState.Cargando

                // Ejecutamos las corrutinas pendientes de la prueba.
                advanceUntilIdle()

                // Después debe mostrar los datos recibidos.
                viewModel.uiState.value shouldBe
                        PostUiState.Exito(publicaciones)
            } finally {
                // Restauramos la configuración al terminar.
                Dispatchers.resetMain()
            }
        }
    }

    "muestra un error cuando falla la conexion" {
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))

            try {
                val apiSimulada = mockk<ApiService>()

                // Simulamos un problema de conexión.
                coEvery {
                    apiSimulada.getPosts()
                } throws IOException("Sin conexión")

                val repository = PostRepository(apiSimulada)
                val viewModel = PostViewModel(repository)

                advanceUntilIdle()

                // Verificamos el mensaje que recibirá la pantalla.
                viewModel.uiState.value shouldBe PostUiState.Error(
                    "No se pudo conectar. Revisa tu conexión e inténtalo otra vez."
                )
            } finally {
                Dispatchers.resetMain()
            }
        }
    }
})