package com.example.quanlythuviencanhan

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface CommentDao {

    @Insert
    fun insert(c: Comment)

    @Query("""
        SELECT c.id, c.bookId, c.userId, c.content, c.createdAt, u.username
        FROM comments c
        JOIN users u ON u.id = c.userId
        WHERE c.bookId = :bookId
        ORDER BY c.createdAt DESC
    """)
    fun getByBook(bookId: Int): List<CommentWithUser>

    //Đếm số comments
    @Query("SELECT COUNT(*) FROM comments")
    fun countAllComments(): Int

    @Insert
    fun insertAll(list: List<Comment>)
}
