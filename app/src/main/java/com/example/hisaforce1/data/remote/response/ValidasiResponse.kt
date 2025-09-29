package com.example.hisaforce1.data.remote.response

data class ValidasiResponse(
    val status: String = "",
    val message: ArrayList<ValidationMessage> = ArrayList()
)

data class ValidationMessage(
    val msg: String = "",
    val cloudinary: ValidationCloud = ValidationCloud(),
    val app: App = App(),
    val token: String = "",
    val timezone: String = "",
    val toleransi_menit: String = "",
    val gerai: ArrayList<Gerai> = ArrayList(),
    val kategori: ArrayList<Kategori> = ArrayList(),
    val task: ArrayList<Task> = ArrayList(),
    val limit: ValidationLimit = ValidationLimit(),
    val all_completed: Boolean = false
)

data class ValidationLimit(
    val max_checkin: Int = 0
)

data class ValidationCloud(
    val cloud_name: String = "",
    val api_key: String = "",
    val api_secret: String = ""
)

data class Gerai(
    val qrcode: String = "",
    val nama: String = "",
    val lat: String = "",
    val lng: String = "",
    val kategori: ArrayList<KategoriGerai> = ArrayList()
)

data class App(
    val versi: Int = 0,
    val link: String = "",
    val menu: Menu = Menu()
)

data class Menu(
    val kunjungan: Boolean = true,
    val temuan: Boolean = false
)

data class Kategori(
    val id: String = "",
    val kategori: String = "",
    val no_urut: Int = 0
)

data class KategoriGerai(
    val id: String = "",
    val nama: String = "",
    val no_urut: Int = 0
)

data class Task(
    val id: String = "",
    val kategori_id: String = "",
    val perintah: String = "",
    val pilihan: ArrayList<String> = ArrayList(),
    val tanggal: String = "",
    val foto: String = "",
    val tipe: String = "",
    val nomor_urut: String = ""
)