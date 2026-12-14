package com.example.martinichef_grupo14.repository
import com.example.martinichef_grupo14.data.model.*
import com.example.martinichef_grupo14.data.remote.CuentaApiService
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.assertions.throwables.shouldThrow
import io.mockk.*
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import retrofit2.HttpException

class CuentaRepositoryTest : StringSpec({
    val cuenta=CuentaDto(1,"Matías","m@prueba.cl","",Rol.LECTOR)
    "login transmite credenciales a la API y devuelve el acceso" {
        runTest { val api=mockk<CuentaApiService>();val datos=LoginCuenta("m@prueba.cl","clave123")
            val acceso=AccesoCuenta("t",cuenta);coEvery{api.ingresar(datos)} returns acceso
            CuentaRepository(api).ingresar(datos) shouldBe acceso;coVerify(exactly=1){api.ingresar(datos)} }
    }
    "registro devuelve código privado" {
        runTest { val api=mockk<CuentaApiService>();val datos=RegistroCuenta("M","m@p.cl","clave123","")
            val respuesta=RegistroRespuesta(cuenta,"codigo");coEvery{api.registrar(datos)} returns respuesta
            CuentaRepository(api).registrar(datos) shouldBe respuesta }
    }
    "recuperación transmite código y nueva contraseña" {
        runTest { val api=mockk<CuentaApiService>();val datos=RecuperarCuenta("m@p.cl","codigo","nueva123")
            val respuesta=RecuperacionRespuesta("Lista","nuevo");coEvery{api.recuperar(datos)} returns respuesta
            CuentaRepository(api).recuperar(datos) shouldBe respuesta }
    }
    "consulta perfil actual" {
        runTest { val api=mockk<CuentaApiService>();coEvery{api.perfil()} returns cuenta
            CuentaRepository(api).perfil() shouldBe cuenta }
    }
    "actualiza perfil sin enviar rol" {
        runTest { val api=mockk<CuentaApiService>();val datos=PerfilCuenta("Nuevo","m@p.cl","")
            coEvery{api.actualizar(datos)} returns cuenta;CuentaRepository(api).actualizar(datos) shouldBe cuenta }
    }
    "lista usuarios" {
        runTest { val api=mockk<CuentaApiService>();coEvery{api.usuarios()} returns listOf(cuenta)
            CuentaRepository(api).usuarios() shouldBe listOf(cuenta) }
    }
    "cambia rol y estado de cuenta" {
        runTest { val api=mockk<CuentaApiService>();val datos=CambiarRolCuenta(Rol.COCINERO,false)
            coEvery{api.cambiarRol(1,datos)} returns cuenta;CuentaRepository(api).cambiarRol(1,Rol.COCINERO,false) shouldBe cuenta }
    }
    "salida acepta respuesta 204" {
        runTest { val api=mockk<CuentaApiService>();coEvery{api.salir()} returns Response.success<Unit>(204,null as Unit?)
            CuentaRepository(api).salir();coVerify(exactly=1){api.salir()} }
    }
    "salida propaga error HTTP" {
        runTest { val api=mockk<CuentaApiService>();coEvery{api.salir()} returns Response.error(401,"error".toResponseBody())
            shouldThrow<HttpException>{CuentaRepository(api).salir()}.code() shouldBe 401 }
    }
})
