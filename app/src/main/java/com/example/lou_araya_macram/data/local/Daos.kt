package com.example.lou_araya_macram.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun observeById(id: String): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: String): ProductEntity?

    @Query("SELECT * FROM products WHERE UPPER(qrCode) = UPPER(:code) LIMIT 1")
    suspend fun findByQr(code: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity)

    @Update
    suspend fun update(product: ProductEntity)
}

@Dao
interface FavoriteDao {
    @Query("SELECT productId FROM favorites WHERE profileId = :profileId")
    fun observeIds(profileId: String): Flow<List<String>>

    @Query("SELECT productId FROM favorites WHERE profileId = :profileId")
    suspend fun findIds(profileId: String): List<String>

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM favorites WHERE profileId = :profileId AND productId = :productId
        )
        """,
    )
    fun observeIsFavorite(profileId: String, productId: String): Flow<Boolean>

    @Query(
        """
        SELECT p.id, p.name, p.description, p.category, p.priceClp, p.widthCm, p.heightCm,
               p.materials, p.availability, p.qrCode, p.collectionName, p.yarnColor, p.backgroundColor,
               p.imagePath
        FROM products AS p
        INNER JOIN favorites AS f ON p.id = f.productId
        WHERE f.profileId = :profileId
        ORDER BY f.savedAt DESC
        """,
    )
    fun observeFavorites(profileId: String): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE profileId = :profileId AND productId = :productId")
    suspend fun delete(profileId: String, productId: String)
}

@Dao
interface QrScanDao {
    @Query("SELECT * FROM qr_scans WHERE profileId = :profileId AND code = :code LIMIT 1")
    suspend fun find(profileId: String, code: String): QrScanEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(scan: QrScanEntity)

    @Query(
        """
        UPDATE qr_scans
        SET scannedAt = :scannedAt, found = :found, productId = :productId
        WHERE id = :id
        """,
    )
    suspend fun updateStamp(id: Long, scannedAt: Long, found: Boolean, productId: String?)
}

@Dao
interface QuoteDao {
    @Query("SELECT * FROM quotes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE profileId = :profileId ORDER BY createdAt DESC")
    fun observeByProfile(profileId: String): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): QuoteEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(quote: QuoteEntity)

    @Update
    suspend fun update(quote: QuoteEntity)

    @Query("UPDATE quotes SET id = :newId WHERE id = :oldId")
    suspend fun updateId(oldId: String, newId: String)
}
