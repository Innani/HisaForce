package com.example.hisaforce1.data.remote.response

data class CdnResponse(
    val status: String = "",
    val message: ArrayList<CdnMessage> = ArrayList()
)

data class CdnMessage(
    val cloudinary: CdnCloudinary = CdnCloudinary()
)

data class CdnCloudinary(
    val cloud_name: String = "",
    val api_key: String = "",
    val api_secret: String = ""
)