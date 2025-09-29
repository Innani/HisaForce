package com.example.hisaforce1.data.remote.request

data class TaskUploadRequest(
    val data: TaskUploadData = TaskUploadData()
)

data class TaskUploadData(
    val checkin: ArrayList<TaskUploadCheckin> = ArrayList(),
    val task: ArrayList<TaskUploadTask> = ArrayList(),
    val time_change: ArrayList<TaskUploadTimeChange> = ArrayList(),
    val fake_gps: ArrayList<TaskUploadFakeGps> = ArrayList(),
    val phone: TaskUploadPhone = TaskUploadPhone()
)

data class TaskUploadPhone(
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

data class TaskUploadCheckin(
    var id: String = "",
    val qrcode: String = "",
    val tanggal: String = "",
    val jam: String = "",
    val lat: String = "",
    val lng: String = ""
)

data class TaskUploadTimeChange(
    val tanggal: String = "",
    val jam: String = ""
)

data class TaskUploadFakeGps(
    val tanggal: String = "",
    val jam: String = "",
    val lat: String = "",
    val lng: String = ""
)

data class TaskUploadTask(
    val id: String = "",
    val checkin_id: String = "",
    val task_id: String = "",
    val tanggal: String = "",
    val jam: String = "",
    val lat: String = "",
    val lng: String = "",
    var jawaban: String = "",
    var foto: String = ""
)

data class TaskUploadJawaban(
    val tanggal: String = "",
    val catatan: String = ""
)