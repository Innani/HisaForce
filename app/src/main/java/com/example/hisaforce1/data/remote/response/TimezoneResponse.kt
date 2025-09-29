package com.example.hisaforce1.data.remote.response

data class TimezoneResponse(
    val status: String = "",
    val message: ArrayList<TimezoneMessage> = ArrayList()
)

data class TimezoneMessage(
    val title: String = "",
    val description: String = ""
)