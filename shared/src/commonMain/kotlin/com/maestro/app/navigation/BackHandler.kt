package com.maestro.app.navigation

import androidx.compose.runtime.Composable

/** El botón atrás del sistema, como el `BackHandlerEffect` de Movi. Solo Android tiene uno. */
@Composable
expect fun BackHandlerEffect(enabled: Boolean = true, onBack: () -> Unit)
