package com.example.apptiotec_n.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.apptiotec_n.model.Rol
import com.example.apptiotec_n.navigation.Screen
import com.example.apptiotec_n.viewmodel.MainViewModel
import kotlinx.coroutines.launch

// Pantalla de inicio
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Usuario con sesión iniciada y su rol: decide qué opciones se muestran.
    val usuario by viewModel.usuarioActual.collectAsState()
    val rol = Rol.desdeNombre(usuario?.rol ?: "")

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Menú TíoTec",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
                HorizontalDivider()
                if (rol.puedeEditarPerfil) {
                    NavigationDrawerItem(
                        label = { Text("Ir a Perfil") },
                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.navigateTo(Screen.Profile)
                        }
                    )
                }
                if (rol.puedeVerHistorial) {
                    NavigationDrawerItem(
                        label = { Text("Historial") },
                        icon = { Icon(Icons.Default.History, contentDescription = null) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.navigateTo(Screen.Historial)
                        }
                    )
                }
                NavigationDrawerItem(
                    label = { Text("Consejos de seguridad") },
                    icon = { Icon(Icons.Default.Lightbulb, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.navigateTo(Screen.Consejos)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Consejos del microservicio") },
                    icon = { Icon(Icons.Default.Cloud, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.navigateTo(Screen.ConsejosServidor)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Configuración") },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.navigateTo(Screen.Settings)
                    }
                )
                if (rol.puedeVerUsuarios) {
                    NavigationDrawerItem(
                        label = { Text("Usuarios") },
                        icon = { Icon(Icons.Default.Group, contentDescription = null) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            viewModel.navigateTo(Screen.Usuarios)
                        }
                    )
                }
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text("Cerrar sesión") },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.cerrarSesion()
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                // Barra superior del inicio
                TopAppBar(
                    title = { Text("TíoTec - Inicio") },
                    expandedHeight = 48.dp,
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú lateral")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "¡Bienvenido a TíoTec Preventivo!",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Hola, ${usuario?.nombre ?: ""}",
                    style = MaterialTheme.typography.titleMedium
                )
                AssistChip(onClick = {}, label = { Text("Rol: ${rol.nombre}") })
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { viewModel.navigateTo(Screen.Evaluacion) }) {
                    Text("Comenzar evaluación")
                }
                if (rol.puedeVerHistorial) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { viewModel.navigateTo(Screen.Historial) }) {
                        Text("Ver historial")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = { viewModel.navigateTo(Screen.Consejos) }) {
                    Text("Consejos de seguridad")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = { viewModel.navigateTo(Screen.ConsejosServidor) }) {
                    Text("Consejos del microservicio")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = { viewModel.navigateTo(Screen.Settings) }) {
                    Text("Ir a Configuración")
                }
                if (rol.puedeVerUsuarios) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { viewModel.navigateTo(Screen.Usuarios) }) {
                        Text("Ver usuarios")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { viewModel.cerrarSesion() }) {
                    Text("Cerrar sesión")
                }
            }
        }
    }
}