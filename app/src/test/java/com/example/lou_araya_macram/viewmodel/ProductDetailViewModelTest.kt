package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.repository.IndicadorRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.UserRole
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModelTest {
    private val repository = mockk<CatalogRepository>()
    private val indicadorRepository = mockk<IndicadorRepository>()
    private val session = UserSession().apply { profileId = "ana@correo.cl" }
    private val p1 = Product("p-1", "Arco", "D", ProductCategory.MATRIMONIOS, 189_000, 180, 220, "Algodón", Availability.DISPONIBLE, "LAM-1", "Votos", 1, 2)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        every { repository.observeProduct("p-1") } returns MutableStateFlow(p1)
        every { repository.observeIsFavorite(any(), "p-1") } returns MutableStateFlow(true)
        coEvery { repository.getProduct("p-1") } returns p1
        coEvery { repository.refrescarFavoritos(any()) } returns setOf("p-1")
        coEvery { repository.toggleFavorite(any(), "p-1") } returns Unit
        coEvery { indicadorRepository.obtenerValorDolarClp() } returns 940.0
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaDetalleDolarYToggleFavorite() = runTest {
        val vm = ProductDetailViewModel(repository, session, SavedStateHandle(mapOf("productId" to "p-1")), indicadorRepository)
        val job = backgroundScope.launch { vm.uiState.collect {} }

        advanceUntilIdle()
        vm.uiState.value.product?.id shouldBe "p-1"
        vm.uiState.value.isFavorite shouldBe true
        vm.uiState.value.valorDolarClp shouldBe 940.0

        vm.toggleFavorite()
        advanceUntilIdle()
        coVerify(exactly = 1) { repository.toggleFavorite("ana@correo.cl", "p-1") }

        session.setRole(UserRole.ADMINISTRADOR)
        vm.toggleFavorite()
        advanceUntilIdle()
        coVerify(exactly = 1) { repository.toggleFavorite("ana@correo.cl", "p-1") }

        job.cancel()
    }

    @Test
    fun siFallaBackend_muestraError() = runTest {
        coEvery { repository.getProduct("p-1") } throws IOException("Sin conexión")
        val vm = ProductDetailViewModel(repository, session, SavedStateHandle(mapOf("productId" to "p-1")), indicadorRepository)
        val job = backgroundScope.launch { vm.uiState.collect {} }

        advanceUntilIdle()
        vm.uiState.value.errorMessage!! shouldContain "Sin conexión"

        job.cancel()
    }
}
