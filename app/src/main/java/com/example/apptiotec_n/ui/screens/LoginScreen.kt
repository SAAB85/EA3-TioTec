package com.example.apptiotec_n.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apptiotec_n.R
import com.example.apptiotec_n.navigation.Screen
import com.example.apptiotec_n.viewmodel.LoginViewModel
import com.example.apptiotec_n.viewmodel.MainViewModel

// Pantalla de login
@Composable
fun LoginScreen(
    viewModel: MainViewModel,
    loginViewModel: LoginViewModel = viewModel()
) {
    val estado by loginViewModel.uiState.collectAsState()
    var verContrasena by remember { mutableStateOf(false) }

    // Cuando el ViewModel confirma el usuario, se guarda la sesión y se va al inicio.
    LaunchedEffect(estado.usuarioIngresado) {
        estado.usuarioIngresado?.let { usuario ->
            viewModel.iniciarSesion(usuario)
            loginViewModel.sesionIniciada()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo de TíoTec",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
        )

        Text(
            text = "TíoTec Preventivo",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Inicia sesión para continuar",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = estado.correo,
            onValueChange = { loginViewModel.cambiarCorreo(it) },
            label = { Text("Correo") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            isError = estado.errorCorreo != null,
            supportingText = { estado.errorCorreo?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = estado.contrasena,
            onValueChange = { loginViewModel.cambiarContrasena(it) },
            label = { Text("Contraseña") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { verContrasena = !verContrasena }) {
                    Icon(
                        if (verContrasena) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (verContrasena) "Ocultar contraseña" else "Ver contraseña"
                    )
                }
            },
            visualTransformation = if (verContrasena) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            isError = estado.errorContrasena != null,
            supportingText = { estado.errorContrasena?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Animación mensaje de error
        AnimatedVisibility(visible = estado.mensajeError != null) {
            Text(
                text = estado.mensajeError ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = { loginViewModel.ingresar() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Ingresar")
        }

        TextButton(onClick = { viewModel.navigateTo(Screen.Registro) }) {
            Text("¿No tienes cuenta? Regístrate")
        }
        TextButton(onClick = { viewModel.navigateTo(Screen.Recuperar) }) {
            Text("¿Olvidaste tu contraseña?")
        }

        Text(
            text = "Usuarios de prueba (clave tiotec123): admin@tiotec.cl, " +
                "tecnico@tiotec.cl, cliente@tiotec.cl, invitado@tiotec.cl",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
