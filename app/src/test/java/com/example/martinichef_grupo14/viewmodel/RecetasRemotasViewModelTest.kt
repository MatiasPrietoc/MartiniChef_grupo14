package com.example.martinichef_grupo14.viewmodel

import com.example.martinichef_grupo14.data.model.RecetaDto
import com.example.martinichef_grupo14.data.model.RecetaRequestDto
import com.example.martinichef_grupo14.repository.RecetasRemotasRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.coVerify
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
class RecetasRemotasViewModelTest : StringSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    val datos = RecetaRequestDto(
        titulo = "Tostadas con palta",
        descripcion = "Una preparación rápida.",
        tiempoMinutos = 5,
        ingredientes = listOf("Pan", "Palta"),
        pasos = listOf("Tostar.", "Agregar palta.")
    )

    val receta = RecetaDto(
        id = 1L,
        titulo = datos.titulo,
        descripcion = datos.descripcion,
        tiempoMinutos = datos.tiempoMinutos,
        ingredientes = datos.ingredientes,
        pasos = datos.pasos
    )

    val formularioValido = FormularioReceta(
        titulo = datos.titulo,
        descripcion = datos.descripcion,
        tiempo = "5",
        ingredientes = "Pan\nPalta",
        pasos = "Tostar.\nAgregar palta."
    )

    "carga las recetas y cambia de Cargando a Exito" {
        runTest {
            val repository = mockk<RecetasRemotasRepository>()

            coEvery {
                repository.listar()
            } returns listOf(receta)

            val viewModel = RecetasRemotasViewModel(repository)

            viewModel.uiState.value shouldBe
                    RecetasRemotasUiState.Cargando

            advanceUntilIdle()

            viewModel.uiState.value shouldBe
                    RecetasRemotasUiState.Exito(listOf(receta))
        }
    }

    "muestra un error cuando no puede conectar" {
        runTest {
            val repository = mockk<RecetasRemotasRepository>()

            coEvery {
                repository.listar()
            } throws IOException("Sin conexión")

            val viewModel = RecetasRemotasViewModel(repository)

            advanceUntilIdle()

            viewModel.uiState.value
                .shouldBeInstanceOf<RecetasRemotasUiState.Error>()
        }
    }

    "rechaza un titulo vacio sin enviar la receta al servidor" {
        runTest {
            val repository = mockk<RecetasRemotasRepository>()

            coEvery {
                repository.listar()
            } returns emptyList()

            val viewModel = RecetasRemotasViewModel(repository)
            advanceUntilIdle()

            viewModel.nuevaReceta()
            viewModel.cambiarFormulario(
                formularioValido.copy(titulo = "   ")
            )

            viewModel.guardarReceta()
            advanceUntilIdle()

            viewModel.gestion.value.error shouldBe "Escribe el título."

            coVerify(exactly = 0) {
                repository.crear(any())
            }
        }
    }

    "crea una receta y actualiza la lista" {
        runTest {
            val repository = mockk<RecetasRemotasRepository>()

            coEvery {
                repository.listar()
            } returnsMany listOf(
                emptyList<RecetaDto>(),
                listOf(receta)
            )

            coEvery {
                repository.crear(datos)
            } returns receta

            val viewModel = RecetasRemotasViewModel(repository)
            advanceUntilIdle()

            viewModel.nuevaReceta()
            viewModel.cambiarFormulario(formularioValido)
            viewModel.guardarReceta()

            advanceUntilIdle()

            coVerify(exactly = 1) {
                repository.crear(datos)
            }

            viewModel.gestion.value.formulario shouldBe null
            viewModel.gestion.value.ocupado shouldBe false

            viewModel.uiState.value shouldBe
                    RecetasRemotasUiState.Exito(listOf(receta))
        }
    }

    "edita una receta existente y actualiza la lista" {
        runTest {
            val repository = mockk<RecetasRemotasRepository>()
            val cambios = datos.copy(tiempoMinutos = 8)
            val actualizada = receta.copy(tiempoMinutos = 8)

            coEvery {
                repository.listar()
            } returnsMany listOf(
                listOf(receta),
                listOf(actualizada)
            )

            coEvery {
                repository.actualizar(1L, cambios)
            } returns actualizada

            val viewModel = RecetasRemotasViewModel(repository)
            advanceUntilIdle()

            viewModel.editarReceta(receta)

            val formulario = requireNotNull(
                viewModel.gestion.value.formulario
            )

            viewModel.cambiarFormulario(
                formulario.copy(tiempo = "8")
            )

            viewModel.guardarReceta()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                repository.actualizar(1L, cambios)
            }

            viewModel.uiState.value shouldBe
                    RecetasRemotasUiState.Exito(listOf(actualizada))
        }
    }

    "elimina la receta confirmada y actualiza la lista" {
        runTest {
            val repository = mockk<RecetasRemotasRepository>()

            coEvery {
                repository.listar()
            } returnsMany listOf(
                listOf(receta),
                emptyList<RecetaDto>()
            )

            coEvery {
                repository.eliminar(1L)
            } returns Unit

            val viewModel = RecetasRemotasViewModel(repository)
            advanceUntilIdle()

            viewModel.solicitarEliminar(receta)

            viewModel.gestion.value.pendienteEliminar shouldBe receta

            viewModel.confirmarEliminar()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                repository.eliminar(1L)
            }

            viewModel.gestion.value.pendienteEliminar shouldBe null

            viewModel.uiState.value shouldBe
                    RecetasRemotasUiState.Exito(emptyList())
        }
    }
})