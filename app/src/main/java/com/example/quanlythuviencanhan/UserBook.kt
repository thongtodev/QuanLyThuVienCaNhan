package com.example.quanlythuviencanhan

import androidx.room.Entity

@Entity(
    tableName = "user_books",
    primaryKeys = ["userId", "bookId"]
)
data class UserBook(
    val userId: Int,
    val bookId: Int,
    val trangThaiDoc: Int = 0,
    val ngayHoanThanh: Long? = null,
    val addedAt: Long = System.currentTimeMillis()
)
