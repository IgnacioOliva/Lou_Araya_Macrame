package com.example.lou_araya_macram.util

import com.example.lou_araya_macram.view.auth.esCorreoValido
import com.example.lou_araya_macram.view.components.formatClp
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.Test

class UtilAndValidationTest {
    @Test
    fun passwordHasher_generaSha256Deterministico() {
        val hash1 = PasswordHasher.hash("Admin1234")
        val hash2 = PasswordHasher.hash("Admin1234")
        val hashOtro = PasswordHasher.hash("OtraClave")

        hash1.length shouldBe 64
        hash1 shouldBe hash2
        hash1 shouldNotBe hashOtro
    }

    @Test
    fun esCorreoValido_validaFormatoCorrectoEIncorrecto() {
        esCorreoValido("admin@louaraya.cl") shouldBe true
        esCorreoValido(" usuario.test+1@dominio.com ") shouldBe true
        esCorreoValido("sin-arroba.cl") shouldBe false
        esCorreoValido("correo@sinpunto") shouldBe false
        esCorreoValido("") shouldBe false
    }

    @Test
    fun formatClp_formateaPesosChilenos() {
        formatClp(189000) shouldBe "$189.000"
        formatClp(42000) shouldBe "$42.000"
    }
}
