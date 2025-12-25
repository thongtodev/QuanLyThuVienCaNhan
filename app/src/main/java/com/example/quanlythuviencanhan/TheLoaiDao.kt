package com.example.quanlythuviencanhan

import androidx.room.*

@Dao
interface TheLoaiDao {

    @Insert
    fun insert(theLoai: TheLoai)

    @Query("SELECT * FROM theloai ORDER BY id DESC")
    fun getAll(): List<TheLoai>

    @Query("SELECT * FROM theloai WHERE id = :id LIMIT 1")
    fun getById(id: Int): TheLoai?

    @Update
    fun update(theLoai: TheLoai)

    @Delete
    fun delete(theLoai: TheLoai)

    //Đếm số thể loại
    @Query("SELECT COUNT(*) FROM theloai")
    fun countAllTheLoai(): Int

    @Insert
    fun insertAll(list: List<TheLoai>): List<Long>

}
