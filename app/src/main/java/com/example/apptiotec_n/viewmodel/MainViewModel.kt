package com.example.apptiotec_n.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apptiotec_n.model.Usuario
import com.example.apptiotec_n.navigation.NavigationEvent
import com.example.apptiotec_n.navigation.Screen
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _navigationEvents = MutableSharedFlow<NavigationEvent>()
    val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents.asSharedFlow()

    // Usuario con la sesión iniciada (null = nadie). Todas las pantallas lo leen
    // desde aquí para saber qué rol tiene y qué puede hacer.
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    // Guardar sesión del usuario
    fun iniciarSesion(usuario: Usuario) {
        _usuarioActual.value = usuario
        viewModelScope.launch {
            _navigationEvents.emit(NavigationEvent.NavigateTo(route = Screen.Home, limpiarPila = true))
        }
    }

    // Cerrar sesión
    fun cerrarSesion() {
        _usuarioActual.value = null
        viewModelScope.launch {
            _navigationEvents.emit(NavigationEvent.NavigateTo(route = Screen.Login, limpiarPila = true))
        }
    }

    fun navigateTo(screen: Screen) {
        viewModelScope.launch {
            _navigationEvents.emit(NavigationEvent.NavigateTo(route = screen))
        }
    }

    fun navigateBack() {
        viewModelScope.launch {
            _navigationEvents.emit(NavigationEvent.PopBackStack)
        }
    }

    fun navigateUp() {
        viewModelScope.launch {
            _navigationEvents.emit(NavigationEvent.NavigateUp)
        }
    }
}