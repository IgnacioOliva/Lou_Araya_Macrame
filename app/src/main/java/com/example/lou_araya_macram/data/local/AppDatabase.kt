package com.example.lou_araya_macram.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ProductEntity::class,
        FavoriteEntity::class,
        QrScanEntity::class,
        QuoteEntity::class,
        UserEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun qrScanDao(): QrScanDao

    abstract fun quoteDao(): QuoteDao

    abstract fun userDao(): UserDao

    companion object {
        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "lou_araya.db",
            )
            .addMigrations(MIGRATION_2_3)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
        }
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE products ADD COLUMN imagePath TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE quotes ADD COLUMN clientName TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE quotes ADD COLUMN estimatedBudget REAL")
        db.execSQL("ALTER TABLE quotes ADD COLUMN adminNotes TEXT NOT NULL DEFAULT ''")
    }
}
