package com.example.hisaforce1.data.remote.request

data class TemuanTambahRequest(
    val data: TemuanTambahData = TemuanTambahData()
)

data class TemuanTambahData(
    var foto: String = "",
    var keterangan: String = "",
    var tanggal: String = "",
    var jam: String = "",
    var gerai: String = "",
    var qrcode: String = "",
    var phone: TemuanTambahPhone = TemuanTambahPhone()
)

data class TemuanTambahPhone(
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