package com.example.martinichef_grupo14.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.perfilDataStore by preferencesDataStore(name = "perfil_preferences")

class PerfilDataStore(
    context: Context,
    usuarioId: Long? = com.example.martinichef_grupo14.data.remote.SesionActual.usuario.value?.id,
) {

    private val appContext = context.applicationContext

    // Cada cuenta conserva su fotografía local por separado.
    private val ARCHIVO_FOTO = stringPreferencesKey("archivo_foto_${usuarioId ?: "dispositivo"}")

    val archivoFotoFlow: Flow<String?> =
        appContext.perfilDataStore.data.map { preferences -> preferences[ARCHIVO_FOTO] }

    suspend fun guardarNombreArchivo(nombre: String) {
        appContext.perfilDataStore.edit { preferences -> preferences[ARCHIVO_FOTO] = nombre }
    }
}
