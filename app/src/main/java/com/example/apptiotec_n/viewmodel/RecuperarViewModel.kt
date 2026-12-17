package com.example.apptiotec_n.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec_n.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RecuperarUiState(
    val correo: String = "",
    val palabraClave: String = "",
    val nuevaContrasena: String = "",
    val errorCorreo: String? = null,
    val errorPalabraClave: String? = null,
    val errorNuevaContrasena: String? = null,
    val mensajeError: String? = null,
    val recuperado: Boolean = false
)

/**
 * Recuperar contraseña sin internet: el usuario demuestra que es él con la
 * palabra clave que eligió al registrarse, y entonces puede poner una nueva.
 */
class RecuperarViewModel(
    application: Application,
    private val repositorio: UsuarioRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(application, UsuarioRepository(application))

    private val _uiState = MutableStateFlow(RecuperarUiState())
    val uiState: StateFlow<RecuperarUiState> = _uiState.asStateFlow()

    fun cambiarCorreo(valor: String) {
        _uiState.value = _uiState.value.copy(correo = valor, errorCorreo = null, mensajeError = null)
    }

    fun cambiarPalabraClave(valor: String) {
        _uiState.value = _uiState.value.copy(palabraClave = valor, errorPalabraClave = null, mensajeError = null)
    }

    fun cambiarNuevaContrasena(valor: String) {
        _uiState.value = _uiState.value.copy(nuevaContrasena = valor, errorNuevaContrasena = null)
    }

    // Validar formulario de recuperar contraseña
    fun validarFormulario(): Boolean {
        val estado = _uiState.value
        val errorCorreo = if (!esCorreoValido(estado.correo)) "Ingresa un correo válido" else null
        val errorPalabraClave = if (estado.palabraClave.isBlank()) {
            "La palabra clave es obligatoria"
        } else {
            null
        }
        val errorNuevaContrasena = if (estado.nuevaContrasena.length < 6) {
            "La contraseña debe tener al menos 6 caracteres"
        } else {
            null
        }

        _uiState.value = estado.copy(
            errorCorreo = errorCorreo,
            errorPalabraClave = errorPalabraClave,
            errorNuevaContrasena = errorNuevaContrasena
        )

        return errorCorreo == null && errorPalabraClave == null && errorNuevaContrasena == null
    }

    // Recuperar contraseña
    fun recuperar() {
        if (!validarFormulario()) return

        val estado = _uiState.value

        viewModelScope.launch {
            try {
                val cambiada = repositorio.recuperarContrasena(
                    correo = estado.correo,
                    palabraClave = estado.palabraClave,
                    nuevaContrasena = estado.nuevaContrasena
                )
                _uiState.value = if (cambiada) {
                    _uiState.value.copy(recuperado = true, mensajeError = null)
                } else {
                    _uiState.value.copy(mensajeError = "El correo o la palabra clave no coinciden")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    mensajeError = "No se pudo cambiar la contraseña"
                )
            }
        }
    }
}
