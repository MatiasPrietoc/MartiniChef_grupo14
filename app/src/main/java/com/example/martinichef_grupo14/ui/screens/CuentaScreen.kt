package com.example.martinichef_grupo14.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.martinichef_grupo14.R
import com.example.martinichef_grupo14.data.model.Rol
import com.example.martinichef_grupo14.data.remote.SesionActual
import com.example.martinichef_grupo14.viewmodel.*

@Composable
fun CuentaScreen(
    modo: ModoCuenta,
    estado: CuentaState,
    onCambiar: (String, String) -> Unit,
    onEnviar: () -> Unit,
    onLogin: () -> Unit,
    onRegistro: () -> Unit,
    onRecuperar: () -> Unit,
    onVolver: () -> Unit,
    onUsuarios: () -> Unit,
    onSalir: () -> Unit,
) {
    val usuario by SesionActual.usuario.collectAsState()
    Column(
        Modifier.fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (modo != ModoCuenta.LOGIN)
            TextButton(onClick = onVolver, enabled = !estado.ocupado) { Text("← Volver") }
        if (modo == ModoCuenta.LOGIN)
            Image(
                painterResource(R.drawable.martini_chef_logo),
                "MartiniChef",
                Modifier.size(110.dp),
            )
        Text(
            when (modo) {
                ModoCuenta.LOGIN -> "Tu cocina empieza aquí"
                ModoCuenta.REGISTRO -> "Crear mi cuenta"
                ModoCuenta.RECUPERAR -> "Recuperar contraseña"
                ModoCuenta.PERFIL -> "Mis datos"
            },
            style = MaterialTheme.typography.headlineMedium,
        )
        if (modo == ModoCuenta.RECUPERAR)
            Text(
                "Usa el código privado que recibiste al registrarte. Al recuperar tu cuenta se reemplaza por uno nuevo."
            )
        if (modo == ModoCuenta.PERFIL) Text("Rol: ${usuario?.rol?.name.orEmpty()}")
        if (estado.codigoNuevo == null) {
            if (modo == ModoCuenta.REGISTRO || modo == ModoCuenta.PERFIL)
                CampoCuenta("nombre", "Nombre", estado.nombre, estado, onCambiar)
            CampoCuenta(
                "email",
                "Correo electrónico",
                estado.email,
                estado,
                onCambiar,
                tipo = KeyboardType.Email,
            )
            if (modo == ModoCuenta.REGISTRO || modo == ModoCuenta.PERFIL)
                CampoCuenta(
                    "direccion",
                    "Dirección (opcional)",
                    estado.direccion,
                    estado,
                    onCambiar,
                )
            if (modo == ModoCuenta.RECUPERAR)
                CampoCuenta(
                    "codigo",
                    "Código privado de recuperación",
                    estado.codigo,
                    estado,
                    onCambiar,
                )
            if (modo != ModoCuenta.PERFIL)
                CampoCuenta(
                    "password",
                    if (modo == ModoCuenta.RECUPERAR) "Nueva contraseña" else "Contraseña",
                    estado.password,
                    estado,
                    onCambiar,
                    secreto = true,
                )
            if (modo == ModoCuenta.REGISTRO || modo == ModoCuenta.RECUPERAR)
                CampoCuenta(
                    "confirmar",
                    "Repite la contraseña",
                    estado.confirmar,
                    estado,
                    onCambiar,
                    secreto = true,
                )
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = onEnviar,
                enabled = !estado.ocupado,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (estado.ocupado) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    if (estado.ocupado) "Procesando…"
                    else
                        when (modo) {
                            ModoCuenta.LOGIN -> "Entrar a mi cocina"
                            ModoCuenta.REGISTRO -> "Crear cuenta"
                            ModoCuenta.RECUPERAR -> "Cambiar contraseña"
                            ModoCuenta.PERFIL -> "Guardar cambios"
                        }
                )
            }
        }
        estado.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        estado.codigoNuevo?.let { codigo ->
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Guarda tu código privado", style = MaterialTheme.typography.titleMedium)
                    SelectionContainer { Text(codigo) }
                    Text("Puedes mantener presionado el texto para copiarlo. No lo compartas.")
                }
            }
            Button(onClick = onLogin, modifier = Modifier.fillMaxWidth()) {
                Text("Ya guardé mi código. Iniciar sesión")
            }
        }
        if (modo == ModoCuenta.LOGIN) {
            TextButton(onClick = onRegistro, enabled = !estado.ocupado) { Text("Crear mi cuenta") }
            TextButton(onClick = onRecuperar, enabled = !estado.ocupado) {
                Text("Olvidé mi contraseña")
            }
        }
        if (modo == ModoCuenta.PERFIL) {
            if (usuario?.rol == Rol.ADMINISTRADOR)
                OutlinedButton(onClick = onUsuarios, enabled = !estado.ocupado) {
                    Text("Administrar usuarios y roles")
                }
            OutlinedButton(onClick = onSalir, enabled = !estado.ocupado) { Text("Cerrar sesión") }
        }
    }
}

@Composable
private fun CampoCuenta(
    clave: String,
    etiqueta: String,
    valor: String,
    estado: CuentaState,
    onCambiar: (String, String) -> Unit,
    secreto: Boolean = false,
    tipo: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { onCambiar(clave, it) },
        label = { Text(etiqueta) },
        enabled = !estado.ocupado,
        singleLine = true,
        isError = estado.errores[clave] != null,
        supportingText = { estado.errores[clave]?.let { Text(it) } },
        trailingIcon = {
            if (estado.errores[clave] != null) Icon(Icons.Default.Error, "Error en $etiqueta")
        },
        visualTransformation =
            if (secreto) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions =
            KeyboardOptions(keyboardType = if (secreto) KeyboardType.Password else tipo),
        modifier = Modifier.fillMaxWidth(),
    )
}
