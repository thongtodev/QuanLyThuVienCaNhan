package com.example.quanlythuviencanhan

import androidx.room.*

@Dao
interface BookDao {

    @Insert
    fun insert(book: Book)

    @Update
    fun update(book: Book)

    @Delete
    fun delete(book: Book)

    @Query("SELECT * FROM books ORDER BY id DESC")
    fun getAll(): List<Book>

    @Query("SELECT * FROM books WHERE id = :idBook")
    fun getById(idBook: Int): Book

    @Query("SELECT * FROM books WHERE theLoaiId = :theLoaiId")
    fun getByTheLoai(theLoaiId: Int): List<Book>

    // ✅ JOIN Book + TheLoai
    @Transaction
    @Query("SELECT * FROM books ORDER BY id DESC")
    fun getAllWithTheLoai(): List<BookWithTheLoai>

    // ✅ JOIN + lọc theo thể loại
    @Transaction
    @Query("SELECT * FROM books WHERE theLoaiId = :theLoaiId")
    fun getByTheLoaiWithTheLoai(theLoaiId: Int): List<BookWithTheLoai>

    @Transaction
    @Query("SELECT * FROM books WHERE tenSach LIKE '%' || :keyword || '%'")
    fun searchByNameWithTheLoai(keyword: String): List<BookWithTheLoai>

    @Transaction
    @Query("SELECT * FROM books WHERE tacGia LIKE '%' || :keyword || '%'")
    fun searchByAuthorWithTheLoai(keyword: String): List<BookWithTheLoai>


    @Query("SELECT COUNT(*) FROM books WHERE theLoaiId = :theLoaiId")
    fun countByTheLoai(theLoaiId: Int): Int


    @androidx.room.Transaction
    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    fun getByIdWithTheLoai(bookId: Int): BookWithTheLoai?

    //Đếm số sách cho thống kê
    @Query("SELECT COUNT(*) FROM books")
    fun countAllBooks(): Int

    @Insert
    fun insertAll(list: List<Book>): List<Long>

}

