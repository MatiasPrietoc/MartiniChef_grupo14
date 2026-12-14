package com.example.martinichef_grupo14.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.martinichef_grupo14.data.model.*
import com.example.martinichef_grupo14.data.remote.SesionActual
import com.example.martinichef_grupo14.repository.CuentaRepository
import com.google.gson.Gson
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.HttpException

enum class ModoCuenta {
    LOGIN,
    REGISTRO,
    RECUPERAR,
    PERFIL,
}

data class CuentaState(
    val nombre: String = "",
    val email: String = "",
    val direccion: String = "",
    val password: String = "",
    val confirmar: String = "",
    val codigo: String = "",
    val ocupado: Boolean = false,
    val errores: Map<String, String> = emptyMap(),
    val error: String? = null,
    val mensaje: String? = null,
    val codigoNuevo: String? = null,
    val usuarios: List<CuentaDto> = emptyList(),
)

class CuentaViewModel(private val repository: CuentaRepository = CuentaRepository()) : ViewModel() {
    private val estado = MutableStateFlow(CuentaState())
    val uiState = estado.asStateFlow()

    fun preparar(modo: ModoCuenta) {
        val u = SesionActual.usuario.value
        estado.value =
            if (modo == ModoCuenta.PERFIL && u != null)
                CuentaState(nombre = u.nombre, email = u.email, direccion = u.direccion)
            else CuentaState()
    }

    fun cambiar(campo: String, valor: String) {
        if (estado.value.ocupado) return
        estado.update { s ->
            val nuevo =
                when (campo) {
                    "nombre" -> s.copy(nombre = valor)
                    "email" -> s.copy(email = valor)
                    "direccion" -> s.copy(direccion = valor)
                    "password" -> s.copy(password = valor)
                    "confirmar" -> s.copy(confirmar = valor)
                    "codigo" -> s.copy(codigo = valor)
                    else -> s
                }
            nuevo.copy(errores = s.errores - campo, error = null, mensaje = null)
        }
    }

    fun enviar(modo: ModoCuenta) {
        if (estado.value.ocupado) return
        val s = estado.value
        val errores = linkedMapOf<String, String>()
        if (
            !Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""").matches(s.email.trim()) ||
                s.email.trim().length > 254
        )
            errores["email"] = "Ingresa un correo válido."
        if (modo == ModoCuenta.REGISTRO || modo == ModoCuenta.PERFIL) {
            if (s.nombre.isBlank() || s.nombre.trim().length > 120)
                errores["nombre"] = "Escribe un nombre de hasta 120 caracteres."
            if (s.direccion.length > 500)
                errores["direccion"] = "La dirección admite hasta 500 caracteres."
        }
        if (modo != ModoCuenta.PERFIL) {
            if (s.password.isBlank()) errores["password"] = "Escribe la contraseña."
            else if (s.password.toByteArray(Charsets.UTF_8).size > 72)
                errores["password"] = "La contraseña admite hasta 72 bytes."
            else if (modo != ModoCuenta.LOGIN && s.password.length < 8)
                errores["password"] = "Utiliza al menos 8 caracteres."
        }
        if (modo == ModoCuenta.REGISTRO || modo == ModoCuenta.RECUPERAR) {
            if (s.password != s.confirmar) errores["confirmar"] = "Las contraseñas no coinciden."
        }
        if (modo == ModoCuenta.RECUPERAR && (s.codigo.isBlank() || s.codigo.length > 100))
            errores["codigo"] = "Ingresa tu código privado de recuperación."
        if (errores.isNotEmpty()) {
            estado.update { it.copy(errores = errores) }
            return
        }
        ejecutar {
            when (modo) {
                ModoCuenta.LOGIN -> {
                    SesionActual.iniciar(
                        repository.ingresar(LoginCuenta(s.email.trim(), s.password))
                    )
                    estado.update {
                        it.copy(password = "", confirmar = "", mensaje = "Sesión iniciada.")
                    }
                }
                ModoCuenta.REGISTRO -> {
                    val r =
                        repository.registrar(
                            RegistroCuenta(
                                s.nombre.trim(),
                                s.email.trim(),
                                s.password,
                                s.direccion.trim(),
                            )
                        )
                    estado.update {
                        it.copy(
                            password = "",
                            confirmar = "",
                            codigoNuevo = r.codigoRecuperacion,
                            mensaje =
                                "Cuenta creada como lector. Guarda el código en un lugar privado; lo necesitarás si olvidas tu contraseña.",
                        )
                    }
                }
                ModoCuenta.RECUPERAR -> {
                    val r =
                        repository.recuperar(
                            RecuperarCuenta(s.email.trim(), s.codigo.trim(), s.password)
                        )
                    estado.update {
                        it.copy(
                            password = "",
                            confirmar = "",
                            codigo = "",
                            codigoNuevo = r.codigoRecuperacion,
                            mensaje = r.mensaje,
                        )
                    }
                }
                ModoCuenta.PERFIL -> {
                    SesionActual.actualizar(
                        repository.actualizar(
                            PerfilCuenta(s.nombre.trim(), s.email.trim(), s.direccion.trim())
                        )
                    )
                    estado.update { it.copy(mensaje = "Perfil actualizado en el servidor.") }
                }
            }
        }
    }

    fun cargarUsuarios() = ejecutar { estado.update { it.copy(usuarios = repository.usuarios()) } }

    fun cambiarRol(usuario: CuentaDto, rol: Rol, activo: Boolean) = ejecutar {
        repository.cambiarRol(usuario.id, rol, activo)
        if (usuario.id == SesionActual.usuario.value?.id) {
            SesionActual.cerrar()
        } else
            estado.update {
                it.copy(
                    usuarios = repository.usuarios(),
                    mensaje = "Permisos actualizados. El usuario debe volver a iniciar sesión.",
                )
            }
    }

    fun salir() = ejecutar {
        try {
            repository.salir()
        } finally {
            SesionActual.cerrar()
            estado.value = CuentaState()
        }
    }

    private fun ejecutar(accion: suspend () -> Unit) {
        if (estado.value.ocupado) return
        estado.update {
            it.copy(ocupado = true, error = null, mensaje = null, errores = emptyMap())
        }
        viewModelScope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e is HttpException && e.code() == 401) SesionActual.cerrar()
                estado.update { it.copy(error = mensajeError(e)) }
            } finally {
                estado.update { it.copy(ocupado = false) }
            }
        }
    }

    private fun mensajeError(e: Exception): String =
        when (e) {
            is IOException ->
                "No se pudo conectar. Comprueba que el backend y la conexión ADB estén activos."
            is HttpException ->
                runCatching {
                        Gson()
                            .fromJson(
                                e.response()?.errorBody()?.string(),
                                ErrorServidor::class.java,
                            )
                            ?.mensaje
                    }
                    .getOrNull() ?: "El servidor respondió con error ${e.code()}."
            else -> "No se pudo completar la operación. Inténtalo nuevamente."
        }

    private data class ErrorServidor(val mensaje: String?)
}
