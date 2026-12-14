package com.example.martinichef_grupo14.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.martinichef_grupo14.model.PerfilGuardado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.usuarioDataStore by preferencesDataStore(name = "usuario_preferences")

// Caché local del perfil para la pantalla principal. La autenticación pertenece al backend.
// Aquí no se guardan contraseñas ni tokens de acceso.
class UsuarioDataStore(context: Context) {
    private val appContext = context.applicationContext

    private companion object {
        val NOMBRE = stringPreferencesKey("nombre")
        val EMAIL = stringPreferencesKey("email")
        val DIRECCION = stringPreferencesKey("direccion")
    }

    val perfilFlow: Flow<PerfilGuardado?> =
        appContext.usuarioDataStore.data.map { preferences ->
            preferences[EMAIL]?.let { email ->
                PerfilGuardado(
                    preferences[NOMBRE].orEmpty(),
                    email,
                    preferences[DIRECCION].orEmpty(),
                )
            }
        }

    suspend fun guardarPerfil(nombre: String, email: String, direccion: String) {
        appContext.usuarioDataStore.edit { preferences ->
            preferences[NOMBRE] = nombre.trim()
            preferences[EMAIL] = email.trim()
            preferences[DIRECCION] = direccion.trim()
            // Elimina las credenciales del prototipo anterior durante la migración.
            preferences.remove(stringPreferencesKey("password_hash"))
            preferences.remove(stringPreferencesKey("password_salt"))
        }
    }
}
