package com.example.apptiotec_n.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec_n.data.repository.UsuarioRepository
import com.example.apptiotec_n.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val mensajeError: String? = null,
    val usuarioIngresado: Usuario? = null
)

class LoginViewModel(
    application: Application,
    private val repositorio: UsuarioRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(application, UsuarioRepository(application))

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repositorio.crearUsuariosDemo()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    mensajeError = "No se pudieron crear los usuarios de prueba"
                )
            }
        }
    }

    fun cambiarCorreo(valor: String) {
        _uiState.value = _uiState.value.copy(
            correo = valor,
            errorCorreo = null,
            mensajeError = null
        )
    }

    fun cambiarContrasena(valor: String) {
        _uiState.value = _uiState.value.copy(
            contrasena = valor,
            errorContrasena = null,
            mensajeError = null
        )
    }

    // Validar formulario de login
    fun validarFormulario(): Boolean {
        val estado = _uiState.value
        val errorCorreo = when {
            estado.correo.isBlank() -> "El correo es obligatorio"
            !esCorreoValido(estado.correo) -> "Ingresa un correo válido"
            else -> null
        }
        val errorContrasena = if (estado.contrasena.isBlank()) {
            "La contraseña es obligatoria"
        } else {
            null
        }

        _uiState.value = estado.copy(
            errorCorreo = errorCorreo,
            errorContrasena = errorContrasena
        )

        return errorCorreo == null && errorContrasena == null
    }

    // Iniciar sesión
    fun ingresar() {
        if (!validarFormulario()) return

        val estado = _uiState.value

        viewModelScope.launch {
            try {
                val usuario = repositorio.iniciarSesion(estado.correo, estado.contrasena)
                if (usuario == null) {
                    _uiState.value = _uiState.value.copy(
                        mensajeError = "Correo o contraseña incorrectos"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        usuarioIngresado = usuario,
                        mensajeError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    mensajeError = "No se pudo iniciar sesión"
                )
            }
        }
    }

    // Después de navegar al inicio se limpia el formulario.
    fun sesionIniciada() {
        _uiState.value = LoginUiState()
    }
}

// Validación simple de correo: algo antes y después de la @ y un punto en el dominio.
fun esCorreoValido(correo: String): Boolean {
    val partes = correo.trim().split("@")
    return partes.size == 2 && partes[0].isNotBlank() && partes[1].contains(".")
}
