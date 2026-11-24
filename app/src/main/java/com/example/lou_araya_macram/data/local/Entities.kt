package com.example.lou_araya_macram.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    indices = [Index(value = ["qrCode"], unique = true)],
)
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    val priceClp: Int,
    val widthCm: Int,
    val heightCm: Int,
    val materials: String,
    val availability: String,
    val qrCode: String,
    val collectionName: String,
    val yarnColor: Int,
    val backgroundColor: Int,
    val imagePath: String = "",
)

@Entity(
    tableName = "favorites",
    primaryKeys = ["profileId", "productId"],
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("productId")],
)
data class FavoriteEntity(
    val profileId: String,
    val productId: String,
    val savedAt: Long,
)

@Entity(
    tableName = "qr_scans",
    indices = [Index(value = ["profileId", "code"], unique = true)],
)
data class QrScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: String,
    val code: String,
    val productId: String?,
    val found: Boolean,
    val scannedAt: Long,
)

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val productId: String?,
    val eventType: String,
    val measurements: String,
    val material: String,
    val colors: String,
    val requiredDate: String,
    val notes: String,
    val status: String,
    val createdAt: Long,
    val clientName: String = "",
    val estimatedBudget: Double? = null,
    val adminNotes: String = "",
)
