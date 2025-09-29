package com.example.hisaforce1.data.remote.request

data class TemuanKomentarRequest(
    val data: TemuanKomentarData = TemuanKomentarData()
)

data class TemuanKomentarData (
    var id: String = "",
    var foto: String = "",
    var komentar: String = "",
    var tanggal: String = "",
    var jam: String = "",
    var gerai: String = "",
    var phone: TemuanKomentarPhone = TemuanKomentarPhone(),
)

data class TemuanKomentarPhone(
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