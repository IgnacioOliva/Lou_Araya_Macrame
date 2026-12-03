package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.repository.IndicadorRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.UserRole
import io.kotest.matchers.collections.shouldHaveSize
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
class CatalogViewModelTest {
    private val repository = mockk<CatalogRepository>()
    private val indicadorRepository = mockk<IndicadorRepository>()
    private val session = UserSession().apply { profileId = "ana@correo.cl" }

    private val p1 = Product("p-1", "Arco Aura", "Desc", ProductCategory.MATRIMONIOS, 189_000, 180, 220, "Algodón", Availability.DISPONIBLE, "LAM-1", "Votos", 1, 2)
    private val p2 = Product("p-2", "Tapiz Bosque", "Desc", ProductCategory.INTERIORES, 112_000, 80, 120, "Lana", Availability.INACTIVO, "LAM-2", "Casa", 1, 2)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        every { repository.observeProducts() } returns MutableStateFlow(listOf(p1, p2))
        every { repository.observeFavoriteIds(any()) } returns MutableStateFlow(setOf("p-1"))
        coEvery { repository.refrescarProductos() } returns listOf(p1, p2)
        coEvery { repository.refrescarFavoritos(any()) } returns setOf("p-1")
        coEvery { repository.toggleFavorite(any(), any()) } returns Unit
        coEvery { indicadorRepository.obtenerValorDolarClp() } returns 950.0
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaProductosDolarYFiltraPorTextoYCategoria() = runTest {
        val vm = CatalogViewModel(repository, session, SavedStateHandle(), indicadorRepository)
        val job = backgroundScope.launch { vm.uiState.collect {} }

        advanceUntilIdle()
        vm.uiState.value.products shouldHaveSize 1
        vm.uiState.value.valorDolarClp shouldBe 950.0
        vm.uiState.value.favoriteIds shouldBe setOf("p-1")

        vm.onQueryChange("Aura")
        advanceUntilIdle()
        vm.uiState.value.products shouldHaveSize 1

        vm.selectCategory(ProductCategory.FESTIVALES)
        advanceUntilIdle()
        vm.uiState.value.products shouldHaveSize 0

        vm.selectCategory(null)
        vm.onQueryChange("")
        vm.toggleFavorite("p-1")
        advanceUntilIdle()
        coVerify(exactly = 1) { repository.toggleFavorite("ana@correo.cl", "p-1") }

        session.setRole(UserRole.ADMINISTRADOR)
        advanceUntilIdle()
        vm.uiState.value.products shouldHaveSize 2

        job.cancel()
    }

    @Test
    fun cuandoFallaBackend_guardaError() = runTest {
        coEvery { repository.refrescarProductos() } throws IOException("Servidor apagado")
        val vm = CatalogViewModel(repository, session, SavedStateHandle(), indicadorRepository)
        val job = backgroundScope.launch { vm.uiState.collect {} }

        advanceUntilIdle()
        vm.uiState.value.errorMessage!! shouldContain "Servidor apagado"
        vm.uiState.value.loading shouldBe false

        job.cancel()
    }
}
