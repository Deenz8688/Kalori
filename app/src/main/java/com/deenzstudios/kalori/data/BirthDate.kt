package com.deenzstudios.kalori.data

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeParseException

object BirthDate {
    fun parse(value: String): LocalDate? = try {
        LocalDate.parse(value)
    } catch (_: DateTimeParseException) {
        null
    }

    fun age(date: LocalDate, today: LocalDate = LocalDate.now()): Int? =
        if (date.isAfter(today)) null else Period.between(date, today).years
}
