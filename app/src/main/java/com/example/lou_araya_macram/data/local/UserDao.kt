package com.example.lou_araya_macram.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Query("UPDATE users SET name = :name, email = :email, phone = :phone WHERE id = :id")
    suspend fun updateProfile(id: Long, name: String, email: String, phone: String)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?
}

suspend fun UserDao.ensureAdminAccount(passwordHash: String) {
    val email = "admin@louaraya.cl"
    if (getUserByEmail(email) != null) return
    insertUser(
        UserEntity(
            name = "Lou Araya",
            email = email,
            phone = "",
            passwordHash = passwordHash,
            address = "",
            role = "ADMIN",
        ),
    )
}