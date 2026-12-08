package com.maestro.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

/**
 * Lo que el NavHost le daba a cada entrada de la pila y la pila propia tiene que dar a mano: su propio
 * `rememberSaveable` y su propio dueño de ViewModels.
 *
 * Sin dueño propio, `viewModel { }` usaría el de la Activity (o el de la ventana en iPhone y la web) y
 * cada pantalla guardaría un solo ViewModel para siempre: volver al Inicio después de anotar una clase
 * mostraría los datos de la primera vez, y el detalle de un estudiante se quedaría con el de antes.
 * Cuando una pantalla sale de la pila, su estado y sus ViewModels se borran, como al hacer pop.
 */
class EstadoDeLasPantallas {
    private val duenos = mutableMapOf<String, ViewModelStoreOwner>()

    fun duenoDe(clave: String): ViewModelStoreOwner = duenos.getOrPut(clave) {
        val store = ViewModelStore()
        object : ViewModelStoreOwner {
            override val viewModelStore: ViewModelStore = store
        }
    }

    /** Borra lo de las pantallas que ya no están en la pila. Devuelve las claves que borró. */
    fun soltarLasQueSalieron(vigentes: Collection<String>): List<String> {
        val salieron = duenos.keys.filter { it !in vigentes }
        salieron.forEach { duenos.remove(it)?.viewModelStore?.clear() }
        return salieron
    }

    /** Cuántas pantallas tienen ViewModels guardados (para las pruebas). */
    val guardadas: Int get() = duenos.size
}

/**
 * Pinta la pantalla de arriba de [backStack] con su estado propio. Las de abajo no se pintan, pero su
 * `rememberSaveable` y sus ViewModels quedan guardados hasta que salgan de la pila.
 */
@Composable
fun PantallaDeArriba(backStack: List<Screen>, content: @Composable (Screen) -> Unit) {
    val holder: SaveableStateHolder = rememberSaveableStateHolder()
    val estado = remember { EstadoDeLasPantallas() }
    val screen = backStack.last()
    val clave = NavStack.clave(backStack.lastIndex, screen)

    holder.SaveableStateProvider(clave) {
        CompositionLocalProvider(LocalViewModelStoreOwner provides estado.duenoDe(clave)) {
            content(screen)
        }
    }

    val vigentes = NavStack.claves(backStack)
    SideEffect {
        estado.soltarLasQueSalieron(vigentes).forEach(holder::removeState)
    }
}
