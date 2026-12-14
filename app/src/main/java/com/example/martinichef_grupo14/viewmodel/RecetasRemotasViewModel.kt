package com.example.martinichef_grupo14.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.martinichef_grupo14.data.model.RecetaDto
import com.example.martinichef_grupo14.data.model.RecetaRequestDto
import com.example.martinichef_grupo14.repository.RecetasRemotasRepository
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface RecetasRemotasUiState {
    object Cargando : RecetasRemotasUiState

    data class Exito(
        val recetas: List<RecetaDto>
    ) : RecetasRemotasUiState

    data class Error(
        val mensaje: String
    ) : RecetasRemotasUiState
}

data class FormularioReceta(
    val id: Long? = null,
    val titulo: String = "",
    val descripcion: String = "",
    val tiempo: String = "",
    val ingredientes: String = "",
    val pasos: String = ""
)

data class GestionRecetasState(
    val formulario: FormularioReceta? = null,
    val pendienteEliminar: RecetaDto? = null,
    val ocupado: Boolean = false,
    val error: String? = null
)

class RecetasRemotasViewModel(
    private val repository: RecetasRemotasRepository =
        RecetasRemotasRepository()
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<RecetasRemotasUiState>(
            RecetasRemotasUiState.Cargando
        )

    val uiState = _uiState.asStateFlow()

    private val _gestion = MutableStateFlow(GestionRecetasState())

    val gestion = _gestion.asStateFlow()

    private var solicitud: Job? = null

    init {
        cargarRecetas()
    }

    fun cargarRecetas() {
        if (solicitud?.isActive == true || _gestion.value.ocupado) return

        solicitud = viewModelScope.launch {
            _uiState.value = RecetasRemotasUiState.Cargando

            try {
                _uiState.value =
                    RecetasRemotasUiState.Exito(repository.listar())
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.value =
                    RecetasRemotasUiState.Error(mensajeError(error))
            }
        }
    }

    fun nuevaReceta() {
        if (_gestion.value.ocupado) return

        _gestion.value = GestionRecetasState(
            formulario = FormularioReceta()
        )
    }

    fun editarReceta(receta: RecetaDto) {
        if (_gestion.value.ocupado) return

        _gestion.value = GestionRecetasState(
            formulario = FormularioReceta(
                id = receta.id,
                titulo = receta.titulo,
                descripcion = receta.descripcion,
                tiempo = receta.tiempoMinutos.toString(),
                ingredientes = receta.ingredientes.joinToString("\n"),
                pasos = receta.pasos.joinToString("\n")
            )
        )
    }

    fun cambiarFormulario(formulario: FormularioReceta) {
        if (_gestion.value.ocupado) return

        _gestion.update {
            it.copy(formulario = formulario, error = null)
        }
    }

    fun cerrarDialogo() {
        if (_gestion.value.ocupado) return

        _gestion.value = GestionRecetasState()
    }

    fun guardarReceta() {
        if (_gestion.value.ocupado) return

        val formulario = _gestion.value.formulario ?: return

        val titulo = formulario.titulo.trim()
        val descripcion = formulario.descripcion.trim()
        val tiempo = formulario.tiempo.trim().toIntOrNull()

        val ingredientes = separarLineas(formulario.ingredientes)
        val pasos = separarLineas(formulario.pasos)

        val errorValidacion = when {
            titulo.isBlank() ->
                "Escribe el título."

            titulo.length > 120 ->
                "El título admite hasta 120 caracteres."

            descripcion.isBlank() ->
                "Escribe la descripción."

            descripcion.length > 2000 ->
                "La descripción admite hasta 2000 caracteres."

            tiempo == null || tiempo !in 1..1440 ->  //*****************************
                "El tiempo debe ser un número entre 1 y 1440 minutos."

            ingredientes.isEmpty() ->
                "Agrega al menos un ingrediente."

            ingredientes.size > 100 ||
                    ingredientes.any { it.length > 500 } ->
                "Se permiten hasta 100 ingredientes de 500 caracteres cada uno."

            pasos.isEmpty() ->
                "Agrega al menos un paso."

            pasos.size > 100 ||
                    pasos.any { it.length > 2000 } ->
                "Se permiten hasta 100 pasos de 2000 caracteres cada uno."

            else -> null
        }

        if (errorValidacion != null) {
            _gestion.update { it.copy(error = errorValidacion) }
            return
        }

        val request = RecetaRequestDto(
            titulo = titulo,
            descripcion = descripcion,
            tiempoMinutos = requireNotNull(tiempo),
            ingredientes = ingredientes,
            pasos = pasos
        )

        ejecutarCambio {
            if (formulario.id == null) {
                repository.crear(request)
            } else {
                repository.actualizar(formulario.id, request)
            }
        }
    }

    fun solicitarEliminar(receta: RecetaDto) {
        if (_gestion.value.ocupado) return

        _gestion.value = GestionRecetasState(
            pendienteEliminar = receta
        )
    }

    fun confirmarEliminar() {
        if (_gestion.value.ocupado) return

        val receta = _gestion.value.pendienteEliminar ?: return

        ejecutarCambio {
            repository.eliminar(receta.id)
        }
    }

    private fun ejecutarCambio(
        operacion: suspend () -> Unit
    ) {
        _gestion.update { it.copy(ocupado = true, error = null) }

        // Evitamos que una consulta anterior sobrescriba el resultado nuevo.
        solicitud?.cancel()
        solicitud = null

        viewModelScope.launch {
            try {
                operacion()

                _gestion.value = GestionRecetasState()
                cargarRecetas()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _gestion.update {
                    it.copy(
                        ocupado = false,
                        error = mensajeError(error)
                    )
                }
            }
        }
    }

    private fun separarLineas(texto: String): List<String> {
        return texto.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    private fun mensajeError(error: Exception): String {
        return when (error) {
            is IOException ->
                "No se pudo conectar con el servidor. " +
                        "Comprueba que Spring Boot y el túnel ADB estén funcionando."

            is HttpException -> {
                val detalle = runCatching {
                    val contenido = error.response()
                        ?.errorBody()
                        ?.string()

                    Gson().fromJson(
                        contenido,
                        ErrorBackend::class.java
                    )?.mensaje
                }.getOrNull()

                detalle ?: "El servidor respondió con error HTTP ${error.code()}."
            }

            else ->
                "No se pudo completar la operación."
        }
    }

    private data class ErrorBackend(
        val mensaje: String? = null
    )
}