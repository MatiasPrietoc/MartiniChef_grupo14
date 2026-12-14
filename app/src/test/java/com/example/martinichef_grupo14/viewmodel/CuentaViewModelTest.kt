package com.example.martinichef_grupo14.viewmodel
import com.example.martinichef_grupo14.data.model.*
import com.example.martinichef_grupo14.data.remote.SesionActual
import com.example.martinichef_grupo14.repository.CuentaRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CuentaViewModelTest : StringSpec({
    beforeTest { Dispatchers.setMain(StandardTestDispatcher()); SesionActual.cerrar() }
    afterTest { Dispatchers.resetMain(); SesionActual.cerrar() }
    val cuenta=CuentaDto(1,"Matías","matias@prueba.cl","Santiago",Rol.LECTOR)
    fun llenar(vm: CuentaViewModel) {
        vm.cambiar("nombre","Matías"); vm.cambiar("email","matias@prueba.cl")
        vm.cambiar("direccion","Santiago"); vm.cambiar("password","Segura123!")
        vm.cambiar("confirmar","Segura123!"); vm.cambiar("codigo","codigo-privado")
    }
    val invalidos=listOf(
        Triple(ModoCuenta.LOGIN,"email","mal"),Triple(ModoCuenta.LOGIN,"email","a".repeat(255)+"@p.cl"),
        Triple(ModoCuenta.LOGIN,"password",""),Triple(ModoCuenta.LOGIN,"password","a".repeat(73)),
        Triple(ModoCuenta.REGISTRO,"nombre",""),Triple(ModoCuenta.REGISTRO,"nombre","a".repeat(121)),
        Triple(ModoCuenta.REGISTRO,"direccion","a".repeat(501)),Triple(ModoCuenta.REGISTRO,"password","123"),
        Triple(ModoCuenta.REGISTRO,"confirmar","distinta"),Triple(ModoCuenta.RECUPERAR,"codigo",""),
        Triple(ModoCuenta.RECUPERAR,"codigo","a".repeat(101)),Triple(ModoCuenta.RECUPERAR,"confirmar","distinta"),
        Triple(ModoCuenta.PERFIL,"nombre",""),Triple(ModoCuenta.PERFIL,"email","incorrecto")
    )
    invalidos.forEachIndexed { i,(modo,campo,valor) ->
        "validación $i rechaza $campo en $modo sin enviar datos" {
            runTest {
                val repo=mockk<CuentaRepository>();val vm=CuentaViewModel(repo);llenar(vm);vm.cambiar(campo,valor)
                vm.enviar(modo);vm.uiState.value.errores.containsKey(campo) shouldBe true
                coVerify(exactly=0){repo.ingresar(any());repo.registrar(any());repo.recuperar(any());repo.actualizar(any())}
            }
        }
    }
    "inicia sesión y elimina la contraseña del estado" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.ingresar(any())} returns AccesoCuenta("token",cuenta)
            val vm=CuentaViewModel(repo);llenar(vm);vm.enviar(ModoCuenta.LOGIN);advanceUntilIdle()
            SesionActual.token shouldBe "token";SesionActual.usuario.value shouldBe cuenta
            vm.uiState.value.password shouldBe "";vm.uiState.value.ocupado shouldBe false
        }
    }
    "registro conserva código privado y no inicia sesión automáticamente" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.registrar(any())} returns RegistroRespuesta(cuenta,"codigo-nuevo")
            val vm=CuentaViewModel(repo);llenar(vm);vm.enviar(ModoCuenta.REGISTRO);advanceUntilIdle()
            vm.uiState.value.codigoNuevo shouldBe "codigo-nuevo";SesionActual.token shouldBe null
            coVerify{repo.registrar(RegistroCuenta("Matías","matias@prueba.cl","Segura123!","Santiago"))}
        }
    }
    "recupera contraseña reemplaza código y limpia credenciales" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.recuperar(any())} returns RecuperacionRespuesta("Actualizada","nuevo")
            val vm=CuentaViewModel(repo);llenar(vm);vm.enviar(ModoCuenta.RECUPERAR);advanceUntilIdle()
            vm.uiState.value.codigoNuevo shouldBe "nuevo";vm.uiState.value.codigo shouldBe "";vm.uiState.value.password shouldBe ""
        }
    }
    "edita perfil remoto y actualiza la sesión" {
        runTest {
            val repo=mockk<CuentaRepository>();val editada=cuenta.copy(nombre="Nuevo")
            coEvery{repo.actualizar(any())} returns editada
            SesionActual.iniciar(AccesoCuenta("token",cuenta));val vm=CuentaViewModel(repo);vm.preparar(ModoCuenta.PERFIL)
            vm.uiState.value.email shouldBe cuenta.email;vm.cambiar("nombre","Nuevo");vm.enviar(ModoCuenta.PERFIL);advanceUntilIdle()
            SesionActual.usuario.value shouldBe editada
        }
    }
    "preparar login limpia el formulario y el código anterior" {
        val vm=CuentaViewModel(mockk());llenar(vm);vm.preparar(ModoCuenta.LOGIN);vm.uiState.value shouldBe CuentaState()
    }
    "un campo desconocido no modifica el formulario" {
        val vm=CuentaViewModel(mockk());vm.cambiar("desconocido","algo");vm.uiState.value shouldBe CuentaState()
    }
    "muestra error de red y permite reintentar" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.ingresar(any())} throws IOException()
            val vm=CuentaViewModel(repo);llenar(vm);vm.enviar(ModoCuenta.LOGIN);advanceUntilIdle()
            vm.uiState.value.error!!.contains("conectar") shouldBe true;vm.uiState.value.ocupado shouldBe false
            coEvery{repo.ingresar(any())} returns AccesoCuenta("token",cuenta)
            vm.enviar(ModoCuenta.LOGIN);advanceUntilIdle();SesionActual.usuario.value shouldBe cuenta
        }
    }
    "muestra mensaje HTTP del backend y revoca sesión ante 401" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.actualizar(any())} throws HttpException(Response.error<CuentaDto>(401,"""{"mensaje":"Sesión vencida"}""".toResponseBody()))
            SesionActual.iniciar(AccesoCuenta("token",cuenta));val vm=CuentaViewModel(repo);llenar(vm);vm.enviar(ModoCuenta.PERFIL);advanceUntilIdle()
            SesionActual.token shouldBe null;vm.uiState.value.error shouldBe "Sesión vencida"
        }
    }
    "HTTP sin mensaje produce error comprensible" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.usuarios()} throws HttpException(Response.error<List<CuentaDto>>(403,"no json".toResponseBody()))
            val vm=CuentaViewModel(repo);vm.cargarUsuarios();advanceUntilIdle();vm.uiState.value.error shouldBe "El servidor respondió con error 403."
        }
    }
    "excepción inesperada muestra error sin cerrar la aplicación" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.usuarios()} throws IllegalStateException()
            val vm=CuentaViewModel(repo);vm.cargarUsuarios();advanceUntilIdle();vm.uiState.value.error!!.contains("completar") shouldBe true
        }
    }
    "carga usuarios para administración" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.usuarios()} returns listOf(cuenta)
            val vm=CuentaViewModel(repo);vm.cargarUsuarios();advanceUntilIdle();vm.uiState.value.usuarios shouldBe listOf(cuenta)
        }
    }
    "administrador cambia rol de otro usuario y recarga listado" {
        runTest {
            val repo=mockk<CuentaRepository>();val nueva=cuenta.copy(rol=Rol.COCINERO)
            coEvery{repo.cambiarRol(1,Rol.COCINERO,true)} returns nueva;coEvery{repo.usuarios()} returns listOf(nueva)
            SesionActual.iniciar(AccesoCuenta("token",cuenta.copy(id=2,rol=Rol.ADMINISTRADOR)))
            val vm=CuentaViewModel(repo);vm.cambiarRol(cuenta,Rol.COCINERO,true);advanceUntilIdle()
            vm.uiState.value.usuarios shouldBe listOf(nueva);SesionActual.token shouldBe "token"
        }
    }
    "cambiar permisos propios cierra sesión" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.cambiarRol(any(),any(),any())} returns cuenta
            SesionActual.iniciar(AccesoCuenta("token",cuenta));val vm=CuentaViewModel(repo)
            vm.cambiarRol(cuenta,Rol.MODERADOR,true);advanceUntilIdle();SesionActual.token shouldBe null
        }
    }
    "salir elimina sesión incluso sin red" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.salir()} throws IOException()
            SesionActual.iniciar(AccesoCuenta("token",cuenta));val vm=CuentaViewModel(repo);vm.salir();advanceUntilIdle()
            SesionActual.token shouldBe null;vm.uiState.value.ocupado shouldBe false
        }
    }
    "salir normalmente limpia el formulario" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.salir()} just Runs
            val vm=CuentaViewModel(repo);llenar(vm);vm.salir();advanceUntilIdle();vm.uiState.value shouldBe CuentaState()
        }
    }
    "una operación activa bloquea cambios y envíos duplicados" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.ingresar(any())} coAnswers { delay(1000);AccesoCuenta("t",cuenta) }
            val vm=CuentaViewModel(repo);llenar(vm);vm.enviar(ModoCuenta.LOGIN);vm.enviar(ModoCuenta.LOGIN)
            vm.cambiar("email","otro@p.cl");vm.uiState.value.email shouldBe cuenta.email
            advanceUntilIdle();coVerify(exactly=1){repo.ingresar(any())}
        }
    }
    "cancelación no se presenta como error de conexión" {
        runTest {
            val repo=mockk<CuentaRepository>();coEvery{repo.usuarios()} throws CancellationException()
            val vm=CuentaViewModel(repo);vm.cargarUsuarios();advanceUntilIdle()
            vm.uiState.value.error shouldBe null;vm.uiState.value.ocupado shouldBe false
        }
    }
})
