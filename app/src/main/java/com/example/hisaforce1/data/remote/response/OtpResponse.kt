package com.example.hisaforce1.data.remote.response

data class OtpResponse(
    val status: String = "",
    val message: ArrayList<OtpMessage> = ArrayList()
)

data class OtpMessage(
    val msg: String = ""
)