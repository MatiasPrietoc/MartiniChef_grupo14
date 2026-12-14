package com.example.martinichef_grupo14.data.remote

import com.example.martinichef_grupo14.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface CuentaApiService {
    @POST("api/auth/registro") suspend fun registrar(@Body datos: RegistroCuenta): RegistroRespuesta

    @POST("api/auth/login") suspend fun ingresar(@Body datos: LoginCuenta): AccesoCuenta

    @POST("api/auth/recuperar")
    suspend fun recuperar(@Body datos: RecuperarCuenta): RecuperacionRespuesta

    @POST("api/auth/salir") suspend fun salir(): Response<Unit>

    @GET("api/cuenta") suspend fun perfil(): CuentaDto

    @PUT("api/cuenta") suspend fun actualizar(@Body datos: PerfilCuenta): CuentaDto

    @GET("api/usuarios") suspend fun usuarios(): List<CuentaDto>

    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: Long, @Body datos: CambiarRolCuenta): CuentaDto
}
