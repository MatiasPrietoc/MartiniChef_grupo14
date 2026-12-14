package com.example.martinichef_grupo14.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.martinichef_grupo14.data.model.*
import com.example.martinichef_grupo14.viewmodel.CuentaState

@Composable
fun UsuariosScreen(
    estado: CuentaState,
    onVolver: () -> Unit,
    onReintentar: () -> Unit,
    onCambiar: (CuentaDto, Rol, Boolean) -> Unit,
) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onVolver) { Text("← Volver") }
        Text("Usuarios y permisos", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Lector: consulta. Cocinero: crea y edita sus recetas. Moderador: gestiona recetas. Administrador: también gestiona usuarios."
        )
        if (estado.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
        estado.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onReintentar) { Text("Reintentar") }
        }
        estado.mensaje?.let { Text(it) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(estado.usuarios, key = { it.id }) { usuario ->
                var abierto by remember(usuario.id) { mutableStateOf(false) }
                var pendiente by remember(usuario.id) { mutableStateOf<Rol?>(null) }
                var confirmarEstado by remember(usuario.id) { mutableStateOf(false) }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(usuario.email)
                        Text("${usuario.rol} · ${if(usuario.activo) "Activo" else "Desactivado"}")
                        Box {
                            TextButton(onClick = { abierto = true }, enabled = !estado.ocupado) {
                                Text("Cambiar rol")
                            }
                            DropdownMenu(
                                expanded = abierto,
                                onDismissRequest = { abierto = false },
                            ) {
                                Rol.entries.forEach { rol ->
                                    DropdownMenuItem(
                                        text = { Text(rol.name) },
                                        onClick = {
                                            abierto = false
                                            pendiente = rol
                                        },
                                    )
                                }
                            }
                        }
                        TextButton(
                            onClick = { confirmarEstado = true },
                            enabled = !estado.ocupado,
                        ) {
                            Text(if (usuario.activo) "Desactivar cuenta" else "Activar cuenta")
                        }
                    }
                }
                if (pendiente != null || confirmarEstado)
                    AlertDialog(
                        onDismissRequest = {
                            pendiente = null
                            confirmarEstado = false
                        },
                        title = { Text("Confirmar cambio") },
                        text = {
                            Text(
                                "Se actualizarán los permisos de ${usuario.email}. Sus sesiones se cerrarán."
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    onCambiar(
                                        usuario,
                                        pendiente ?: usuario.rol,
                                        if (confirmarEstado) !usuario.activo else usuario.activo,
                                    )
                                    pendiente = null
                                    confirmarEstado = false
                                }
                            ) {
                                Text("Confirmar")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    pendiente = null
                                    confirmarEstado = false
                                }
                            ) {
                                Text("Cancelar")
                            }
                        },
                    )
            }
        }
    }
}
