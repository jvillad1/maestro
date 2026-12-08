package com.maestro.shared.time

import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

/**
 * La hora y la fecha de Maestro, con kotlinx-datetime (como Movi). Reemplaza los `expect`/`actual` de
 * `PlatformTime` (core) y `PlatformDate` (shared), que pedían `java.time`, `NSDateFormatter` y `Date` de JS.
 *
 * La zona es la del aparato, igual que antes: la agenda de una profesora es la de su reloj.
 */
fun epochMillis(): Long = Clock.System.now().toEpochMilliseconds()

fun today(zone: TimeZone = TimeZone.currentSystemDefault()): LocalDate = Clock.System.todayIn(zone)

/** Hoy en ISO, «2026-12-08». */
fun todayIsoDate(): String = today().toString()

/** El mes de hoy, «2026-12». */
fun currentMonth(): String = monthOf(today())

/** El mes de [date] en el formato que usan la API y las pantallas, «YYYY-MM». */
fun monthOf(date: LocalDate): String =
    "${date.year.toString().padStart(4, '0')}-${date.monthNumber.toString().padStart(2, '0')}"
