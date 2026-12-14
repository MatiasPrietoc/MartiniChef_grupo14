package com.example.martinichef_grupo14.data.model

data class RecetaDto(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val tiempoMinutos: Int,
    val ingredientes: List<String>,
    val pasos: List<String>,
    val propietarioId: Long? = null
)