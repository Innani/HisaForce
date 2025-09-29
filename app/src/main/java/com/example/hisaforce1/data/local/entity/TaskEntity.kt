package com.example.hisaforce1.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class TaskEntity(

    @PrimaryKey
    var id: Int = 0,

    @ColumnInfo
    var kategoriId: Int = 0,

    @ColumnInfo
    var perintah: String = "",

    @ColumnInfo
    var pilihan: String = "",

    @ColumnInfo
    var tipe: String = "",

    @ColumnInfo
    var nomorUrut: Int = 0,

    @ColumnInfo
    var isTanggal: Boolean = false,

    @ColumnInfo
    var isFoto: Boolean = false,

    @ColumnInfo
    var jawaban: String = "",

    @ColumnInfo
    var foto: String = "",

    @ColumnInfo
    var foto_cloud: String = "",

    @ColumnInfo
    var tanggal: String = "",

    @ColumnInfo
    var jam: String = "",

    @ColumnInfo
    var lat: String = "",

    @ColumnInfo
    var lon: String = "",

    @ColumnInfo
    var status: String = "Belum dikirim"
)