package com.example.martinichef_grupo14.repository

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class CatalogosRepositoryTest : StringSpec({

    "las recetas tienen identificadores unicos y datos completos" {
        val recetas = RecetasRepository.obtenerRecetas()

        recetas.isNotEmpty() shouldBe true

        recetas.map { it.id }.distinct().size shouldBe recetas.size

        recetas.forEach { receta ->
            receta.titulo.isNotBlank() shouldBe true
            receta.descripcion.isNotBlank() shouldBe true
            (receta.tiempoMinutos > 0) shouldBe true

            receta.ingredientes.isNotEmpty() shouldBe true
            receta.ingredientes.all {
                it.isNotBlank()
            } shouldBe true

            receta.pasos.isNotEmpty() shouldBe true
            receta.pasos.all {
                it.isNotBlank()
            } shouldBe true
        }
    }

    "cada receta del catalogo puede encontrarse por su identificador" {
        RecetasRepository.obtenerRecetas().forEach { receta ->
            RecetasRepository.buscarPorId(receta.id) shouldBe receta
        }
    }

    "buscar una receta inexistente devuelve null" {
        val idInexistente = (
                RecetasRepository.obtenerRecetas().maxOfOrNull { it.id }
                    ?: 0
                ) + 1

        RecetasRepository.buscarPorId(idInexistente) shouldBe null
    }

    "los contenidos tienen identificadores unicos y lecciones completas" {
        val contenidos = AprendizajeRepository.obtenerContenidos()

        contenidos.isNotEmpty() shouldBe true

        contenidos.map { it.id }.distinct().size shouldBe contenidos.size

        contenidos.forEach { contenido ->
            contenido.titulo.isNotBlank() shouldBe true
            contenido.descripcion.isNotBlank() shouldBe true
            (contenido.duracionMinutos > 0) shouldBe true

            contenido.lecciones.isNotEmpty() shouldBe true

            contenido.lecciones.forEach { leccion ->
                leccion.titulo.isNotBlank() shouldBe true
                leccion.explicacion.isNotBlank() shouldBe true
            }
        }
    }

    "cada contenido puede encontrarse por su identificador" {
        AprendizajeRepository.obtenerContenidos().forEach { contenido ->
            AprendizajeRepository.buscarPorId(
                contenido.id
            ) shouldBe contenido
        }
    }

    "buscar un contenido inexistente devuelve null" {
        val idInexistente = (
                AprendizajeRepository.obtenerContenidos()
                    .maxOfOrNull { it.id } ?: 0
                ) + 1

        AprendizajeRepository.buscarPorId(idInexistente) shouldBe null
    }
})