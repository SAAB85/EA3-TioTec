package com.example.apptiotec_n.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login_screen")
    data object Registro : Screen("registro_screen")
    data object Recuperar : Screen("recuperar_screen")
    data object Usuarios : Screen("usuarios_screen")
    data object Home : Screen("home_screen")
    data object Profile : Screen("profile_screen")
    data object Settings : Screen("settings_screen")
    data object Evaluacion : Screen("evaluacion_screen")
    data object Resultado : Screen("resultado_screen")
    data object Historial : Screen("historial_screen")
    data object Consejos : Screen("consejos_screen")
    data object ConsejosServidor : Screen("consejos_servidor_screen")
}