package com.example.apptiotec_n.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec_n.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val confirmarContrasena: String = "",
    val palabraClave: String = "",
    val errores: RegistroErrores = RegistroErrores(),
    val mensajeError: String? = null,
    val registrado: Boolean = false
)

data class RegistroErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val contrasena: String? = null,
    val confirmarContrasena: String? = null,
    val palabraClave: String? = null
)

class RegistroViewModel(
    application: Application,
    private val repositorio: UsuarioRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(application, UsuarioRepository(application))

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun cambiarNombre(valor: String) {
        _uiState.value = _uiState.value.copy(
            nombre = valor,
            errores = _uiState.value.errores.copy(nombre = null)
        )
    }

    fun cambiarCorreo(valor: String) {
        _uiState.value = _uiState.value.copy(
            correo = valor,
            errores = _uiState.value.errores.copy(correo = null),
            mensajeError = null
        )
    }

    fun cambiarContrasena(valor: String) {
        _uiState.value = _uiState.value.copy(
            contrasena = valor,
            errores = _uiState.value.errores.copy(contrasena = null)
        )
    }

    fun cambiarConfirmarContrasena(valor: String) {
        _uiState.value = _uiState.value.copy(
            confirmarContrasena = valor,
            errores = _uiState.value.errores.copy(confirmarContrasena = null)
        )
    }

    fun cambiarPalabraClave(valor: String) {
        _uiState.value = _uiState.value.copy(
            palabraClave = valor,
            errores = _uiState.value.errores.copy(palabraClave = null)
        )
    }

    // Validar formulario de registro
    fun validarFormulario(): Boolean {
        val estado = _uiState.value
        val errores = RegistroErrores(
            nombre = when {
                estado.nombre.isBlank() -> "El nombre es obligatorio"
                estado.nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
                else -> null
            },
            correo = when {
                estado.correo.isBlank() -> "El correo es obligatorio"
                !esCorreoValido(estado.correo) -> "Ingresa un correo válido"
                else -> null
            },
            contrasena = if (estado.contrasena.length < 6) {
                "La contraseña debe tener al menos 6 caracteres"
            } else {
                null
            },
            confirmarContrasena = if (estado.confirmarContrasena != estado.contrasena) {
                "Las contraseñas no coinciden"
            } else {
                null
            },
            palabraClave = if (estado.palabraClave.isBlank()) {
                "La palabra clave es obligatoria"
            } else {
                null
            }
        )

        _uiState.value = estado.copy(errores = errores)

        return errores.nombre == null &&
            errores.correo == null &&
            errores.contrasena == null &&
            errores.confirmarContrasena == null &&
            errores.palabraClave == null
    }

    // Registrar usuario
    fun registrar() {
        if (!validarFormulario()) return

        val estado = _uiState.value

        viewModelScope.launch {
            try {
                val creado = repositorio.registrar(
                    nombre = estado.nombre,
                    correo = estado.correo,
                    contrasena = estado.contrasena,
                    palabraClave = estado.palabraClave
                )
                _uiState.value = if (creado) {
                    _uiState.value.copy(registrado = true, mensajeError = null)
                } else {
                    _uiState.value.copy(mensajeError = "Ya existe una cuenta con ese correo")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    mensajeError = "No se pudo crear la cuenta"
                )
            }
        }
    }
}
