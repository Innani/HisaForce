package com.example.hisaforce1.data.remote.response

data class TemuanKomentarResponse(
    val status: String = "",
    val message: ArrayList<KomentarTambahResponseMessage> = ArrayList()
)

data class KomentarTambahResponseMessage(
    val title: String = "",
    val description: String = ""
)