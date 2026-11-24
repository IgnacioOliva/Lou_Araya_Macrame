package com.example.lou_araya_macram.data.repository

import com.example.lou_araya_macram.data.remote.ApiService
import com.example.lou_araya_macram.data.remote.ProductoDto
import com.example.lou_araya_macram.data.remote.SolicitudDto

interface AlmacenLocal {
    suspend fun guardarProductos(productos: List<ProductoDto>)

    suspend fun guardarSolicitudes(solicitudes: List<SolicitudDto>)
}

class ProductoRepository(
    private val api: ApiService,
    private val local: AlmacenLocal,
) {
    suspend fun refrescarProductos(): List<ProductoDto> {
        val productos = api.getProductos()
        if (productos.isNotEmpty()) local.guardarProductos(productos)
        return productos
    }

    suspend fun refrescarSolicitudes() {
        val solicitudes = api.getSolicitudes()
        if (solicitudes.isNotEmpty()) local.guardarSolicitudes(solicitudes)
    }

    suspend fun publicarProducto(producto: ProductoDto): ProductoDto {
        val guardado = api.createProducto(producto)
        local.guardarProductos(listOf(guardado))
        return guardado
    }
}
