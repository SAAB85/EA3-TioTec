package com.example.apptiotec_n.model

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class RolTest : StringSpec({

    "el administrador tiene todos los permisos" {
        val rol = Rol.Administrador

        rol.puedeVerHistorial shouldBe true
        rol.puedeEditarConsejos shouldBe true
        rol.puedeEliminarConsejos shouldBe true
        rol.puedeVerUsuarios shouldBe true
    }

    "el técnico edita consejos pero no los elimina" {
        Rol.Tecnico.puedeEditarConsejos shouldBe true
        Rol.Tecnico.puedeEliminarConsejos shouldBe false
        Rol.Tecnico.puedeVerUsuarios shouldBe false
    }

    "el cliente ve su historial pero no edita consejos" {
        Rol.Cliente.puedeVerHistorial shouldBe true
        Rol.Cliente.puedeEditarConsejos shouldBe false
    }

    "el invitado no tiene permisos" {
        Rol.Invitado.puedeVerHistorial shouldBe false
        Rol.Invitado.puedeEditarPerfil shouldBe false
        Rol.Invitado.puedeEditarConsejos shouldBe false
    }

    "el texto guardado en la base se convierte en el rol correcto" {
        Rol.desdeNombre("Administrador") shouldBe Rol.Administrador
        Rol.desdeNombre("Técnico") shouldBe Rol.Tecnico
        Rol.desdeNombre("Cliente") shouldBe Rol.Cliente
        Rol.desdeNombre("cualquier cosa") shouldBe Rol.Invitado
    }
})
