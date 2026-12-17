package com.example.apptiotec_n.viewmodel

import android.app.Application
import com.example.apptiotec_n.data.repository.UsuarioRepository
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
class RegistroViewModelTest : StringSpec({

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    fun crearViewModel(repositorio: UsuarioRepository) =
        RegistroViewModel(mockk<Application>(relaxed = true), repositorio)

    fun RegistroViewModel.llenarFormulario() {
        cambiarNombre("Seba")
        cambiarCorreo("seba@tiotec.cl")
        cambiarContrasena("123456")
        cambiarConfirmarContrasena("123456")
        cambiarPalabraClave("gato")
    }

    "si las contraseñas no coinciden muestra el error" {
        val viewModel = crearViewModel(mockk(relaxed = true))
        viewModel.llenarFormulario()
        viewModel.cambiarConfirmarContrasena("654321")

        viewModel.validarFormulario() shouldBe false

        viewModel.uiState.value.errores.confirmarContrasena shouldBe "Las contraseñas no coinciden"
    }

    "una contraseña corta no es válida" {
        val viewModel = crearViewModel(mockk(relaxed = true))
        viewModel.llenarFormulario()
        viewModel.cambiarContrasena("123")

        viewModel.validarFormulario() shouldBe false

        viewModel.uiState.value.errores.contrasena shouldBe
            "La contraseña debe tener al menos 6 caracteres"
    }

    "si el correo ya existe muestra el aviso" {
        val repositorio = mockk<UsuarioRepository>()
        coEvery { repositorio.registrar(any(), any(), any(), any()) } returns false
        val viewModel = crearViewModel(repositorio)
        viewModel.llenarFormulario()

        viewModel.registrar()

        viewModel.uiState.value.mensajeError shouldBe "Ya existe una cuenta con ese correo"
        viewModel.uiState.value.registrado shouldBe false
    }

    "con datos correctos la cuenta queda creada" {
        val repositorio = mockk<UsuarioRepository>()
        coEvery { repositorio.registrar("Seba", "seba@tiotec.cl", "123456", "gato") } returns true
        val viewModel = crearViewModel(repositorio)
        viewModel.llenarFormulario()

        viewModel.registrar()

        viewModel.uiState.value.registrado shouldBe true
    }
})
