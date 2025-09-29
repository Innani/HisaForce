package com.example.hisaforce1.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class KunjunganEntity(

    @PrimaryKey
    var id: Int = 0,

    @ColumnInfo
    var gerai: String = "",

    @ColumnInfo
    var tanggal: String = "",

    @ColumnInfo
    var waktu: String = "",

    @ColumnInfo
    var status: String = "",

    @ColumnInfo
    var isIsi: Boolean = false

)