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
    fun guardaElPerfilYCompruebaLasCredenciales() = runTest {
        val contexto = RuntimeEnvironment.getApplication()
        val almacen = UsuarioDataStore(contexto)

        assertNull(almacen.perfilFlow.first())
        assertFalse(almacen.tieneCuentaRegistrada())

        assertFalse(
            almacen.verificarCredenciales(
                "demo@martinichef.cl",
                "Martini123"
            )
        )

        // Un perfil sin contraseña no constituye una cuenta completa.
        almacen.guardarPerfil(
            nombre = "Matías",
            email = "demo@martinichef.cl",
            direccion = "Dirección de prueba"
        )

        assertFalse(almacen.tieneCuentaRegistrada())

        assertFalse(
            almacen.verificarCredenciales(
                "demo@martinichef.cl",
                "Martini123"
            )
        )

        // Registro con contraseña.
        almacen.guardarPerfil(
            nombre = "  Matías Prieto  ",
            email = " demo@martinichef.cl ",
            direccion = " Dirección de prueba ",
            password = "Martini123"
        )

        assertTrue(almacen.tieneCuentaRegistrada())

        assertEquals(
            PerfilGuardado(
                nombre = "Matías Prieto",
                email = "demo@martinichef.cl",
                direccion = "Dirección de prueba"
            ),
            almacen.perfilFlow.first()
        )

        assertTrue(
            almacen.verificarCredenciales(
                " DEMO@MARTINICHEF.CL ",
                "Martini123"
            )
        )

        assertFalse(
            almacen.verificarCredenciales(
                "otro@martinichef.cl",
                "Martini123"
            )
        )

        assertFalse(
            almacen.verificarCredenciales(
                "demo@martinichef.cl",
                "ClaveIncorrecta"
            )
        )

        // Editar el perfil conserva la contraseña anterior.
        almacen.guardarPerfil(
            nombre = "Nombre actualizado",
            email = "nuevo@martinichef.cl",
            direccion = "Nueva dirección"
        )

        val otraInstancia = UsuarioDataStore(contexto)

        assertEquals(
            "Nombre actualizado",
            otraInstancia.perfilFlow.first()?.nombre
        )

        assertTrue(
            otraInstancia.verificarCredenciales(
                "nuevo@martinichef.cl",
                "Martini123"
            )
        )

        assertFalse(
            otraInstancia.verificarCredenciales(
                "demo@martinichef.cl",
                "Martini123"
            )
        )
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