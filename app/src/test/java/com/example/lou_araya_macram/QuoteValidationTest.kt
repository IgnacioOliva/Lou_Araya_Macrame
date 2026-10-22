package com.example.lou_araya_macram

import com.example.lou_araya_macram.domain.QuoteInput
import com.example.lou_araya_macram.domain.validateQuote
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuoteValidationTest {
    private val today: LocalDate = LocalDate.of(2026, 10, 21)

    @Test
    fun solicitudValidaNoTieneErrores() {
        val errors = validateQuote(
            QuoteInput(
                eventType = "Matrimonio",
                measurements = "180 x 220 cm",
                material = "Algodón",
                colors = "Crudo",
                requiredDate = today.plusDays(10),
                notes = "Para una ceremonia al aire libre",
            ),
            today,
        )
        assertTrue(errors.isValid)
    }

    @Test
    fun camposVaciosSeRechazan() {
        val errors = validateQuote(
            QuoteInput(
                eventType = "",
                measurements = "",
                material = "",
                colors = "",
                requiredDate = null,
                notes = "",
            ),
            today,
        )
        assertEquals("Elige el tipo de evento.", errors.eventType)
        assertEquals("Indica las medidas.", errors.measurements)
        assertEquals("Indica el material.", errors.material)
        assertEquals("Indica los colores.", errors.colors)
        assertEquals("Elige la fecha en que lo necesitas.", errors.requiredDate)
        assertNull(errors.notes)
    }

    @Test
    fun fechaPasadaSeRechaza() {
        val errors = validateQuote(validInput().copy(requiredDate = today.minusDays(1)), today)
        assertEquals("La fecha debe ser hoy o posterior.", errors.requiredDate)
    }

    @Test
    fun observacionesLargasSeRechazan() {
        val errors = validateQuote(validInput().copy(notes = "a".repeat(401)), today)
        assertEquals("Las observaciones pueden tener hasta 400 caracteres.", errors.notes)
    }

    private fun validInput() = QuoteInput(
        eventType = "Festival",
        measurements = "3 metros",
        material = "Yute",
        colors = "Arena",
        requiredDate = today,
        notes = "",
    )
}
