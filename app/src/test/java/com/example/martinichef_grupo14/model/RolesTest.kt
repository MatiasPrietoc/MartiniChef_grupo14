package com.example.martinichef_grupo14.model
import com.example.martinichef_grupo14.data.model.Rol
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
class RolesTest : StringSpec({
    "lector solo consulta" {
        Rol.LECTOR.puedeCrear shouldBe false;Rol.LECTOR.puedeEliminar shouldBe false
        Rol.LECTOR.puedeEditar(1,1) shouldBe false
    }
    "cocinero crea y solo edita recetas propias" {
        Rol.COCINERO.puedeCrear shouldBe true;Rol.COCINERO.puedeEliminar shouldBe false
        Rol.COCINERO.puedeEditar(1,1) shouldBe true;Rol.COCINERO.puedeEditar(1,2) shouldBe false
        Rol.COCINERO.puedeEditar(1,null) shouldBe false
    }
    listOf(Rol.MODERADOR,Rol.ADMINISTRADOR).forEach { rol ->
        "$rol puede gestionar cualquier receta" {
            rol.puedeCrear shouldBe true;rol.puedeEliminar shouldBe true
            rol.puedeEditar(1,2) shouldBe true;rol.puedeEditar(1,null) shouldBe true
        }
    }
})
