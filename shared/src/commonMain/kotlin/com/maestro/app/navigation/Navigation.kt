package com.maestro.app.navigation

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Las pantallas de Maestro, como el `Screen` de Movi: un `sealed class` con lo que cada una necesita
 * adentro, en vez de rutas de texto del NavHost. [StudentDetail] lleva el id del estudiante: dos
 * estudiantes distintos son dos pantallas distintas para la pila.
 */
sealed class Screen {
    data object Auth : Screen()
    data object Dashboard : Screen()
    data object Students : Screen()
    data class StudentDetail(val studentId: String) : Screen()
    data object Classes : Screen()
    data object Finances : Screen()
    data object Tasks : Screen()
    data object Events : Screen()
    data object Metronome : Screen()
    data object Guide : Screen()
}

/**
 * Las reglas de la pila de pantallas (el `backStack` de `App`). Van sobre un `MutableList` cualquiera
 * para poder probarlas sin Compose, como el `NavStack` de Movi.
 */
object NavStack {
    /** Con sesión se arranca en el Inicio; sin ella, en la entrada. */
    fun pilaInicial(conSesion: Boolean): List<Screen> =
        listOf(if (conSesion) Screen.Dashboard else Screen.Auth)

    /** `true` si [screen] se apila: no se repite la pantalla de arriba (el `launchSingleTop` de antes). */
    fun shouldPush(stack: List<Screen>, screen: Screen): Boolean =
        stack.isEmpty() || stack.last() != screen

    /**
     * ¿Ir a [screen] reemplaza la pila entera? Sí al salir de la entrada (atrás no puede volver al
     * formulario de quien acaba de entrar) y al ir a la entrada (cerrar la sesión no deja nada atrás).
     * Es el `popUpTo(0)` que hacía el NavHost.
     */
    fun shouldReplaceAll(stack: List<Screen>, screen: Screen): Boolean =
        screen == Screen.Auth || (stack.isNotEmpty() && stack.first() == Screen.Auth)

    fun navegar(stack: MutableList<Screen>, screen: Screen) {
        when {
            shouldReplaceAll(stack, screen) -> {
                if (stack.size == 1 && stack.first() == screen) return
                stack.clear()
                stack.add(screen)
            }
            shouldPush(stack, screen) -> stack.add(screen)
        }
    }

    /**
     * Quita la pantalla de arriba. Con una sola no hace nada: la última la cierra el sistema.
     * `removeAt(lastIndex)` y no `removeLast()`, que con el SDK 35 o más resuelve al de Java 21 y
     * revienta en Android 14 o anterior (la misma regla de Movi).
     */
    fun volver(stack: MutableList<Screen>): Boolean {
        if (stack.size <= 1) return false
        stack.removeAt(stack.lastIndex)
        return true
    }

    /**
     * La clave de la pantalla en la posición [indice]: guarda su estado (`rememberSaveable`) y sus
     * ViewModels. La posición entra en la clave porque la misma pantalla puede estar dos veces en la pila
     * (Inicio → Estudiantes → Inicio), y cada una tiene lo suyo, como las entradas del NavHost.
     */
    fun clave(indice: Int, screen: Screen): String = "$indice:$screen"

    fun claves(stack: List<Screen>): List<String> = stack.mapIndexed(::clave)
}

/** Ir a otra pantalla. Lo pone `App` para todas las pantallas. */
val LocalNavigate = staticCompositionLocalOf<(Screen) -> Unit> { {} }

/** Volver a la pantalla de antes. Lo pone `App` para todas las pantallas. */
val LocalGoBack = staticCompositionLocalOf<() -> Unit> { {} }
