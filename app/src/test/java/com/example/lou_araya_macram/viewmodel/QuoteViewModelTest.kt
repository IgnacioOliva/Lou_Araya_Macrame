package com.example.lou_araya_macram.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.lou_araya_macram.data.repository.CatalogRepository
import com.example.lou_araya_macram.data.session.UserSession
import com.example.lou_araya_macram.model.Availability
import com.example.lou_araya_macram.model.Product
import com.example.lou_araya_macram.model.ProductCategory
import com.example.lou_araya_macram.model.UserRole
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import java.time.LocalDate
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
class QuoteViewModelTest {
    private val repository = mockk<CatalogRepository>()
    private val p1 = Product("p-1", "Arco", "D", ProductCategory.MATRIMONIOS, 189_000, 180, 220, "Algodón crudo", Availability.A_PEDIDO, "LAM-1", "Votos", 1, 2)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun precargaProductoValidaYEnviaCotizacion() = runTest {
        val session = UserSession().apply {
            profileId = "ana@correo.cl"
            userName = "Ana"
        }
        coEvery { repository.getProduct("p-1") } returns p1
        coEvery { repository.submitQuote(any()) } returns "LAM-COT-ABC123"

        val vm = QuoteViewModel(repository, session, SavedStateHandle(mapOf("productId" to "p-1")))
        advanceUntilIdle()

        vm.uiState.value.eventType shouldBe "Matrimonio"
        vm.uiState.value.material shouldBe "Algodón crudo"

        vm.submit()
        vm.uiState.value.errors.measurements.shouldNotBeNull()

        vm.onEventType("Matrimonio")
        vm.onMeasurements("180 x 220 cm")
        vm.onMaterial("Algodón crudo")
        vm.onColors("Marfil")
        vm.onDate(LocalDate.now().plusDays(15))
        vm.onNotes("Ceremonia exterior")
        vm.submit()
        advanceUntilIdle()

        vm.uiState.value.confirmationId shouldBe "LAM-COT-ABC123"
    }

    @Test
    fun adminNoPuedeCotizarYErrorDeRedMuestraFormError() = runTest {
        val adminSession = UserSession().apply { setRole(UserRole.ADMINISTRADOR) }
        val vmAdmin = QuoteViewModel(repository, adminSession, SavedStateHandle())
        advanceUntilIdle()
        vmAdmin.uiState.value.isClient shouldBe false

        val clientSession = UserSession()
        coEvery { repository.submitQuote(any()) } throws IOException("Sin conexión")
        val vm = QuoteViewModel(repository, clientSession, SavedStateHandle())
        advanceUntilIdle()
        vm.onEventType("Festival")
        vm.onMeasurements("200x200")
        vm.onMaterial("Yute")
        vm.onColors("Arena")
        vm.onDate(LocalDate.now().plusDays(5))
        vm.submit()
        advanceUntilIdle()

        vm.uiState.value.formError.shouldNotBeNull()
    }
}
