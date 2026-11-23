package com.example.martinichef_grupo14.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.example.martinichef_grupo14.data.PerfilDataStore
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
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
import java.io.File
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class PerfilViewModelTest {

    private lateinit var app: Application
    private lateinit var almacen: PerfilDataStore
    private lateinit var nombres: MutableStateFlow<String?>
    private lateinit var dispatcher: TestDispatcher

    private val modelos = mutableListOf<PerfilViewModel>()
    private val archivosCreados = mutableListOf<File>()

    @Before
    fun preparar() {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)

        app = RuntimeEnvironment.getApplication()
        almacen = mockk()
        nombres = MutableStateFlow(null)

        every {
            almacen.archivoFotoFlow
        } returns nombres

        coEvery {
            almacen.guardarNombreArchivo(any())
        } coAnswers {
            nombres.value = firstArg<String>()
        }
    }

    private fun crearViewModel(): PerfilViewModel {
        return PerfilViewModel(
            app,
            almacen,
            dispatcher
        ).also { modelos.add(it) }
    }

    private fun crearArchivo(
        contenido: ByteArray,
        enCarpetaPerfil: Boolean = false
    ): File {
        val carpeta = if (enCarpetaPerfil) {
            File(app.filesDir, "fotos_perfil")
        } else {
            app.cacheDir
        }

        carpeta.mkdirs()

        return File.createTempFile(
            "perfil_test_",
            ".jpg",
            carpeta
        ).also {
            it.writeBytes(contenido)
            archivosCreados.add(it)
        }
    }

    @After
    fun limpiar() {
        modelos.forEach { it.viewModelScope.cancel() }
        archivosCreados.forEach { it.delete() }

        modelos.clear()
        archivosCreados.clear()

        Dispatchers.resetMain()
    }

    @Test
    fun iniciaSinFotoCuandoNoHayArchivoGuardado() = runTest {
        val vm = crearViewModel()

        assertTrue(vm.cargando.value)

        advanceUntilIdle()

        assertFalse(vm.cargando.value)
        assertNull(vm.imagenUri.value)
        assertNull(vm.error.value)
    }

    @Test
    fun recuperaLaFotoGuardadaSiElArchivoExiste() = runTest {
        val archivo = crearArchivo(
            byteArrayOf(1, 2, 3),
            enCarpetaPerfil = true
        )

        nombres.value = archivo.name

        val vm = crearViewModel()
        advanceUntilIdle()

        assertEquals(
            Uri.fromFile(archivo),
            vm.imagenUri.value
        )

        assertFalse(vm.cargando.value)
    }

    @Test
    fun noMuestraUnaFotoSiElArchivoYaNoExiste() = runTest {
        nombres.value = "archivo_inexistente_de_prueba.jpg"

        val vm = crearViewModel()
        advanceUntilIdle()

        assertNull(vm.imagenUri.value)
        assertFalse(vm.cargando.value)
    }

    @Test
    fun cancelarLaSeleccionNoGuardaNada() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()

        vm.setImagenUri(null)
        advanceUntilIdle()

        assertNull(vm.imagenUri.value)

        coVerify(exactly = 0) {
            almacen.guardarNombreArchivo(any())
        }
    }

    @Test
    fun copiaLaImagenYGuardaSuNombre() = runTest {
        val origen = crearArchivo(byteArrayOf(1, 2, 3, 4))

        val vm = crearViewModel()
        advanceUntilIdle()

        vm.setImagenUri(Uri.fromFile(origen))
        advanceUntilIdle()

        assertNull(vm.error.value)
        assertFalse(vm.guardando.value)

        val uri = requireNotNull(vm.imagenUri.value)
        val copia = File(requireNotNull(uri.path))
        archivosCreados.add(copia)

        assertTrue(copia.exists())
        assertArrayEquals(
            origen.readBytes(),
            copia.readBytes()
        )

        assertEquals(copia.name, nombres.value)

        coVerify(exactly = 1) {
            almacen.guardarNombreArchivo(copia.name)
        }
    }

    @Test
    fun rechazaUnaImagenVaciaSinGuardarSuNombre() = runTest {
        val origen = crearArchivo(byteArrayOf())

        val vm = crearViewModel()
        advanceUntilIdle()

        vm.setImagenUri(Uri.fromFile(origen))
        advanceUntilIdle()

        assertFalse(vm.guardando.value)
        assertNull(vm.imagenUri.value)

        assertEquals(
            "No se pudo guardar la foto. Intenta nuevamente.",
            vm.error.value
        )

        coVerify(exactly = 0) {
            almacen.guardarNombreArchivo(any())
        }
    }

    @Test
    fun conservaLaFotoAnteriorSiLaNuevaNoPuedeAbrirse() = runTest {
        val anterior = crearArchivo(
            byteArrayOf(1, 2),
            enCarpetaPerfil = true
        )

        nombres.value = anterior.name

        val vm = crearViewModel()
        advanceUntilIdle()

        val inexistente = File(
            app.cacheDir,
            "foto_inexistente_de_prueba.jpg"
        )

        vm.setImagenUri(Uri.fromFile(inexistente))
        advanceUntilIdle()

        assertEquals(
            Uri.fromFile(anterior),
            vm.imagenUri.value
        )

        assertTrue(anterior.exists())
        assertFalse(vm.guardando.value)
        assertNotNull(vm.error.value)
    }

    @Test
    fun informaUnErrorAlRecuperarLaFoto() = runTest {
        every {
            almacen.archivoFotoFlow
        } returns flow {
            throw IOException("Fallo simulado")
        }

        val vm = crearViewModel()
        advanceUntilIdle()

        assertFalse(vm.cargando.value)

        assertEquals(
            "No se pudo recuperar la foto de perfil.",
            vm.error.value
        )
    }
}