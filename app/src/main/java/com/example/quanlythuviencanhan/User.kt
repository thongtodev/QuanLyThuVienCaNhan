package com.example.quanlythuviencanhan

import androidx.room.Entity
import androidx.room.PrimaryKey
object Roles {
    const val USER = 0
    const val ADMIN = 1
}

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,
    var username: String,
    var password: String,
    var phone: String,
    var role: Int = Roles.USER
)

