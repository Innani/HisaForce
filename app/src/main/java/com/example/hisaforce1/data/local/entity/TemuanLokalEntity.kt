package com.example.hisaforce1.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class TemuanLokalEntity(

    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,

    @ColumnInfo
    var gerai: String = "",

    @ColumnInfo
    var qrcode: String = "",

    @ColumnInfo
    var tanggal: String = "",

    @ColumnInfo
    var waktu: String = "",

    @ColumnInfo
    var foto: String = "",

    @ColumnInfo
    var keterangan: String = "",

    @ColumnInfo
    var status: String = "",

    @ColumnInfo
    var pengguna: String = "",

    @ColumnInfo
    var komentar: Int = 0

)