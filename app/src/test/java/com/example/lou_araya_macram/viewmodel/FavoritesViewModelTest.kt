package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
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
class FavoritesViewModelTest {
    private val repository = mockk<CatalogRepository>()
    private val session = UserSession().apply { profileId = "ana@correo.cl" }
    private val p1 = Product("p-1", "Arco", "D", ProductCategory.MATRIMONIOS, 1000, 10, 20, "Algodón", Availability.DISPONIBLE, "LAM-1", "Votos", 1, 2)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        every { repository.observeFavorites(any()) } returns MutableStateFlow(listOf(p1))
        coEvery { repository.refrescarProductos() } returns listOf(p1)
        coEvery { repository.refrescarFavoritos(any()) } returns setOf("p-1")
        coEvery { repository.removeFavorite(any(), any()) } returns Unit
        coEvery { repository.addFavorite(any(), any()) } returns Unit
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargaRemoveYRestoreFavoritos() = runTest {
        val vm = FavoritesViewModel(repository, session)
        val job = backgroundScope.launch { vm.uiState.collect {} }

        advanceUntilIdle()
        vm.uiState.value.products shouldHaveSize 1
        vm.uiState.value.loading shouldBe false

        vm.remove("p-1")
        vm.restore("p-1")
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.removeFavorite("ana@correo.cl", "p-1") }
        coVerify(exactly = 1) { repository.addFavorite("ana@correo.cl", "p-1") }

        job.cancel()
    }

    @Test
    fun siFallaBackend_muestraError() = runTest {
        coEvery { repository.refrescarProductos() } throws IOException("Sin red")
        val vm = FavoritesViewModel(repository, session)
        val job = backgroundScope.launch { vm.uiState.collect {} }

        advanceUntilIdle()
        vm.uiState.value.errorMessage!! shouldContain "Sin red"

        job.cancel()
    }
}
