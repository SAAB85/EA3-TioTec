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

/** Lista de usuarios registrados. Solo el Administrador llega a esta pantalla. */
class UsuariosViewModel(
    application: Application,
    private val repositorio: UsuarioRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(application, UsuarioRepository(application))

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.usuarios.collect { lista ->
                _usuarios.value = lista
            }
        }
    }
}
