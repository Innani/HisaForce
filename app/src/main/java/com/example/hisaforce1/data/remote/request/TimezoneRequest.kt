package com.example.hisaforce1.data.remote.request

data class TimezoneRequest(
    val data: TimezoneData = TimezoneData()
)

data class TimezoneData(
    val tz: String = ""
)