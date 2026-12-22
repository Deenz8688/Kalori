package com.deenzstudios.kalori.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BirthDateTest {
    @Test
    fun ageChangesOnBirthday() {
        val birthDate = LocalDate.of(2000, 6, 15)
        assertEquals(24, BirthDate.age(birthDate, LocalDate.of(2025, 6, 14)))
        assertEquals(25, BirthDate.age(birthDate, LocalDate.of(2025, 6, 15)))
        assertEquals(25, BirthDate.age(birthDate, LocalDate.of(2025, 6, 16)))
    }

    @Test
    fun leapDayBirthDateUsesCompletedYears() {
        val birthDate = LocalDate.of(2000, 2, 29)
        assertEquals(24, BirthDate.age(birthDate, LocalDate.of(2025, 2, 28)))
        assertEquals(25, BirthDate.age(birthDate, LocalDate.of(2025, 3, 1)))
    }

    @Test
    fun futureBirthDateIsRejected() {
        assertNull(BirthDate.age(LocalDate.of(2026, 1, 1), LocalDate.of(2025, 12, 31)))
    }

    @Test
    fun oldProfilesAndInvalidDatesHaveNoBirthDate() {
        assertNull(BirthDate.parse(""))
        assertNull(BirthDate.parse("2000-02-30"))
        assertEquals(LocalDate.of(2000, 2, 29), BirthDate.parse("2000-02-29"))
    }
}
