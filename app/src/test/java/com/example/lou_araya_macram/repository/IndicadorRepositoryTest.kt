package com.example.lou_araya_macram.repository

import com.example.lou_araya_macram.data.remote.MindicadorApiService
import com.example.lou_araya_macram.data.remote.MindicadorResponseDto
import com.example.lou_araya_macram.data.remote.SerieIndicadorDto
import com.example.lou_araya_macram.data.repository.IndicadorRepository
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Test

class IndicadorRepositoryTest {
    private val api = mockk<MindicadorApiService>()
    private val repository = IndicadorRepository(api)

    @Test
    fun obtenerValorDolarClp_retornaPrimerValorDeLaSerie() = runTest {
        coEvery { api.getDolar() } returns MindicadorResponseDto(
            codigo = "dolar",
            nombre = "Dólar observado",
            unidad_medida = "Pesos",
            serie = listOf(SerieIndicadorDto("2026-12-03", 950.0)),
        )

        repository.obtenerValorDolarClp() shouldBe 950.0
    }

    @Test
    fun obtenerValorDolarClp_cuandoFallaORetornaVacio_devuelveNull() = runTest {
        coEvery { api.getDolar() } returns MindicadorResponseDto(serie = emptyList())
        repository.obtenerValorDolarClp().shouldBeNull()

        coEvery { api.getDolar() } throws IOException("Sin internet")
        repository.obtenerValorDolarClp().shouldBeNull()
    }

    @Test
    fun convertirYFormatearUsd_calculaCorrectamente() {
        IndicadorRepository.convertirClpAUsd(95_000, 950.0) shouldBe (100.0 plusOrMinus 0.001)
        IndicadorRepository.convertirClpAUsd(0, 950.0) shouldBe 0.0
        IndicadorRepository.convertirClpAUsd(10_000, 0.0) shouldBe 0.0
        IndicadorRepository.formatearUsd(190_000, 950.0) shouldBe "USD $200.00"
    }
}
