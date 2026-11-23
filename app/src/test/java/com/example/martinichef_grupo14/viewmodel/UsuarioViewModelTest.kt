package com.example.martinichef_grupo14.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.martinichef_grupo14.data.UsuarioDataStore
import com.example.martinichef_grupo14.model.PerfilGuardado
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class UsuarioViewModelTest {

    private lateinit var almacen: UsuarioDataStore
    private lateinit var viewModel: UsuarioViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(StandardTestDispatcher())

        almacen = mockk()

        every {
            almacen.perfilFlow
        } returns flowOf(null)

        coEvery {
            almacen.guardarPerfil(any(), any(), any(), any())
        } returns Unit

        crearViewModel()
    }

    private fun crearViewModel() {
        viewModel = UsuarioViewModel(
            RuntimeEnvironment.getApplication(),
            almacen
        )
    }

    @After
    fun limpiar() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    private fun completarFormulario() {
        viewModel.onNombreChanged("Matías Prieto")
        viewModel.onEmailChanged("demo@martinichef.cl")
        viewModel.onPasswordChanged("Martini123")
        viewModel.onDireccionChanged("Dirección de ejemplo")
        viewModel.onTerminosChanged(true)
    }

    @Test
    fun terminaLaCargaInicialSinPerfilGuardado() = runTest {
        viewModel.viewModelScope.cancel()
        crearViewModel()

        assertTrue(viewModel.uiState.value.cargandoPerfil)

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.cargandoPerfil)
        assertEquals("", viewModel.uiState.value.nombre)
        assertNull(viewModel.uiState.value.errorGuardado)
    }

    @Test
    fun recuperaLosDatosDelPerfilGuardado() = runTest {
        viewModel.viewModelScope.cancel()

        every {
            almacen.perfilFlow
        } returns flowOf(
            PerfilGuardado(
                nombre = "Matías Prieto",
                email = "demo@martinichef.cl",
                direccion = "Dirección de ejemplo"
            )
        )

        crearViewModel()
        advanceUntilIdle()

        assertEquals(
            "Matías Prieto",
            viewModel.uiState.value.nombre
        )

        assertEquals(
            "demo@martinichef.cl",
            viewModel.uiState.value.email
        )

        assertEquals(
            "Dirección de ejemplo",
            viewModel.uiState.value.direccion
        )

        assertFalse(viewModel.uiState.value.cargandoPerfil)
    }

    @Test
    fun rechazaUnFormularioVacio() = runTest {
        advanceUntilIdle()

        assertFalse(viewModel.validarFormulario())

        val estado = viewModel.uiState.value

        assertNotNull(estado.nombreError)
        assertNotNull(estado.emailError)
        assertNotNull(estado.passwordError)
        assertNotNull(estado.direccionError)
        assertNotNull(estado.terminosError)
        assertFalse(estado.esValido)
    }

    @Test
    fun rechazaUnCorreoInvalido() = runTest {
        advanceUntilIdle()
        completarFormulario()

        viewModel.onEmailChanged("correo-invalido")

        assertFalse(viewModel.validarFormulario())
        assertEquals(
            "Correo inválido",
            viewModel.uiState.value.emailError
        )
    }

    @Test
    fun rechazaUnaPasswordDemasiadoCorta() = runTest {
        advanceUntilIdle()
        completarFormulario()

        viewModel.onPasswordChanged("123")

        assertFalse(viewModel.validarFormulario())
        assertEquals(
            "Mínimo 6 caracteres",
            viewModel.uiState.value.passwordError
        )
    }

    @Test
    fun exigeAceptarLosTerminos() = runTest {
        advanceUntilIdle()
        completarFormulario()

        viewModel.onTerminosChanged(false)

        assertFalse(viewModel.validarFormulario())
        assertEquals(
            "Debes aceptar los términos",
            viewModel.uiState.value.terminosError
        )
    }

    @Test
    fun aceptaUnFormularioCompleto() = runTest {
        advanceUntilIdle()
        completarFormulario()

        assertTrue(viewModel.validarFormulario())

        val estado = viewModel.uiState.value

        assertTrue(estado.esValido)
        assertNull(estado.nombreError)
        assertNull(estado.emailError)
        assertNull(estado.passwordError)
        assertNull(estado.direccionError)
        assertNull(estado.terminosError)
    }

    @Test
    fun guardaElRegistroYLimpiaLaPasswordDelEstado() = runTest {
        advanceUntilIdle()
        completarFormulario()

        var guardado = false

        viewModel.guardarRegistro {
            guardado = true
        }

        assertTrue(viewModel.uiState.value.guardando)

        advanceUntilIdle()

        assertTrue(guardado)
        assertFalse(viewModel.uiState.value.guardando)
        assertTrue(viewModel.uiState.value.esValido)
        assertEquals("", viewModel.uiState.value.password)

        coVerify(exactly = 1) {
            almacen.guardarPerfil(
                nombre = "Matías Prieto",
                email = "demo@martinichef.cl",
                direccion = "Dirección de ejemplo",
                password = "Martini123"
            )
        }
    }

    @Test
    fun informaUnErrorSiNoPuedeGuardar() = runTest {
        advanceUntilIdle()
        completarFormulario()

        coEvery {
            almacen.guardarPerfil(any(), any(), any(), any())
        } throws IOException("Fallo simulado")

        var guardado = false

        viewModel.guardarRegistro {
            guardado = true
        }

        advanceUntilIdle()

        assertFalse(guardado)
        assertFalse(viewModel.uiState.value.guardando)
        assertFalse(viewModel.uiState.value.esValido)

        assertEquals(
            "No se pudo guardar la cuenta. Intenta nuevamente.",
            viewModel.uiState.value.errorGuardado
        )
    }

    @Test
    fun informaUnErrorSiNoPuedeRecuperarElPerfil() = runTest {
        viewModel.viewModelScope.cancel()

        every {
            almacen.perfilFlow
        } returns flow {
            throw IOException("Fallo simulado")
        }

        crearViewModel()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.cargandoPerfil)

        assertEquals(
            "No se pudo recuperar el perfil.",
            viewModel.uiState.value.errorGuardado
        )
    }
}