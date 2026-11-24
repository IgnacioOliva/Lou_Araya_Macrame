package com.example.lou_araya_macram.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val address: String = "",
    val role: String = "CLIENT" // "CLIENT" o "ADMIN"
)