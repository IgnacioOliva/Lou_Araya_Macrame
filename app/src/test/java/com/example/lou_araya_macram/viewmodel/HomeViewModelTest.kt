package com.example.lou_araya_macram.viewmodel

import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.UserRole
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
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
class HomeViewModelTest {
    private val activo = Product("p-1", "Arco", "D", ProductCategory.MATRIMONIOS, 1000, 10, 20, "Algodón", Availability.DISPONIBLE, "LAM-1", "Votos", 1, 2)
    private val inactivo = activo.copy(id = "p-2", availability = Availability.INACTIVO)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun filtraInactivosParaClienteYMuestraTodosParaAdmin() = runTest {
        val productos = MutableStateFlow(listOf(activo, inactivo))
        val rol = MutableStateFlow(UserRole.CLIENTE)
        val vm = HomeViewModel(productos, rol) {}
        val job = backgroundScope.launch { vm.uiState.collect {} }

        advanceUntilIdle()
        vm.uiState.value.products shouldHaveSize 1
        vm.uiState.value.errorMessage.shouldBeNull()

        rol.value = UserRole.ADMINISTRADOR
        advanceUntilIdle()
        vm.uiState.value.products shouldHaveSize 2

        job.cancel()
    }

    @Test
    fun siFallaSincronizar_muestraErrorYPermiteReintentar() = runTest {
        val productos = MutableStateFlow<List<Product>>(emptyList())
        val rol = MutableStateFlow(UserRole.CLIENTE)
        var fallar = true
        val vm = HomeViewModel(productos, rol) {
            if (fallar) throw IOException("Sin conexión")
            productos.value = listOf(activo)
        }
        val job = backgroundScope.launch { vm.uiState.collect {} }

        advanceUntilIdle()
        vm.uiState.value.errorMessage!! shouldContain "Sin conexión"

        fallar = false
        vm.refrescar()
        advanceUntilIdle()
        vm.uiState.value.errorMessage.shouldBeNull()
        vm.uiState.value.products shouldHaveSize 1
        vm.uiState.value.isLoading shouldBe false

        job.cancel()
    }
}
