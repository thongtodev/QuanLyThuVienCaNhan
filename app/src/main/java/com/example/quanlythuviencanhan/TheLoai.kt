package com.example.quanlythuviencanhan

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "theloai")
data class TheLoai(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val tenTheLoai: String
)
