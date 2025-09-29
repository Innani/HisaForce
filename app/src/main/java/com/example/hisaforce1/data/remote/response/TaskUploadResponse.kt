package com.example.hisaforce1.data.remote.response

data class TaskUploadResponse(
    val status: String = "",
    val message: ArrayList<TaskUploadMessage> = ArrayList()
)

data class TaskUploadMessage(
    val title: String = "",
    val description: String = ""
)
