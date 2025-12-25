package com.example.quanlythuviencanhan

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookId: Int,
    val userId: Int,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)
