package com.example.martinichef_grupo14.repository

import com.example.martinichef_grupo14.data.model.*
import com.example.martinichef_grupo14.data.remote.*
import retrofit2.HttpException

class CuentaRepository(private val api: CuentaApiService = BackendRetrofitInstance.cuentasApi) {
    suspend fun registrar(datos: RegistroCuenta) = api.registrar(datos)

    suspend fun ingresar(datos: LoginCuenta) = api.ingresar(datos)

    suspend fun recuperar(datos: RecuperarCuenta) = api.recuperar(datos)

    suspend fun perfil() = api.perfil()

    suspend fun actualizar(datos: PerfilCuenta) = api.actualizar(datos)

    suspend fun usuarios() = api.usuarios()

    suspend fun cambiarRol(id: Long, rol: Rol, activo: Boolean) =
        api.cambiarRol(id, CambiarRolCuenta(rol, activo))

    suspend fun salir() {
        val respuesta = api.salir()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}
