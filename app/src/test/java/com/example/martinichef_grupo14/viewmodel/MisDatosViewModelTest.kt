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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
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
class MisDatosViewModelTest {

    private lateinit var almacen: UsuarioDataStore
    private lateinit var viewModel: MisDatosViewModel
    private lateinit var perfiles: MutableStateFlow<PerfilGuardado?>

    private val perfil = PerfilGuardado(
        nombre = "Matías Prieto",
        email = "demo@martinichef.cl",
        direccion = "Dirección de ejemplo"
    )

    @Before
    fun preparar() {
        Dispatchers.setMain(StandardTestDispatcher())

        almacen = mockk()
        perfiles = MutableStateFlow(perfil)

        every { almacen.perfilFlow } returns perfiles

        coEvery {
            almacen.guardarPerfil(any(), any(), any(), any())
        } returns Unit

        crearViewModel()
    }

    private fun crearViewModel() {
        viewModel = MisDatosViewModel(
            RuntimeEnvironment.getApplication(),
            almacen
        )
    }

    @After
    fun limpiar() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun cargaLosDatosGuardados() = runTest {
        advanceUntilIdle()

        val estado = viewModel.uiState.value

        assertEquals(perfil, estado.perfilGuardado)
        assertEquals(perfil.nombre, estado.nombre)
        assertEquals(perfil.email, estado.email)
        assertEquals(perfil.direccion, estado.direccion)
        assertFalse(estado.cargando)
    }

    @Test
    fun impideCambiosFueraDelModoEdicion() = runTest {
        advanceUntilIdle()

        viewModel.onNombreChanged("Otro nombre")
        viewModel.onEmailChanged("otro@ejemplo.cl")
        viewModel.onDireccionChanged("Otra dirección")

        assertEquals(perfil.nombre, viewModel.uiState.value.nombre)
        assertEquals(perfil.email, viewModel.uiState.value.email)
        assertEquals(perfil.direccion, viewModel.uiState.value.direccion)
    }

    @Test
    fun cancelarRestauraLosDatosOriginales() = runTest {
        advanceUntilIdle()

        viewModel.comenzarEdicion()
        assertTrue(viewModel.uiState.value.editando)

        viewModel.onNombreChanged("Otro nombre")
        viewModel.onEmailChanged("otro@ejemplo.cl")
        viewModel.onDireccionChanged("Otra dirección")

        viewModel.cancelarEdicion()

        val estado = viewModel.uiState.value

        assertFalse(estado.editando)
        assertEquals(perfil.nombre, estado.nombre)
        assertEquals(perfil.email, estado.email)
        assertEquals(perfil.direccion, estado.direccion)

        coVerify(exactly = 0) {
            almacen.guardarPerfil(any(), any(), any(), any())
        }
    }

    @Test
    fun rechazaLosCamposInvalidosSinGuardar() = runTest {
        advanceUntilIdle()

        viewModel.comenzarEdicion()
        viewModel.onNombreChanged(" ")
        viewModel.guardarCambios()

        assertEquals(
            "El nombre no puede estar vacío.",
            viewModel.uiState.value.error
        )

        viewModel.onNombreChanged(perfil.nombre)
        viewModel.onEmailChanged("")
        viewModel.guardarCambios()

        assertEquals(
            "El correo es obligatorio.",
            viewModel.uiState.value.error
        )

        viewModel.onEmailChanged("correo-invalido")
        viewModel.guardarCambios()

        assertEquals(
            "Ingresa un correo electrónico válido.",
            viewModel.uiState.value.error
        )

        viewModel.onEmailChanged(perfil.email)
        viewModel.onDireccionChanged(" ")
        viewModel.guardarCambios()

        assertEquals(
            "La dirección no puede estar vacía.",
            viewModel.uiState.value.error
        )

        coVerify(exactly = 0) {
            almacen.guardarPerfil(any(), any(), any(), any())
        }
    }

    @Test
    fun guardaCambiosSinReemplazarLaPassword() = runTest {
        advanceUntilIdle()

        viewModel.comenzarEdicion()
        viewModel.onNombreChanged("  Nuevo nombre  ")
        viewModel.onEmailChanged(" nuevo@ejemplo.cl ")
        viewModel.onDireccionChanged(" Nueva dirección ")

        viewModel.guardarCambios()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            almacen.guardarPerfil(
                nombre = "Nuevo nombre",
                email = "nuevo@ejemplo.cl",
                direccion = "Nueva dirección",
                password = null
            )
        }

        val estado = viewModel.uiState.value

        assertFalse(estado.guardando)
        assertFalse(estado.editando)
        assertEquals("Nuevo nombre", estado.nombre)
        assertNull(estado.error)

        assertEquals(
            "Tus datos se actualizaron correctamente.",
            estado.mensaje
        )
    }

    @Test
    fun conservaElBorradorSiFallaElGuardado() = runTest {
        advanceUntilIdle()

        coEvery {
            almacen.guardarPerfil(any(), any(), any(), any())
        } throws IOException("Fallo simulado")

        viewModel.comenzarEdicion()
        viewModel.onNombreChanged("Nombre del borrador")
        viewModel.guardarCambios()

        advanceUntilIdle()

        val estado = viewModel.uiState.value

        assertFalse(estado.guardando)
        assertTrue(estado.editando)
        assertEquals("Nombre del borrador", estado.nombre)

        assertEquals(
            "No se pudieron guardar los cambios. Intenta nuevamente.",
            estado.error
        )
    }

    @Test
    fun recibirUnPerfilNoSobrescribeLaEdicionEnCurso() = runTest {
        advanceUntilIdle()

        viewModel.comenzarEdicion()
        viewModel.onNombreChanged("Borrador")

        val actualizado = perfil.copy(nombre = "Cambio externo")
        perfiles.value = actualizado

        advanceUntilIdle()

        assertEquals("Borrador", viewModel.uiState.value.nombre)
        assertEquals(
            actualizado,
            viewModel.uiState.value.perfilGuardado
        )

        viewModel.cancelarEdicion()

        assertEquals(
            "Cambio externo",
            viewModel.uiState.value.nombre
        )
    }

    @Test
    fun sinPerfilNoPermiteEditarNiGuardar() = runTest {
        perfiles.value = null
        advanceUntilIdle()

        viewModel.comenzarEdicion()
        viewModel.cancelarEdicion()
        viewModel.guardarCambios()

        assertFalse(viewModel.uiState.value.editando)
        assertEquals("", viewModel.uiState.value.nombre)

        coVerify(exactly = 0) {
            almacen.guardarPerfil(any(), any(), any(), any())
        }
    }

    @Test
    fun informaUnFalloAlCargarLosDatos() = runTest {
        viewModel.viewModelScope.cancel()

        every {
            almacen.perfilFlow
        } returns flow {
            throw IOException("Fallo simulado")
        }

        crearViewModel()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.cargando)

        assertEquals(
            "No se pudieron cargar tus datos.",
            viewModel.uiState.value.error
        )
    }
}
