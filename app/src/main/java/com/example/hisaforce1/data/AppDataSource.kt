package com.example.hisaforce1.data

import androidx.lifecycle.LiveData
import com.example.hisaforce1.data.remote.request.*
import com.example.hisaforce1.data.remote.response.*
import com.example.hisaforce1.vo.Resource

interface AppDataSource {

    fun getOtp(otpRequest: OtpRequest): LiveData<Resource<OtpResponse>>
    fun getValidasi(validasiRequest: ValidasiRequest): LiveData<Resource<ValidasiResponse>>
    fun getCdn(token: String, cdnRequest: CdnRequest): LiveData<Resource<CdnResponse>>
    fun uploadTask(
        taskUploadRequest: TaskUploadRequest,
        token: String
    ): LiveData<Resource<TaskUploadResponse>>

    fun getSession(token: String): LiveData<Resource<SessionResponse>>
    fun getTimezone(timezoneRequest: TimezoneRequest, token: String): LiveData<Resource<TimezoneResponse>>
    fun getTemuanList(token: String): LiveData<Resource<TemuanListResponse>>
//    fun postTemuanTambah(
//        token: String,
//        temuanTambahRequest: TemuanTambahRequest
//    ): LiveData<Resource<TemuanTambahResponse>>
//
//    fun postTemuanKomentar(
//        token: String,
//        temuanKomentarRequest: TemuanKomentarRequest
//    ): LiveData<Resource<TemuanKomentarResponse>>

}