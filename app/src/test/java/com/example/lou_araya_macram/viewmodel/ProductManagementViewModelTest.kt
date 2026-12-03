package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.gestion.Product as GestionProduct
import com.example.lou_araya_macram.model.gestion.ProductCategory as GestionCategory
import com.example.lou_araya_macram.model.gestion.ProductStatus
import io.kotest.matchers.nulls.shouldBeNull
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
class ProductManagementViewModelTest {
    private val repository = mockk<CatalogRepository>()
    private val existing = Product("p-1", "Arco", "D", ProductCategory.MATRIMONIOS, 100_000, 100, 200, "Algodón", Availability.DISPONIBLE, "LAM-1", "Votos", 1, 2)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        every { repository.observeProducts() } returns MutableStateFlow(listOf(existing))
        coEvery { repository.refrescarProductos() } returns listOf(existing)
        coEvery { repository.addProduct(any()) } returns Result.success(Unit)
        coEvery { repository.updateProduct(any()) } returns Result.success(Unit)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun guardarNuevoEditarYCambiarEstado() = runTest {
        val vm = ProductManagementViewModel(repository)
        val job = backgroundScope.launch { vm.productos.collect {} }
        advanceUntilIdle()

        val nuevo = GestionProduct("p-nuevo", "Nuevo", GestionCategory.INTERIORES, "50 cm x 80 cm", "Lino", 55000.0, ProductStatus.ACTIVO, "Desc")
        vm.guardar(nuevo)
        advanceUntilIdle()
        coVerify(exactly = 1) { repository.addProduct(any()) }

        val editado = nuevo.copy(id = "p-1", status = ProductStatus.INACTIVO)
        vm.guardar(editado)
        vm.cambiarEstado(editado)
        advanceUntilIdle()
        coVerify(exactly = 2) { repository.updateProduct(any()) }
        vm.errorMessage.value.shouldBeNull()

        coEvery { repository.refrescarProductos() } throws IOException("Sin conexión")
        vm.refrescar()
        advanceUntilIdle()
        vm.errorMessage.value!! shouldContain "Sin conexión"

        job.cancel()
    }
}
