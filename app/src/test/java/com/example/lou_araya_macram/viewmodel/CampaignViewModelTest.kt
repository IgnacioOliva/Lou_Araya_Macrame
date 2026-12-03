package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.data.repository.ComunicacionRepository
import com.example.lou_araya_macram.model.gestion.CampaignStatus
import com.example.lou_araya_macram.model.gestion.CollectionCampaign
import com.example.lou_araya_macram.model.gestion.ProductCategory
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CampaignViewModelTest {
    private val repository = mockk<ComunicacionRepository>()
    private val campana = CollectionCampaign("CAMP-1", "Primavera", "Desc", ProductCategory.MATRIMONIOS, "01/10", "30/11", CampaignStatus.PUBLICADA)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaSincronizaYManejaFalloDeBackend() = runTest {
        coEvery { repository.obtenerCampanas() } returns Result.success(listOf(campana))
        coEvery { repository.guardarCampana(campana, true) } returns Result.success(campana)

        val vm = CampaignViewModel(repository)
        advanceUntilIdle()
        vm.campaigns shouldHaveSize 1
        vm.isLoading shouldBe false

        vm.sincronizarCampana(campana, existe = true)
        advanceUntilIdle()
        coVerify(exactly = 1) { repository.guardarCampana(campana, true) }

        coEvery { repository.obtenerCampanas() } returns Result.failure(IOException("Backend offline"))
        vm.refrescar()
        advanceUntilIdle()
        vm.campaigns.shouldBeEmpty()
        vm.errorMessage!! shouldContain "Backend offline"
    }
}
