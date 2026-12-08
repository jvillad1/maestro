package com.maestro.app.navigation

import androidx.compose.runtime.Composable

@Composable
actual fun BackHandlerEffect(enabled: Boolean, onBack: () -> Unit) {
    // iPhone no tiene botón atrás: se vuelve con los botones de la app.
}
