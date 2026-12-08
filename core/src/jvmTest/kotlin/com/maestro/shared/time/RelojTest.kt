package com.maestro.shared.time

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RelojTest {
    @Test
    fun `el mes lleva el cero adelante`() {
        assertEquals("2026-03", monthOf(LocalDate(2026, 3, 9)))
        assertEquals("2026-12", monthOf(LocalDate(2026, 12, 31)))
    }

    @Test
    fun `hoy y el mes de hoy van en el formato de la API`() {
        assertTrue(Regex("""\d{4}-\d{2}-\d{2}""").matches(todayIsoDate()))
        assertTrue(todayIsoDate().startsWith(currentMonth()))
    }
}
