package com.example.hisaforce1.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class KategoriEntity(

    @PrimaryKey
    var id: Int = 0,

    @ColumnInfo
    var kodeQr: String = "",

    @ColumnInfo
    var kategori: String = "",

    @ColumnInfo
    var no_urut: Int = 0,

    @ColumnInfo
    var isIsi: Boolean = false
)