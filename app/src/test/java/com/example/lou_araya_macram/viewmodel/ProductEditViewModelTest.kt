package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.UserRole
import io.kotest.matchers.shouldBe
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
class ProductEditViewModelTest {
    private val repository = mockk<CatalogRepository>()
    private val p1 = Product("p-1", "Arco", "Desc", ProductCategory.MATRIMONIOS, 189_000, 180, 220, "Algodón", Availability.DISPONIBLE, "LAM-1", "Votos", 1, 2)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun clienteNoPuedeEditarYAdminValidaYGuarda() = runTest {
        val clientSession = UserSession()
        val vmClient = ProductEditViewModel(repository, clientSession, SavedStateHandle(mapOf("productId" to "p-1")))
        advanceUntilIdle()
        vmClient.uiState.value.isAdmin shouldBe false

        val adminSession = UserSession().apply { setRole(UserRole.ADMINISTRADOR) }
        coEvery { repository.getProduct("p-1") } returns p1
        coEvery { repository.updateProduct(any()) } returns Result.success(Unit)

        val vm = ProductEditViewModel(repository, adminSession, SavedStateHandle(mapOf("productId" to "p-1")))
        advanceUntilIdle()
        vm.uiState.value.name shouldBe "Arco"

        vm.onName("")
        vm.onDescription("")
        vm.onPrice("0")
        vm.onWidth("0")
        vm.onHeight("0")
        vm.onMaterials("")
        vm.save()
        vm.uiState.value.nameError shouldBe "Escribe el nombre."
        vm.uiState.value.saved shouldBe false

        vm.onName("Arco Nuevo")
        vm.onDescription("Descripción nueva")
        vm.onCategory(ProductCategory.INTERIORES.label)
        vm.onAvailability(Availability.A_PEDIDO.label)
        vm.onPrice("200000")
        vm.onWidth("190")
        vm.onHeight("230")
        vm.onMaterials("Lino")
        vm.save()
        advanceUntilIdle()

        vm.uiState.value.saved shouldBe true
        coVerify(exactly = 1) { repository.updateProduct(any()) }
    }

    @Test
    fun siFallaUpdateProducto_noMarcaComoGuardado() = runTest {
        val adminSession = UserSession().apply { setRole(UserRole.ADMINISTRADOR) }
        coEvery { repository.getProduct("p-1") } returns p1
        coEvery { repository.updateProduct(any()) } returns Result.failure(IOException("Sin red"))

        val vm = ProductEditViewModel(repository, adminSession, SavedStateHandle(mapOf("productId" to "p-1")))
        advanceUntilIdle()
        vm.save()
        advanceUntilIdle()

        vm.uiState.value.saved shouldBe false
        vm.uiState.value.nameError shouldBe "Sin conexión con el servidor. No se pudo guardar."
    }
}
