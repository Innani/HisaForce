package com.example.hisaforce1.data.remote.response

data class TemuanListResponse(
    val status: String = "",
    val message: ArrayList<TemuanListMessage> = ArrayList()
)

data class TemuanListMessage(
    val id: String = "",
    val foto: String = "",
    val keterangan: String = "",
    val tanggal: String = "",
    val jam: String = "",
    val gerai: String = "",
    val pengguna: String = "",
    val status: String = "",
    val komentar: Int = 0
)
