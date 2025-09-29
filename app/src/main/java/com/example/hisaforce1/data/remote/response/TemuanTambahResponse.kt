package com.example.hisaforce1.data.remote.response

data class TemuanTambahResponse(
    val status: String = "",
    val message: ArrayList<TemuanTambahResponseMessage> = ArrayList()
)

data class TemuanTambahResponseMessage(
    val title: String = "",
    val description: String = ""
)