package com.example.hisaforce1.data.remote.response

data class WorldTimeResponse(
    val utc_offset: String = "",
    val timezone: String = "",
    val datetime: String = "",
    val utc_datetime: String = "",
    val abbreviation: String = "",
    val unixtime: String = ""
)