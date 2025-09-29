package com.example.hisaforce1.data.remote

import android.content.SyncRequest
import android.util.Log
import com.example.hisaforce1.data.remote.request.*
import com.example.hisaforce1.data.remote.response.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import retrofit2.await


class RemoteDataHelper {

    suspend fun postOtp(authRequest: OtpRequest): OtpResponse {
        return withContext(Dispatchers.IO) {
            val response = ApiNetworkReal.service.postOtpAsync(authRequest).await()
            response
        }
    }

    suspend fun postValidasi(authRequest: ValidasiRequest): ValidasiResponse {
        return withContext(Dispatchers.IO) {
            val response = ApiNetworkReal.service.postValidateAsync(authRequest).await()
            response
        }
    }

    suspend fun postCdn(token: String, cdnRequest: CdnRequest): CdnResponse {
        return withContext(Dispatchers.IO) {
            val response = ApiNetworkReal.service.postCdnAsync(token, cdnRequest).await()
            response
        }
    }

    suspend fun postUpload(taskUploadRequest: TaskUploadRequest, token: String): TaskUploadResponse {
        return withContext(Dispatchers.IO) {
            val response = ApiNetworkReal.service.postUploadAsync(token, taskUploadRequest).await()
            response
        }
    }

    suspend fun postTimezone(timezoneRequest: TimezoneRequest, token: String): TimezoneResponse {
        return withContext(Dispatchers.IO) {
            val response = ApiNetworkReal.service.postTimezoneAsync(token, timezoneRequest).await()
            response
        }
    }

    suspend fun postSession(token: String): SessionResponse {
        return withContext(Dispatchers.IO) {
            val response = ApiNetworkReal.service.postSession(token).await()
            response
        }
    }

    suspend fun getTemuanList(token: String): TemuanListResponse {
        return withContext(Dispatchers.IO) {
            val response = ApiNetworkReal.service.getTemuanList(token).await()
            response
        }
    }

    suspend fun postTemuanTambah(token: String, temuanTambahRequest: TemuanTambahRequest): TemuanTambahResponse {
        return withContext(Dispatchers.IO) {
            val response = ApiNetworkReal.service.postTemuanTambah(token, temuanTambahRequest).await()
            response
        }
    }

    suspend fun postTemuanKomentar(token: String, temuanKomentarRequest: TemuanKomentarRequest): TemuanKomentarResponse {
        return withContext(Dispatchers.IO) {
            val response = ApiNetworkReal.service.postTemuanKomentar(token, temuanKomentarRequest).await()
            response
        }
    }

}