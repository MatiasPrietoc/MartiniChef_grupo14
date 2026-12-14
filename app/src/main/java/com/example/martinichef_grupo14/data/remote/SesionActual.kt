package com.example.martinichef_grupo14.data.remote

import com.example.martinichef_grupo14.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// El token vive en memoria: al cerrar la aplicación se vuelve a iniciar sesión.
// El backend comprueba su vigencia y lee el rol desde la base de datos.
object SesionActual {
    @Volatile
    var token: String? = null
        private set

    private val estado = MutableStateFlow<CuentaDto?>(null)
    val usuario = estado.asStateFlow()

    fun iniciar(acceso: AccesoCuenta) {
        token = acceso.token
        estado.value = acceso.usuario
    }

    fun actualizar(cuenta: CuentaDto) {
        estado.value = cuenta
    }

    fun cerrar() {
        token = null
        estado.value = null
    }
}
