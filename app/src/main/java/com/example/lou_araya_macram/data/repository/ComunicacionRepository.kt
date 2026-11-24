package com.example.lou_araya_macram.data.repository

import com.example.lou_araya_macram.data.remote.ApiService
import com.example.lou_araya_macram.data.remote.RetrofitInstance
import com.example.lou_araya_macram.data.remote.toCampanaDto
import com.example.lou_araya_macram.data.remote.toCollectionCampaign
import com.example.lou_araya_macram.data.remote.toNotificacionDto
import com.example.lou_araya_macram.data.remote.toNotificationItem
import com.example.lou_araya_macram.model.gestion.CollectionCampaign
import com.example.lou_araya_macram.model.gestion.NotificationItem

class ComunicacionRepository(
    private val apiLocal: ApiService,
    private val apiRemota: ApiService,
    private val usarLocal: () -> Boolean = { RetrofitInstance.usarLocal },
) {
    private val api: ApiService
        get() = if (usarLocal()) apiLocal else apiRemota

    suspend fun obtenerCampanas(): Result<List<CollectionCampaign>> =
        runCatching { api.getCampanas().map { it.toCollectionCampaign() } }

    suspend fun guardarCampana(campana: CollectionCampaign, existe: Boolean): Result<CollectionCampaign> =
        runCatching {
            val dto = campana.toCampanaDto()
            val respuesta = if (existe) api.updateCampana(campana.id, dto) else api.createCampana(dto)
            respuesta.toCollectionCampaign()
        }

    suspend fun obtenerNotificaciones(): Result<List<NotificationItem>> =
        runCatching { api.getNotificaciones().map { it.toNotificationItem() } }

    suspend fun crearNotificacion(item: NotificationItem): Result<NotificationItem> =
        runCatching { api.createNotificacion(item.toNotificacionDto()).toNotificationItem() }

    suspend fun actualizarNotificacion(item: NotificationItem): Result<NotificationItem> =
        runCatching { api.updateNotificacion(item.id, item.toNotificacionDto()).toNotificationItem() }

    suspend fun eliminarNotificacion(id: String): Result<Unit> =
        runCatching { api.deleteNotificacion(id); Unit }
}
