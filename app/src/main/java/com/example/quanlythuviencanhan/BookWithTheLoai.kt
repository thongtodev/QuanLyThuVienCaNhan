package com.example.quanlythuviencanhan

import androidx.room.Embedded
import androidx.room.Relation

data class BookWithTheLoai(
    @Embedded
    val book: Book,

    @Relation(
        parentColumn = "theLoaiId",
        entityColumn = "id"
    )
    val theLoai: TheLoai?
)
