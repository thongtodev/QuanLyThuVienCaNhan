package com.example.quanlythuviencanhan

data class CommentWithUser(
    val id: Int,
    val bookId: Int,
    val userId: Int,
    val content: String,
    val createdAt: Long,
    val username: String
)
