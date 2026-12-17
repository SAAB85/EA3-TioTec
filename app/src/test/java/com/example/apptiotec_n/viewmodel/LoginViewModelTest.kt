package com.example.apptiotec_n.viewmodel

import android.app.Application
import com.example.apptiotec_n.data.repository.UsuarioRepository
import com.example.apptiotec_n.model.Usuario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest : StringSpec({

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    // El repositorio es un mock: la prueba no usa la base de datos real.
    fun crearViewModel(repositorio: UsuarioRepository) =
        LoginViewModel(mockk<Application>(relaxed = true), repositorio)

    "con los campos vacíos muestra los dos errores" {
        val viewModel = crearViewModel(mockk(relaxed = true))

        viewModel.validarFormulario() shouldBe false

        viewModel.uiState.value.errorCorreo shouldBe "El correo es obligatorio"
        viewModel.uiState.value.errorContrasena shouldBe "La contraseña es obligatoria"
    }

    "un correo sin @ no es válido" {
        val viewModel = crearViewModel(mockk(relaxed = true))
        viewModel.cambiarCorreo("admin.tiotec.cl")
        viewModel.cambiarContrasena("tiotec123")

        viewModel.validarFormulario() shouldBe false

        viewModel.uiState.value.errorCorreo shouldBe "Ingresa un correo válido"
    }

    "con datos incorrectos muestra el aviso y no inicia sesión" {
        val repositorio = mockk<UsuarioRepository>(relaxed = true)
        coEvery { repositorio.iniciarSesion(any(), any()) } returns null
        val viewModel = crearViewModel(repositorio)
        viewModel.cambiarCorreo("admin@tiotec.cl")
        viewModel.cambiarContrasena("mala")

        viewModel.ingresar()

        viewModel.uiState.value.mensajeError shouldBe "Correo o contraseña incorrectos"
        viewModel.uiState.value.usuarioIngresado shouldBe null
    }

    "con datos correctos deja listo el usuario para entrar" {
        val ana = Usuario(1, "Ana Admin", "admin@tiotec.cl", "hash", "hash", "Administrador")
        val repositorio = mockk<UsuarioRepository>(relaxed = true)
        coEvery { repositorio.iniciarSesion("admin@tiotec.cl", "tiotec123") } returns ana
        val viewModel = crearViewModel(repositorio)
        viewModel.cambiarCorreo("admin@tiotec.cl")
        viewModel.cambiarContrasena("tiotec123")

        viewModel.ingresar()

        viewModel.uiState.value.usuarioIngresado shouldBe ana
    }

    "si la base de datos falla se muestra un mensaje (try-catch)" {
        val repositorio = mockk<UsuarioRepository>(relaxed = true)
        coEvery { repositorio.iniciarSesion(any(), any()) } throws RuntimeException("sin base")
        val viewModel = crearViewModel(repositorio)
        viewModel.cambiarCorreo("admin@tiotec.cl")
        viewModel.cambiarContrasena("tiotec123")

        viewModel.ingresar()

        viewModel.uiState.value.mensajeError shouldBe "No se pudo iniciar sesión"
    }
})
