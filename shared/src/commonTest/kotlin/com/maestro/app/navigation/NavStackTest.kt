package com.maestro.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NavStackTest {
    private fun pila(vararg pantallas: Screen): MutableList<Screen> = mutableListOf(*pantallas)

    @Test
    fun `arranca en el Inicio con sesion y en la entrada sin ella`() {
        assertEquals(listOf<Screen>(Screen.Dashboard), NavStack.pilaInicial(conSesion = true))
        assertEquals(listOf<Screen>(Screen.Auth), NavStack.pilaInicial(conSesion = false))
    }

    @Test
    fun `entrar deja el Inicio solo y atras no vuelve a la entrada`() {
        val stack = pila(Screen.Auth)
        NavStack.navegar(stack, Screen.Dashboard)
        assertEquals(listOf<Screen>(Screen.Dashboard), stack)
        assertFalse(NavStack.volver(stack))
    }

    @Test
    fun `cerrar la sesion no deja nada atras`() {
        val stack = pila(Screen.Dashboard, Screen.Students, Screen.StudentDetail("s1"))
        NavStack.navegar(stack, Screen.Auth)
        assertEquals(listOf<Screen>(Screen.Auth), stack)
    }

    @Test
    fun `no repite la pantalla de arriba`() {
        val stack = pila(Screen.Dashboard, Screen.Classes)
        NavStack.navegar(stack, Screen.Classes)
        assertEquals(listOf<Screen>(Screen.Dashboard, Screen.Classes), stack)
    }

    @Test
    fun `dos estudiantes son dos pantallas`() {
        val stack = pila(Screen.Students, Screen.StudentDetail("s1"))
        NavStack.navegar(stack, Screen.StudentDetail("s2"))
        assertEquals(3, stack.size)
    }

    @Test
    fun `atras quita la de arriba`() {
        val stack = pila(Screen.Dashboard, Screen.Students, Screen.StudentDetail("s1"))
        assertTrue(NavStack.volver(stack))
        assertEquals(listOf<Screen>(Screen.Dashboard, Screen.Students), stack)
    }

    @Test
    fun `la misma pantalla dos veces en la pila tiene dos claves`() {
        val claves = NavStack.claves(listOf(Screen.Dashboard, Screen.Students, Screen.Dashboard))
        assertEquals(3, claves.toSet().size)
    }

    private class Contador : ViewModel() {
        var limpiado = false
        override fun onCleared() { limpiado = true }
    }

    @Test
    fun `los ViewModels de una pantalla que sale de la pila se borran`() {
        val estado = EstadoDeLasPantallas()
        val stack = listOf(Screen.Dashboard, Screen.Students)
        val (abajo, arriba) = NavStack.claves(stack)
        val vmDeArriba = ViewModelProvider.create(
            estado.duenoDe(arriba),
            viewModelFactory { initializer { Contador() } },
        )[Contador::class]
        estado.duenoDe(abajo)

        val salieron = estado.soltarLasQueSalieron(NavStack.claves(stack.dropLast(1)))

        assertEquals(listOf(arriba), salieron)
        assertTrue(vmDeArriba.limpiado)
        assertEquals(1, estado.guardadas)
    }
}
