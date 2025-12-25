package com.example.quanlythuviencanhan

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.OnConflictStrategy
@Dao
interface UserDao {

    @Insert
    fun insert(user: User)

    @Query("""
        SELECT * FROM users 
        WHERE username = :u AND password = :p
        LIMIT 1
    """)
    fun login(u: String, p: String): User?

    @Query("SELECT * FROM users WHERE username = :u LIMIT 1")
    fun checkUser(u: String): User?
    
    @Query("SELECT * FROM users LIMIT 1")
    fun getUser(): User?

    @Query("SELECT id, username FROM users ORDER BY username ASC")
    fun getAllMini(): List<UserMini>

    @Query("SELECT COUNT(*) FROM users")
    fun countAllUsers(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertIgnore(user: User): Long

    @Query("SELECT id FROM users")
    fun getAllIds(): List<Int>
}
