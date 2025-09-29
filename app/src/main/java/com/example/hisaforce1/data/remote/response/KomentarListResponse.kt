package com.example.hisaforce1.data.remote.response

data class KomentarListResponse(
    val status: String = "",
    val message: ArrayList<TemuanDetail> = ArrayList()
)

data class TemuanDetail(
    val id: String = "",
    val foto: String = "",
    val pengguna: String = "",
    val keterangan: String = "",
    val tanggal: String = "",
    val jam: String = "",
    val gerai: String = "",
    val status: String = "",
    val komentar: ArrayList<KomentarListKomentar> = ArrayList()
)

data class KomentarListKomentar(
    val id: String = "",
    val foto: String = "",
    val pengguna: String = "",
    val keterangan: String = "",
    val tanggal: String = "",
    val jam: String = ""
)
