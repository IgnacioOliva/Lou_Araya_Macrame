package com.example.lou_araya_macram.repository

import com.example.lou_araya_macram.data.remote.ApiService
import com.example.lou_araya_macram.data.remote.CampanaDto
import com.example.lou_araya_macram.data.remote.NotificacionDto
import com.example.lou_araya_macram.data.repository.ComunicacionRepository
import com.example.lou_araya_macram.model.gestion.CampaignStatus
import com.example.lou_araya_macram.model.gestion.CollectionCampaign
import com.example.lou_araya_macram.model.gestion.NotificationItem
import com.example.lou_araya_macram.model.gestion.NotificationType
import com.example.lou_araya_macram.model.gestion.ProductCategory
import com.example.lou_araya_macram.model.gestion.UserRole
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Test
import retrofit2.Response

class ComunicacionRepositoryTest {
    private val apiLocal = mockk<ApiService>()
    private val apiRemota = mockk<ApiService>()
    private val repository = ComunicacionRepository(apiLocal, apiRemota, usarLocal = { true })

    private val campanaDto = CampanaDto(
        id = "CAMP-001",
        title = "Primavera",
        description = "Colección",
        category = "MATRIMONIOS",
        startDate = "01/10/2026",
        endDate = "30/11/2026",
        status = "PUBLICADA",
        associatedProductIds = listOf("p-aura"),
        promoPushMessage = "Hola",
        pushSentCount = 5,
    )

    private val notificacionDto = NotificacionDto(
        id = "NOT-001",
        title = "Aviso",
        message = "Mensaje",
        type = "PROMOCION",
        timestamp = "Ahora",
        isRead = false,
        targetRole = "CLIENTE",
        relatedEntityId = "CAMP-001",
    )

    @Test
    fun campanas_obtenerCrearActualizarYError() = runTest {
        coEvery { apiLocal.getCampanas() } returns listOf(campanaDto)
        coEvery { apiLocal.createCampana(any()) } returns campanaDto
        coEvery { apiLocal.updateCampana("CAMP-001", any()) } returns campanaDto.copy(title = "Actualizada")

        repository.obtenerCampanas().getOrThrow() shouldHaveSize 1

        val campana = CollectionCampaign(
            id = "CAMP-001",
            title = "Primavera",
            description = "Colección",
            category = ProductCategory.MATRIMONIOS,
            startDate = "01/10/2026",
            endDate = "30/11/2026",
            status = CampaignStatus.PUBLICADA,
        )
        repository.guardarCampana(campana, existe = false).getOrThrow().id shouldBe "CAMP-001"
        repository.guardarCampana(campana, existe = true).getOrThrow().title shouldBe "Actualizada"

        coEvery { apiLocal.getCampanas() } throws IOException("Sin red")
        repository.obtenerCampanas().isFailure shouldBe true
    }

    @Test
    fun notificaciones_crudCompleto() = runTest {
        coEvery { apiLocal.getNotificaciones() } returns listOf(notificacionDto)
        coEvery { apiLocal.createNotificacion(any()) } returns notificacionDto
        coEvery { apiLocal.updateNotificacion("NOT-001", any()) } returns notificacionDto.copy(isRead = true)
        coEvery { apiLocal.deleteNotificacion("NOT-001") } returns Response.success(Unit)

        repository.obtenerNotificaciones().getOrThrow() shouldHaveSize 1

        val item = NotificationItem("NOT-001", "Aviso", "Mensaje", NotificationType.PROMOCION, "Ahora", false, UserRole.CLIENTE, "CAMP-001")
        repository.crearNotificacion(item).getOrThrow().id shouldBe "NOT-001"
        repository.actualizarNotificacion(item.copy(isRead = true)).getOrThrow().isRead shouldBe true
        repository.eliminarNotificacion("NOT-001").isSuccess shouldBe true

        coVerify(exactly = 1) { apiLocal.deleteNotificacion("NOT-001") }
    }
}
