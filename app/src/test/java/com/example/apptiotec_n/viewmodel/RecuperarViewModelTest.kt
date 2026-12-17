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
class RecuperarViewModelTest : StringSpec({

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    fun crearViewModel(repositorio: UsuarioRepository) =
        RecuperarViewModel(mockk<Application>(relaxed = true), repositorio)

    "con la palabra clave incorrecta muestra el aviso" {
        val repositorio = mockk<UsuarioRepository>()
        coEvery { repositorio.recuperarContrasena(any(), any(), any()) } returns false
        val viewModel = crearViewModel(repositorio)
        viewModel.cambiarCorreo("admin@tiotec.cl")
        viewModel.cambiarPalabraClave("perro")
        viewModel.cambiarNuevaContrasena("nueva123")

        viewModel.recuperar()

        viewModel.uiState.value.mensajeError shouldBe "El correo o la palabra clave no coinciden"
        viewModel.uiState.value.recuperado shouldBe false
    }

    "con la palabra clave correcta cambia la contraseña" {
        val repositorio = mockk<UsuarioRepository>()
        coEvery { repositorio.recuperarContrasena("admin@tiotec.cl", "tiotec", "nueva123") } returns true
        val viewModel = crearViewModel(repositorio)
        viewModel.cambiarCorreo("admin@tiotec.cl")
        viewModel.cambiarPalabraClave("tiotec")
        viewModel.cambiarNuevaContrasena("nueva123")

        viewModel.recuperar()

        viewModel.uiState.value.recuperado shouldBe true
    }

    "una contraseña nueva corta no es válida" {
        val viewModel = crearViewModel(mockk(relaxed = true))
        viewModel.cambiarCorreo("admin@tiotec.cl")
        viewModel.cambiarPalabraClave("tiotec")
        viewModel.cambiarNuevaContrasena("123")

        viewModel.validarFormulario() shouldBe false

        viewModel.uiState.value.errorNuevaContrasena shouldBe
            "La contraseña debe tener al menos 6 caracteres"
    }
})
