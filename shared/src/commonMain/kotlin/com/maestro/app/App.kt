package com.maestro.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import com.maestro.app.data.SessionManager
import com.maestro.app.data.createRepository
import com.maestro.app.dev.USE_MOCK
import com.maestro.app.navigation.BackHandlerEffect
import com.maestro.app.navigation.LocalGoBack
import com.maestro.app.navigation.LocalNavigate
import com.maestro.app.navigation.NavStack
import com.maestro.app.navigation.PantallaDeArriba
import com.maestro.app.navigation.Screen
import com.maestro.app.network.apiBaseUrl
import com.maestro.app.network.createHttpClient
import com.maestro.app.theme.MaestroTheme
import com.maestro.app.ui.auth.AuthScreen
import com.maestro.app.ui.classes.ClassesScreen
import com.maestro.app.ui.dashboard.DashboardScreen
import com.maestro.app.ui.events.EventsScreen
import com.maestro.app.ui.finances.FinancesScreen
import com.maestro.app.ui.guide.GuideScreen
import com.maestro.app.ui.metronome.MetronomeScreen
import com.maestro.app.ui.students.StudentDetailScreen
import com.maestro.app.ui.students.StudentsScreen
import com.maestro.app.ui.tasks.TasksScreen
import com.maestro.shared.repository.MaestroRepositoryImpl

@Composable
fun App() {
    MaestroTheme {
        val remote = remember { MaestroRepositoryImpl(createHttpClient(), apiBaseUrl()) }
        val repository = remember { createRepository(remote) }

        // La pila de pantallas, como en Movi: una lista de [Screen] en vez del NavHost. Arriba está la que se ve.
        val backStack = remember {
            mutableStateListOf<Screen>().apply { addAll(NavStack.pilaInicial(USE_MOCK || SessionManager.loggedIn)) }
        }
        val navigate: (Screen) -> Unit = remember { { screen -> NavStack.navegar(backStack, screen) } }
        val goBack: () -> Unit = remember { { NavStack.volver(backStack) } }

        // Cerrar la sesión (desde el menú, o cuando se borra el token) lleva a la entrada sin nada atrás.
        LaunchedEffect(SessionManager.loggedIn) {
            if (!USE_MOCK && !SessionManager.loggedIn) navigate(Screen.Auth)
        }

        BackHandlerEffect(enabled = backStack.size > 1, onBack = goBack)

        CompositionLocalProvider(LocalNavigate provides navigate, LocalGoBack provides goBack) {
            PantallaDeArriba(backStack) { screen ->
                when (screen) {
                    Screen.Auth -> AuthScreen(remote) { navigate(Screen.Dashboard) }
                    Screen.Dashboard -> DashboardScreen(repository, if (USE_MOCK) "Sofía" else SessionManager.userName ?: "")
                    Screen.Students -> StudentsScreen(repository)
                    is Screen.StudentDetail -> StudentDetailScreen(screen.studentId, repository)
                    Screen.Classes -> ClassesScreen(repository)
                    Screen.Finances -> FinancesScreen(repository)
                    Screen.Tasks -> TasksScreen(repository)
                    Screen.Events -> EventsScreen(repository)
                    Screen.Metronome -> MetronomeScreen()
                    Screen.Guide -> GuideScreen()
                }
            }
        }
    }
}
