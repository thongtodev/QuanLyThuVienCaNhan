package com.example.quanlythuviencanhan

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var tenSach: String,
    var tacGia: String,
    var namXuatBan: Int,
    var moTa: String,
    var theLoaiId: Int,
    var ngayHoanThanh: Long? = null
)
