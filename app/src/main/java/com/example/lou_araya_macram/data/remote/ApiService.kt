package com.example.lou_araya_macram.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("productos")
    suspend fun getProductos(): List<ProductoDto>

    @GET("productos/{id}")
    suspend fun getProducto(@Path("id") id: String): ProductoDto

    @GET("productos/qr/{code}")
    suspend fun getProductoPorQr(@Path("code") code: String): ProductoDto

    @POST("productos")
    suspend fun createProducto(@Body producto: ProductoDto): ProductoDto

    @PUT("productos/{id}")
    suspend fun updateProducto(@Path("id") id: String, @Body producto: ProductoDto): ProductoDto

    @DELETE("productos/{id}")
    suspend fun deleteProducto(@Path("id") id: String): Response<Unit>

    @GET("eventos")
    suspend fun getEventos(): List<EventoMapaDto>

    @GET("favoritos/{profileId}")
    suspend fun getFavoritos(@Path("profileId") profileId: String): List<String>

    @POST("favoritos/{profileId}/{productId}")
    suspend fun addFavorito(
        @Path("profileId") profileId: String,
        @Path("productId") productId: String,
    ): Response<Unit>

    @DELETE("favoritos/{profileId}/{productId}")
    suspend fun removeFavorito(
        @Path("profileId") profileId: String,
        @Path("productId") productId: String,
    ): Response<Unit>

    @GET("solicitudes")
    suspend fun getSolicitudes(): List<SolicitudDto>

    @GET("solicitudes/{id}")
    suspend fun getSolicitud(@Path("id") id: String): SolicitudDto

    @POST("solicitudes")
    suspend fun createSolicitud(@Body solicitud: SolicitudDto): SolicitudDto

    @PUT("solicitudes/{id}")
    suspend fun updateSolicitud(@Path("id") id: String, @Body solicitud: SolicitudDto): SolicitudDto

    @DELETE("solicitudes/{id}")
    suspend fun deleteSolicitud(@Path("id") id: String): Response<Unit>

    @POST("usuarios/registro")
    suspend fun registrarUsuario(@Body request: RegistroUsuarioRequest): UsuarioDto

    @POST("usuarios/login")
    suspend fun loginUsuario(@Body request: LoginUsuarioRequest): UsuarioDto

    @GET("usuarios/{email}")
    suspend fun getUsuarioPorEmail(@Path("email") email: String): UsuarioDto

    @PUT("usuarios/{id}")
    suspend fun actualizarUsuario(@Path("id") id: Long, @Body request: ActualizarPerfilRequest): UsuarioDto

    @GET("campanas")
    suspend fun getCampanas(): List<CampanaDto>

    @POST("campanas")
    suspend fun createCampana(@Body campana: CampanaDto): CampanaDto

    @PUT("campanas/{id}")
    suspend fun updateCampana(@Path("id") id: String, @Body campana: CampanaDto): CampanaDto

    @DELETE("campanas/{id}")
    suspend fun deleteCampana(@Path("id") id: String): Response<Unit>

    @GET("notificaciones")
    suspend fun getNotificaciones(): List<NotificacionDto>

    @POST("notificaciones")
    suspend fun createNotificacion(@Body notificacion: NotificacionDto): NotificacionDto

    @PUT("notificaciones/{id}")
    suspend fun updateNotificacion(@Path("id") id: String, @Body notificacion: NotificacionDto): NotificacionDto

    @DELETE("notificaciones/{id}")
    suspend fun deleteNotificacion(@Path("id") id: String): Response<Unit>
}
