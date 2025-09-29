package com.example.hisaforce1.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class GeraiEntity(

    @PrimaryKey
    var kodeQr: String = "",

    @ColumnInfo
    var nama: String = "",

    @ColumnInfo
    var kategori: String = "",

    @ColumnInfo
    var lat: Double = 0.0,

    @ColumnInfo
    var lon: Double = 0.0
)