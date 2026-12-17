package com.example.apptiotec_n.data.repository

import com.example.apptiotec_n.data.local.UsuarioDao
import com.example.apptiotec_n.model.Usuario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class UsuarioRepositoryTest : StringSpec({

    val ana = Usuario(
        id = 1,
        nombre = "Ana Admin",
        correo = "admin@tiotec.cl",
        contrasena = UsuarioRepository.aplicarHash("tiotec123"),
        palabraClave = UsuarioRepository.aplicarHash("tiotec"),
        rol = "Administrador"
    )

    "el hash nunca es la contraseña en texto y siempre da lo mismo" {
        val hash = UsuarioRepository.aplicarHash("tiotec123")

        hash shouldNotBe "tiotec123"
        hash.length shouldBe 64
        UsuarioRepository.aplicarHash("tiotec123") shouldBe hash
    }

    "iniciar sesión con la contraseña correcta devuelve el usuario" {
        val dao = mockk<UsuarioDao>(relaxed = true)
        coEvery { dao.buscarPorCorreo("admin@tiotec.cl") } returns ana

        val usuario = UsuarioRepository(dao).iniciarSesion(" Admin@TioTec.cl ", "tiotec123")

        usuario shouldBe ana
    }

    "iniciar sesión con otra contraseña devuelve null" {
        val dao = mockk<UsuarioDao>(relaxed = true)
        coEvery { dao.buscarPorCorreo("admin@tiotec.cl") } returns ana

        UsuarioRepository(dao).iniciarSesion("admin@tiotec.cl", "otra") shouldBe null
    }

    "no se puede registrar un correo que ya existe" {
        val dao = mockk<UsuarioDao>(relaxed = true)
        coEvery { dao.buscarPorCorreo("admin@tiotec.cl") } returns ana

        val creado = UsuarioRepository(dao).registrar("Ana", "admin@tiotec.cl", "123456", "gato")

        creado shouldBe false
        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    "un registro nuevo queda con rol Cliente y la contraseña con hash" {
        val dao = mockk<UsuarioDao>(relaxed = true)
        coEvery { dao.buscarPorCorreo("nuevo@tiotec.cl") } returns null
        coEvery { dao.insertar(any()) } returns 5L

        val creado = UsuarioRepository(dao).registrar("Nuevo", "nuevo@tiotec.cl", "123456", "gato")

        creado shouldBe true
        coVerify {
            dao.insertar(match {
                it.rol == "Cliente" && it.contrasena == UsuarioRepository.aplicarHash("123456")
            })
        }
    }

    "recuperar con la palabra clave correcta cambia la contraseña" {
        val dao = mockk<UsuarioDao>(relaxed = true)
        coEvery { dao.buscarPorCorreo("admin@tiotec.cl") } returns ana

        val cambiada = UsuarioRepository(dao).recuperarContrasena("admin@tiotec.cl", "TioTec", "nueva123")

        cambiada shouldBe true
        coVerify {
            dao.actualizar(match { it.contrasena == UsuarioRepository.aplicarHash("nueva123") })
        }
    }

    "la primera vez se crean los 4 usuarios de prueba" {
        val dao = mockk<UsuarioDao>(relaxed = true)
        coEvery { dao.contar() } returns 0

        UsuarioRepository(dao).crearUsuariosDemo()

        coVerify { dao.insertarTodos(match { it.size == 4 }) }
    }
})
