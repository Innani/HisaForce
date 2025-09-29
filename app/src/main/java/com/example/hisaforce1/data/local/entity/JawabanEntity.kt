package com.example.hisaforce1.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(indices = arrayOf(Index(value = arrayOf("cekinId", "taskId"),
    unique = true)))
data class JawabanEntity(

    @PrimaryKey(autoGenerate = true)
    var id: Int = 0,

    @ColumnInfo
    var cekinId: Int = 0,

    @ColumnInfo
    var taskId: Int = 0,

    @ColumnInfo
    var tanggal: String = "",

    @ColumnInfo
    var jam: String = "",

    @ColumnInfo
    var foto: String = "",

    @ColumnInfo
    var foto_cloud: String = "",

    @ColumnInfo
    var perintah: String = "",

    @ColumnInfo
    var pilihan: String = "",

    @ColumnInfo
    var jawaban: String = "",

    @ColumnInfo
    var tipe: String = "",

    @ColumnInfo
    var isTanggal: Boolean = false,

    @ColumnInfo
    var isFoto: Boolean = false,

    @ColumnInfo
    var lat: String = "",

    @ColumnInfo
    var lon: String = "",

    @ColumnInfo
    var catam: String = "",

    @ColumnInfo
    var status: String = "Belum dikirim"
)