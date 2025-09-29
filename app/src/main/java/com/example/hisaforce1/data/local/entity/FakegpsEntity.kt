package com.example.hisaforce1.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class FakegpsEntity(

    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,

    @ColumnInfo
    var tanggal: String = "",

    @ColumnInfo
    var jam: String = "",

    @ColumnInfo
    var lat: String = "",

    @ColumnInfo
    var lon: String = ""
)