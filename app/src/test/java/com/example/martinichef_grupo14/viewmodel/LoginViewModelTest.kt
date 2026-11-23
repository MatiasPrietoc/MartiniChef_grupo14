package com.example.martinichef_grupo14.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.martinichef_grupo14.data.UsuarioDataStore
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
class LoginViewModelTest {

    private lateinit var almacen: UsuarioDataStore
    private lateinit var viewModel: LoginViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(StandardTestDispatcher())

        almacen = mockk()

        coEvery {
            almacen.tieneCuentaRegistrada()
        } returns true

        coEvery {
            almacen.verificarCredenciales(any(), any())
        } returns false

        viewModel = LoginViewModel(
            RuntimeEnvironment.getApplication(),
            almacen
        )
    }

    @After
    fun limpiar() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    private fun completarCampos() {
        viewModel.onEmailChanged("demo@martinichef.cl")
        viewModel.onPasswordChanged("Martini123")
    }

    @Test
    fun rechazaCorreoVacio() {
        viewModel.onEmailChanged("   ")
        viewModel.onPasswordChanged("Martini123")

        assertFalse(viewModel.validarCampos())

        assertEquals(
            "Ingresa tu correo electrónico",
            viewModel.uiState.value.error
        )
    }

    @Test
    fun rechazaCorreoConFormatoIncorrecto() {
        viewModel.onEmailChanged("correo-invalido")
        viewModel.onPasswordChanged("Martini123")

        assertFalse(viewModel.validarCampos())

        assertEquals(
            "Ingresa un correo electrónico válido",
            viewModel.uiState.value.error
        )
    }

    @Test
    fun rechazaPasswordVacia() {
        viewModel.onEmailChanged("demo@martinichef.cl")
        viewModel.onPasswordChanged("")

        assertFalse(viewModel.validarCampos())

        assertEquals(
            "Ingresa tu contraseña",
            viewModel.uiState.value.error
        )
    }

    @Test
    fun permiteIngresoConCredencialesCorrectas() = runTest {
        completarCampos()

        coEvery {
            almacen.verificarCredenciales(
                "demo@martinichef.cl",
                "Martini123"
            )
        } returns true

        var ingresoCorrecto = false

        viewModel.ingresar {
            ingresoCorrecto = true
        }

        assertTrue(viewModel.uiState.value.cargando)

        advanceUntilIdle()

        assertTrue(ingresoCorrecto)
        assertFalse(viewModel.uiState.value.cargando)
        assertEquals("", viewModel.uiState.value.password)
        assertNull(viewModel.uiState.value.error)

        coVerify(exactly = 1) {
            almacen.verificarCredenciales(
                "demo@martinichef.cl",
                "Martini123"
            )
        }
    }

    @Test
    fun rechazaCredencialesIncorrectas() = runTest {
        completarCampos()

        var ingresoCorrecto = false

        viewModel.ingresar {
            ingresoCorrecto = true
        }

        advanceUntilIdle()

        assertFalse(ingresoCorrecto)
        assertFalse(viewModel.uiState.value.cargando)

        assertEquals(
            "El correo o la contraseña son incorrectos.",
            viewModel.uiState.value.error
        )
    }

    @Test
    fun informaCuandoNoExisteCuentaRegistrada() = runTest {
        completarCampos()

        coEvery {
            almacen.tieneCuentaRegistrada()
        } returns false

        var ingresoCorrecto = false

        viewModel.ingresar {
            ingresoCorrecto = true
        }

        advanceUntilIdle()

        assertFalse(ingresoCorrecto)
        assertFalse(viewModel.uiState.value.cargando)

        assertEquals(
            "Primero registra tu cuenta en este dispositivo.",
            viewModel.uiState.value.error
        )

        coVerify(exactly = 0) {
            almacen.verificarCredenciales(any(), any())
        }
    }

    @Test
    fun informaErrorDeLecturaSinPermitirIngreso() = runTest {
        completarCampos()

        coEvery {
            almacen.tieneCuentaRegistrada()
        } throws IOException("Fallo de lectura simulado")

        var ingresoCorrecto = false

        viewModel.ingresar {
            ingresoCorrecto = true
        }

        advanceUntilIdle()

        assertFalse(ingresoCorrecto)
        assertFalse(viewModel.uiState.value.cargando)

        assertEquals(
            "No se pudo comprobar la cuenta guardada. Intenta nuevamente.",
            viewModel.uiState.value.error
        )
    }

    @Test
    fun cambiarCorreoLimpiaElErrorAnterior() {
        viewModel.validarCampos()

        viewModel.onEmailChanged("demo@martinichef.cl")

        assertEquals(
            "demo@martinichef.cl",
            viewModel.uiState.value.email
        )

        assertNull(viewModel.uiState.value.error)
    }
}