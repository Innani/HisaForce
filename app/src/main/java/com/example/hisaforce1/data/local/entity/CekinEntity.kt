package com.example.hisaforce1.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class CekinEntity(

    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,

    @ColumnInfo
    var kodeQr: String = "",

    @ColumnInfo
    var gerai: String = "",

    @ColumnInfo
    var tanggal: String = "",

    @ColumnInfo
    var jam: String = "",

    @ColumnInfo
    var lat: String = "",

    @ColumnInfo
    var lon: String = "",

    @ColumnInfo
    var status: String = "",

    @ColumnInfo
    var isIsi: Boolean = false
)