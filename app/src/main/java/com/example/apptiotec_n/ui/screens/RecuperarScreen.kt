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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apptiotec_n.viewmodel.MainViewModel
import com.example.apptiotec_n.viewmodel.RecuperarViewModel
import kotlinx.coroutines.delay

// Pantalla recuperar contraseña
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarScreen(
    viewModel: MainViewModel,
    recuperarViewModel: RecuperarViewModel = viewModel()
) {
    val estado by recuperarViewModel.uiState.collectAsState()

    LaunchedEffect(estado.recuperado) {
        if (estado.recuperado) {
            delay(1200)
            viewModel.navigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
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
                text = "Escribe tu correo y la palabra clave que elegiste al registrarte.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = estado.correo,
                onValueChange = { recuperarViewModel.cambiarCorreo(it) },
                label = { Text("Correo") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                isError = estado.errorCorreo != null,
                supportingText = { estado.errorCorreo?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.palabraClave,
                onValueChange = { recuperarViewModel.cambiarPalabraClave(it) },
                label = { Text("Palabra clave") },
                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                isError = estado.errorPalabraClave != null,
                supportingText = { estado.errorPalabraClave?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.nuevaContrasena,
                onValueChange = { recuperarViewModel.cambiarNuevaContrasena(it) },
                label = { Text("Nueva contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                isError = estado.errorNuevaContrasena != null,
                supportingText = {
                    Text(estado.errorNuevaContrasena ?: "Mínimo 6 caracteres")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { recuperarViewModel.recuperar() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Cambiar contraseña")
            }

            AnimatedVisibility(visible = estado.mensajeError != null) {
                Text(
                    text = estado.mensajeError ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            AnimatedVisibility(visible = estado.recuperado) {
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
                        Text("Contraseña cambiada. Ya puedes iniciar sesión.")
                    }
                }
            }
        }
    }
}
