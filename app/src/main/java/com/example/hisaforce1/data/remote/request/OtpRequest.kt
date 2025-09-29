package com.example.hisaforce1.data.remote.request

data class OtpRequest(
    val hp: String = "",
    val phone: OtpRequestPhone = OtpRequestPhone()
)

data class OtpRequestPhone(
    var device_id: String = "",
    var device_model: String = "",
    var device_user: String = "",
    var device_product: String = "",
    var device_hardware: String = "",
    var device_brand: String = "",
    var device_release: String = "",
    var device_sdk: String = "",
    var device_email: String = ""
)