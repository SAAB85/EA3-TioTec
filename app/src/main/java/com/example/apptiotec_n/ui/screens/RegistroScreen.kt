package com.example.apptiotec_n.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apptiotec_n.viewmodel.MainViewModel
import com.example.apptiotec_n.viewmodel.RegistroViewModel
import kotlinx.coroutines.delay

// Pantalla de registro
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    viewModel: MainViewModel,
    registroViewModel: RegistroViewModel = viewModel()
) {
    val estado by registroViewModel.uiState.collectAsState()

    // Si la cuenta se creó, se muestra el aviso y se vuelve al login.
    LaunchedEffect(estado.registrado) {
        if (estado.registrado) {
            delay(1200)
            viewModel.navigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Las cuentas nuevas quedan con el rol Cliente.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = estado.nombre,
                onValueChange = { registroViewModel.cambiarNombre(it) },
                label = { Text("Nombre") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                isError = estado.errores.nombre != null,
                supportingText = { estado.errores.nombre?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.correo,
                onValueChange = { registroViewModel.cambiarCorreo(it) },
                label = { Text("Correo") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                isError = estado.errores.correo != null,
                supportingText = { estado.errores.correo?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.contrasena,
                onValueChange = { registroViewModel.cambiarContrasena(it) },
                label = { Text("Contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                isError = estado.errores.contrasena != null,
                supportingText = {
                    Text(estado.errores.contrasena ?: "Mínimo 6 caracteres")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.confirmarContrasena,
                onValueChange = { registroViewModel.cambiarConfirmarContrasena(it) },
                label = { Text("Repite la contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                isError = estado.errores.confirmarContrasena != null,
                supportingText = { estado.errores.confirmarContrasena?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.palabraClave,
                onValueChange = { registroViewModel.cambiarPalabraClave(it) },
                label = { Text("Palabra clave de recuperación") },
                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                isError = estado.errores.palabraClave != null,
                supportingText = {
                    Text(estado.errores.palabraClave ?: "La pedirás si olvidas tu contraseña")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { registroViewModel.registrar() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Crear cuenta")
            }

            AnimatedVisibility(visible = estado.mensajeError != null) {
                Text(
                    text = estado.mensajeError ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            AnimatedVisibility(visible = estado.registrado) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Text("Cuenta creada. Ya puedes iniciar sesión.")
                    }
                }
            }
        }
    }
}
