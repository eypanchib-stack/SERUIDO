package com.example.seruido.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val localeEs: Locale = Locale.forLanguageTag("es-CO")

fun Long.comoFechaHora(): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", localeEs).format(Date(this))

fun Double.comoDb(): String = String.format(localeEs, "%.1f", this)

fun Double.comoCoordenada(): String = String.format(Locale.US, "%.5f", this)
