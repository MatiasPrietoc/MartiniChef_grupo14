package com.example.martinichef_grupo14.data

import com.example.martinichef_grupo14.model.PerfilGuardado
import com.example.martinichef_grupo14.model.PreferenciasApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class PersistenciaLocalTest {

    @Test
    fun guardaYActualizaLaCacheDelPerfil() = runTest {
        val contexto = RuntimeEnvironment.getApplication()
        val almacen = UsuarioDataStore(contexto)
        assertNull(almacen.perfilFlow.first())
        almacen.guardarPerfil(" Matías "," matias@prueba.cl "," Santiago ")
        assertEquals(PerfilGuardado("Matías","matias@prueba.cl","Santiago"), almacen.perfilFlow.first())
        almacen.guardarPerfil("Otro nombre","nuevo@prueba.cl","Valparaíso")
        assertEquals("nuevo@prueba.cl",UsuarioDataStore(contexto).perfilFlow.first()?.email)
    }

    @Test
    fun cadaCuentaConservaSuPropiaFotografia() = runTest {
        val contexto = RuntimeEnvironment.getApplication()
        val primera = PerfilDataStore(contexto, 101L)
        val segunda = PerfilDataStore(contexto, 202L)
        primera.guardarNombreArchivo("foto_101.jpg")
        assertNull(segunda.archivoFotoFlow.first())
        segunda.guardarNombreArchivo("foto_202.jpg")
        assertEquals("foto_101.jpg", PerfilDataStore(contexto,101L).archivoFotoFlow.first())
        assertEquals("foto_202.jpg", PerfilDataStore(contexto,202L).archivoFotoFlow.first())
    }

    @Test
    fun guardaLosAjustesYLimitaElTamanoDelTexto() = runTest {
        val contexto = RuntimeEnvironment.getApplication()
        val almacen = AjustesDataStore(contexto)

        assertEquals(
            PreferenciasApp(),
            almacen.preferenciasFlow.first()
        )

        almacen.guardarModoOscuro(true)
        assertTrue(almacen.preferenciasFlow.first().modoOscuro)

        almacen.guardarModoOscuro(false)
        assertFalse(almacen.preferenciasFlow.first().modoOscuro)

        almacen.guardarEscalaTexto(1.1f)
        assertEquals(
            1.1f,
            almacen.preferenciasFlow.first().escalaTexto,
            0.001f
        )

        almacen.guardarEscalaTexto(0.1f)
        assertEquals(
            0.9f,
            almacen.preferenciasFlow.first().escalaTexto,
            0.001f
        )

        almacen.guardarEscalaTexto(9f)
        assertEquals(
            1.2f,
            AjustesDataStore(contexto)
                .preferenciasFlow.first().escalaTexto,
            0.001f
        )
    }

    @Test
    fun conservaElEstadoDeLosConsejos() = runTest {
        val contexto = RuntimeEnvironment.getApplication()
        val almacen = EstadoDataStore(contexto)

        assertFalse(almacen.estadoFlow.first())

        almacen.guardarEstado(true)
        assertTrue(almacen.estadoFlow.first())

        almacen.guardarEstado(false)
        assertFalse(
            EstadoDataStore(contexto).estadoFlow.first()
        )
    }

    @Test
    fun guardaYActualizaElNombreDeLaFoto() = runTest {
        val contexto = RuntimeEnvironment.getApplication()
        val almacen = PerfilDataStore(contexto)

        assertNull(almacen.archivoFotoFlow.first())

        almacen.guardarNombreArchivo("foto_primera.jpg")
        assertEquals(
            "foto_primera.jpg",
            almacen.archivoFotoFlow.first()
        )

        almacen.guardarNombreArchivo("foto_segunda.jpg")
        assertEquals(
            "foto_segunda.jpg",
            PerfilDataStore(contexto).archivoFotoFlow.first()
        )
    }

    @Test
    fun guardaYReemplazaLosFavoritos() = runTest {
        val contexto = RuntimeEnvironment.getApplication()
        val almacen = FavoritosDataStore(contexto)

        assertEquals(
            emptySet<Int>(),
            almacen.favoritosFlow.first()
        )

        almacen.guardarFavoritos(setOf(1, 3))

        assertEquals(
            setOf(1, 3),
            almacen.favoritosFlow.first()
        )

        almacen.guardarFavoritos(setOf(2))

        assertEquals(
            setOf(2),
            FavoritosDataStore(contexto).favoritosFlow.first()
        )

        almacen.guardarFavoritos(emptySet())

        assertEquals(
            emptySet<Int>(),
            almacen.favoritosFlow.first()
        )
    }
}