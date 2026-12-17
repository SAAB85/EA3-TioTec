package com.example.apptiotec_n.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = TioTecVerdeClaro,
    secondary = TioTecAzulClaro,
    tertiary = TioTecAmbarClaro,
    primaryContainer = TioTecVerdeOscuro,
    secondaryContainer = TioTecAzulOscuro,
    tertiaryContainer = TioTecAmbarOscuro
)

private val LightColorScheme = lightColorScheme(
    primary = TioTecVerde,
    secondary = TioTecAzul,
    tertiary = TioTecAmbar,
    primaryContainer = TioTecVerdeFondo,
    onPrimaryContainer = TioTecVerdeOscuro,
    secondaryContainer = TioTecAzulFondo,
    tertiaryContainer = TioTecAmbarFondo,
    background = TioTecFondo,
    surface = TioTecFondo
)

// Tema propio de TioTec
@Composable
fun AppTioTec_NTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // false = siempre se usan los colores de TioTec y no los del fondo de pantalla
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}