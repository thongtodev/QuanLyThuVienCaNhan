package com.example.quanlythuviencanhan

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Relation

data class BookWithTheLoaiUserStatus(
    @Embedded val book: Book,

    @Relation(
        parentColumn = "theLoaiId",
        entityColumn = "id"
    )
    val theLoai: TheLoai?,

    @ColumnInfo(name = "userTrangThaiDoc") val userTrangThaiDoc: Int,
    @ColumnInfo(name = "userNgayHoanThanh") val userNgayHoanThanh: Long?
)
