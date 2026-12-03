package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.ScanOutcome
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScannerViewModelTest {
    private val repository = mockk<CatalogRepository>()
    private val session = UserSession().apply { profileId = "ana@correo.cl" }

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onCode_manejaTodosLosResultadosYReset() = runTest {
        val vm = ScannerViewModel(repository, session)

        coEvery { repository.resolveCode("ana@correo.cl", "QR-P1") } returns ScanOutcome.ProductFound("p-1")
        vm.onCode("QR-P1")
        advanceUntilIdle()
        vm.navigationEvents.first() shouldBe ScanNavigation.Product("p-1")

        coEvery { repository.resolveCode("ana@correo.cl", "QR-COL") } returns ScanOutcome.CollectionFound(ProductCategory.FESTIVALES)
        vm.onCode("QR-COL")
        advanceUntilIdle()
        vm.navigationEvents.first() shouldBe ScanNavigation.Collection(ProductCategory.FESTIVALES)

        coEvery { repository.resolveCode("ana@correo.cl", "QR-404") } returns ScanOutcome.NotFound("LAM-999")
        vm.onCode("QR-404")
        advanceUntilIdle()
        vm.uiState.value.message!! shouldContain "LAM-999"

        coEvery { repository.resolveCode("ana@correo.cl", "QR-AJENO") } returns ScanOutcome.NotRelated("Ajeno")
        vm.onCode("QR-AJENO")
        advanceUntilIdle()
        vm.uiState.value.message shouldBe "Ajeno"

        vm.reset()
        vm.uiState.value.message.shouldBeNull()
    }
}
