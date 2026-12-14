package com.example.martinichef_grupo14.data.model

enum class Rol {
    LECTOR,
    COCINERO,
    MODERADOR,
    ADMINISTRADOR;

    val puedeCrear
        get() = this != LECTOR

    val puedeEliminar
        get() = this == MODERADOR || this == ADMINISTRADOR

    fun puedeEditar(usuarioId: Long, propietarioId: Long?) =
        puedeEliminar || (this == COCINERO && usuarioId == propietarioId)
}

data class CuentaDto(
    val id: Long,
    val nombre: String,
    val email: String,
    val direccion: String,
    val rol: Rol,
    val activo: Boolean = true,
)

data class RegistroCuenta(
    val nombre: String,
    val email: String,
    val password: String,
    val direccion: String,
)

data class LoginCuenta(val email: String, val password: String)

data class RecuperarCuenta(val email: String, val codigo: String, val password: String)

data class PerfilCuenta(val nombre: String, val email: String, val direccion: String)

data class CambiarRolCuenta(val rol: Rol, val activo: Boolean)

data class RegistroRespuesta(val usuario: CuentaDto, val codigoRecuperacion: String)

data class AccesoCuenta(val token: String, val usuario: CuentaDto)

data class RecuperacionRespuesta(val mensaje: String, val codigoRecuperacion: String)
