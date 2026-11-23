package com.example.martinichef_grupo14.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.martinichef_grupo14.data.AjustesDataStore
import com.example.martinichef_grupo14.data.EstadoDataStore
import com.example.martinichef_grupo14.model.PreferenciasApp
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.*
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
class PreferenciasViewModelsTest {

    private lateinit var ajustesStore: AjustesDataStore
    private lateinit var estadoStore: EstadoDataStore

    private lateinit var preferencias: MutableStateFlow<PreferenciasApp>
    private lateinit var estados: MutableStateFlow<Boolean>

    private val modelos = mutableListOf<ViewModel>()

    @Before
    fun preparar() {
        Dispatchers.setMain(StandardTestDispatcher())

        preferencias = MutableStateFlow(PreferenciasApp())
        estados = MutableStateFlow(false)

        ajustesStore = mockk()
        estadoStore = mockk()

        every {
            ajustesStore.preferenciasFlow
        } returns preferencias

        every {
            estadoStore.estadoFlow
        } returns estados

        coEvery {
            ajustesStore.guardarModoOscuro(any())
        } returns Unit

        coEvery {
            ajustesStore.guardarEscalaTexto(any())
        } returns Unit

        coEvery {
            estadoStore.guardarEstado(any())
        } coAnswers {
            estados.value = firstArg<Boolean>()
        }
    }

    private fun crearAjustes(): AjustesViewModel {
        return AjustesViewModel(
            RuntimeEnvironment.getApplication(),
            ajustesStore
        ).also { modelos.add(it) }
    }

    private fun crearEstado(): EstadoViewModel {
        return EstadoViewModel(
            RuntimeEnvironment.getApplication(),
            estadoStore
        ).also { modelos.add(it) }
    }

    @After
    fun limpiar() {
        modelos.forEach { it.viewModelScope.cancel() }
        modelos.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun recuperaLasPreferenciasGuardadas() = runTest {
        preferencias.value = PreferenciasApp(
            modoOscuro = true,
            escalaTexto = 1.2f
        )

        val vm = crearAjustes()
        advanceUntilIdle()

        assertEquals(preferencias.value, vm.preferencias.value)
        assertNull(vm.error.value)
    }

    @Test
    fun permiteGuardarModoDiaYModoNoche() = runTest {
        val vm = crearAjustes()
        advanceUntilIdle()

        vm.cambiarModoOscuro(true)
        advanceUntilIdle()

        vm.cambiarModoOscuro(false)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            ajustesStore.guardarModoOscuro(true)
        }

        coVerify(exactly = 1) {
            ajustesStore.guardarModoOscuro(false)
        }

        assertNull(vm.error.value)
    }

    @Test
    fun enviaElTamanoDeTextoSeleccionado() = runTest {
        val vm = crearAjustes()
        advanceUntilIdle()

        vm.cambiarEscalaTexto(1.2f)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            ajustesStore.guardarEscalaTexto(1.2f)
        }

        assertNull(vm.error.value)
    }

    @Test
    fun usaPreferenciasPredeterminadasSiFallaLaLectura() = runTest {
        every {
            ajustesStore.preferenciasFlow
        } returns flow {
            throw IOException("Fallo simulado")
        }

        val vm = crearAjustes()
        advanceUntilIdle()

        assertEquals(PreferenciasApp(), vm.preferencias.value)

        assertEquals(
            "No se pudieron recuperar los ajustes.",
            vm.error.value
        )
    }

    @Test
    fun informaSiFallaElGuardadoDelModo() = runTest {
        coEvery {
            ajustesStore.guardarModoOscuro(any())
        } throws IOException("Fallo simulado")

        val vm = crearAjustes()
        advanceUntilIdle()

        vm.cambiarModoOscuro(true)
        advanceUntilIdle()

        assertEquals(
            "No se pudo guardar el modo de apariencia.",
            vm.error.value
        )
    }

    @Test
    fun informaSiFallaElGuardadoDelTexto() = runTest {
        coEvery {
            ajustesStore.guardarEscalaTexto(any())
        } throws IOException("Fallo simulado")

        val vm = crearAjustes()
        advanceUntilIdle()

        vm.cambiarEscalaTexto(1.2f)
        advanceUntilIdle()

        assertEquals(
            "No se pudo guardar el tamaño del texto.",
            vm.error.value
        )
    }

    @Test
    fun recuperaElEstadoDeLosConsejos() = runTest {
        estados.value = true

        val vm = crearEstado()
        advanceUntilIdle()

        assertEquals(true, vm.activo.value)
        assertFalse(vm.guardando.value)
        assertFalse(vm.mostrarMensaje.value)
    }

    @Test
    fun noGuardaAntesDeConocerElEstadoInicial() = runTest {
        val vm = crearEstado()

        vm.alternarEstado()
        advanceUntilIdle()

        coVerify(exactly = 0) {
            estadoStore.guardarEstado(any())
        }
    }

    @Test
    fun alternaElEstadoYMuestraUnMensajeTemporal() = runTest {
        val vm = crearEstado()
        runCurrent()

        vm.alternarEstado()
        runCurrent()

        assertEquals(true, vm.activo.value)
        assertTrue(vm.mostrarMensaje.value)
        assertTrue(vm.guardando.value)

        advanceTimeBy(1500)
        runCurrent()

        assertFalse(vm.mostrarMensaje.value)
        assertFalse(vm.guardando.value)

        coVerify(exactly = 1) {
            estadoStore.guardarEstado(true)
        }
    }

    @Test
    fun evitaDosGuardadosSimultaneosDelEstado() = runTest {
        val espera = CompletableDeferred<Unit>()

        coEvery {
            estadoStore.guardarEstado(any())
        } coAnswers {
            espera.await()
        }

        val vm = crearEstado()
        runCurrent()

        vm.alternarEstado()
        runCurrent()

        vm.alternarEstado()
        runCurrent()

        coVerify(exactly = 1) {
            estadoStore.guardarEstado(true)
        }

        espera.complete(Unit)
        advanceUntilIdle()

        assertFalse(vm.guardando.value)
    }

    @Test
    fun informaSiFallaElGuardadoDelEstado() = runTest {
        coEvery {
            estadoStore.guardarEstado(any())
        } throws IOException("Fallo simulado")

        val vm = crearEstado()
        runCurrent()

        vm.alternarEstado()
        advanceUntilIdle()

        assertEquals(
            "No se pudo guardar el estado",
            vm.error.value
        )

        assertFalse(vm.guardando.value)
        assertFalse(vm.mostrarMensaje.value)
        assertEquals(false, vm.activo.value)
    }
}