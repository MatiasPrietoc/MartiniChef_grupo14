package com.example.martinichef_grupo14.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.martinichef_grupo14.data.model.CuentaDto
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.martinichef_grupo14.data.model.RecetaDto
import com.example.martinichef_grupo14.viewmodel.FormularioReceta
import com.example.martinichef_grupo14.viewmodel.GestionRecetasState
import com.example.martinichef_grupo14.viewmodel.RecetasRemotasUiState

@Composable
fun RecetasRemotasScreen(
    estado: RecetasRemotasUiState,
    gestion: GestionRecetasState,
    onReintentar: () -> Unit,
    onVolver: () -> Unit,
    onNueva: () -> Unit,
    onEditar: (RecetaDto) -> Unit,
    onSolicitarEliminar: (RecetaDto) -> Unit,
    onCambiarFormulario: (FormularioReceta) -> Unit,
    onGuardar: () -> Unit,
    onConfirmarEliminar: () -> Unit,
    onCerrarDialogo: () -> Unit,
    usuario: CuentaDto? = null
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TextButton(
            onClick = onVolver,
            enabled = !gestion.ocupado,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text("← Volver")
        }

        Text(
            text = "Recetas de mi cocina",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Text(
            text = "Rol: ${usuario?.rol?.name.orEmpty()}. Consulta las preparaciones de la comunidad.",
            modifier = Modifier.padding(
                horizontal = 24.dp,
                vertical = 8.dp
            )
        )

        if (usuario?.rol?.puedeCrear == true) Button(
            onClick = onNueva,
            enabled = !gestion.ocupado,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
        ) {
            Text("Crear receta")
        }

        when (estado) {
            RecetasRemotasUiState.Cargando -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is RecetasRemotasUiState.Error -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = estado.mensaje,
                        color = MaterialTheme.colorScheme.error
                    )

                    Button(
                        onClick = onReintentar,
                        enabled = !gestion.ocupado
                    ) {
                        Text("Reintentar")
                    }
                }
            }

            is RecetasRemotasUiState.Exito -> {
                if (estado.recetas.isEmpty()) {
                    Text(
                        text = "Todavía no tienes recetas. ¡Crea la primera!",
                        modifier = Modifier.padding(24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = estado.recetas,
                            key = { it.id }
                        ) { receta ->
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = receta.titulo,
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Text(receta.descripcion)

                                    Text(
                                        text = "${receta.tiempoMinutos} minutos",
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Text(
                                        text = "Ingredientes",
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    receta.ingredientes.forEach {
                                        Text("• $it")
                                    }

                                    Text(
                                        text = "Preparación",
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    receta.pasos.forEachIndexed { indice, paso ->
                                        Text("${indice + 1}. $paso")
                                    }

                                    if (usuario?.let { it.rol.puedeEditar(it.id, receta.propietarioId) } == true) OutlinedButton(
                                        onClick = { onEditar(receta) },
                                        enabled = !gestion.ocupado,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Editar receta")
                                    }

                                    if (usuario?.rol?.puedeEliminar == true) TextButton(
                                        onClick = {
                                            onSolicitarEliminar(receta)
                                        },
                                        enabled = !gestion.ocupado,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Eliminar receta",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val formulario = gestion.formulario

    if (formulario != null) {
        AlertDialog(
            onDismissRequest = onCerrarDialogo,
            title = {
                Text(
                    if (formulario.id == null) {
                        "Crear receta"
                    } else {
                        "Editar receta"
                    }
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CampoFormularioReceta(
                        etiqueta = "Título",
                        valor = formulario.titulo,
                        habilitado = !gestion.ocupado,
                        unaLinea = true,
                        onCambio = {
                            onCambiarFormulario(
                                formulario.copy(titulo = it)
                            )
                        }
                    )

                    CampoFormularioReceta(
                        etiqueta = "Descripción",
                        valor = formulario.descripcion,
                        habilitado = !gestion.ocupado,
                        onCambio = {
                            onCambiarFormulario(
                                formulario.copy(descripcion = it)
                            )
                        }
                    )

                    CampoFormularioReceta(
                        etiqueta = "Tiempo en minutos",
                        valor = formulario.tiempo,
                        habilitado = !gestion.ocupado,
                        unaLinea = true,
                        onCambio = {
                            onCambiarFormulario(
                                formulario.copy(tiempo = it)
                            )
                        }
                    )

                    Text("Escribe un ingrediente por línea.")

                    CampoFormularioReceta(
                        etiqueta = "Ingredientes",
                        valor = formulario.ingredientes,
                        habilitado = !gestion.ocupado,
                        onCambio = {
                            onCambiarFormulario(
                                formulario.copy(ingredientes = it)
                            )
                        }
                    )

                    Text("Escribe un paso por línea.")

                    CampoFormularioReceta(
                        etiqueta = "Pasos",
                        valor = formulario.pasos,
                        habilitado = !gestion.ocupado,
                        onCambio = {
                            onCambiarFormulario(
                                formulario.copy(pasos = it)
                            )
                        }
                    )

                    gestion.error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onGuardar,
                    enabled = !gestion.ocupado
                ) {
                    Text(
                        if (gestion.ocupado) "Guardando…" else "Guardar"
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onCerrarDialogo,
                    enabled = !gestion.ocupado
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    val recetaEliminar = gestion.pendienteEliminar

    if (recetaEliminar != null) {
        AlertDialog(
            onDismissRequest = onCerrarDialogo,
            title = {
                Text("Eliminar receta")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "¿Quieres eliminar «${recetaEliminar.titulo}»? " +
                                "Esta acción no se puede deshacer."
                    )

                    gestion.error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmarEliminar,
                    enabled = !gestion.ocupado
                ) {
                    Text(
                        text = if (gestion.ocupado) {
                            "Eliminando…"
                        } else {
                            "Eliminar"
                        },
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onCerrarDialogo,
                    enabled = !gestion.ocupado
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun CampoFormularioReceta(
    etiqueta: String,
    valor: String,
    habilitado: Boolean,
    onCambio: (String) -> Unit,
    unaLinea: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        enabled = habilitado,
        singleLine = unaLinea,
        modifier = Modifier.fillMaxWidth()
    )
}