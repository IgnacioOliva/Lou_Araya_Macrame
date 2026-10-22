package com.example.lou_araya_macram.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        FavoriteEntity::class,
        QrScanEntity::class,
        QuoteEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun qrScanDao(): QrScanDao

    abstract fun quoteDao(): QuoteDao

    companion object {
        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "lou_araya.db",
            )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
        }
    }
}
