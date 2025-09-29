package com.example.hisaforce1.data.remote

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonSyntaxException
import com.example.hisaforce1.data.remote.request.*
import com.example.hisaforce1.data.remote.response.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.IOException

class RemoteDataSource (private val remoteDataHelper: RemoteDataHelper) {

    companion object {
        @Volatile
        private var instance: RemoteDataSource? = null

        fun getInstance(helper: RemoteDataHelper): RemoteDataSource =
            instance ?: synchronized(this) {
                instance ?: RemoteDataSource(helper)
            }
    }

    private val viewModelJob = SupervisorJob()
    private val viewModelScope = CoroutineScope(viewModelJob + Dispatchers.Main)

    fun postOtp(authRequest: OtpRequest): LiveData<ApiResponse<OtpResponse>> {
        val result = MutableLiveData<ApiResponse<OtpResponse>>()
        viewModelScope.launch {
            try {
                result.value = ApiResponse.success(remoteDataHelper.postOtp(authRequest))
            } catch (networkError: IOException) {
                result.value = ApiResponse.error("Network Error", OtpResponse())
            } catch (jsonError: JsonSyntaxException) {
                result.value = ApiResponse.error("Response Error", OtpResponse())
            } catch (e: Exception) {
                result.value = ApiResponse.error("Response Error", OtpResponse())
            }
        }
        return result
    }

    fun postValidasi(authRequest: ValidasiRequest): LiveData<ApiResponse<ValidasiResponse>> {
        val result = MutableLiveData<ApiResponse<ValidasiResponse>>()
        viewModelScope.launch {
            try {
                result.value = ApiResponse.success(remoteDataHelper.postValidasi(authRequest))
            } catch (networkError: IOException) {
                result.value = ApiResponse.error("Network Error", ValidasiResponse())
            } catch (jsonError: JsonSyntaxException) {
                result.value = ApiResponse.error("Response Error", ValidasiResponse())
            } catch (e: Exception) {
                result.value = ApiResponse.error("Response Error", ValidasiResponse())
            }
        }
        return result
    }

    fun postCdn(token: String, cdnRequest: CdnRequest): LiveData<ApiResponse<CdnResponse>> {
        val result = MutableLiveData<ApiResponse<CdnResponse>>()
        viewModelScope.launch {
            try {
                result.value = ApiResponse.success(remoteDataHelper.postCdn(token, cdnRequest))
            } catch (networkError: IOException) {
                result.value = ApiResponse.error("Network Error", CdnResponse())
            } catch (jsonError: JsonSyntaxException) {
                result.value = ApiResponse.error("Response Error", CdnResponse())
            } catch (e: Exception) {
                result.value = ApiResponse.error("Response Error", CdnResponse())
            }
        }
        return result
    }

    fun postUpload(token: String, taskUploadRequest: TaskUploadRequest): LiveData<ApiResponse<TaskUploadResponse>> {
        val result = MutableLiveData<ApiResponse<TaskUploadResponse>>()
        viewModelScope.launch {
            try {
                result.value = ApiResponse.success(remoteDataHelper.postUpload(taskUploadRequest, token))
            } catch (networkError: IOException) {
                result.value = ApiResponse.error("Network Error", TaskUploadResponse())
            } catch (jsonError: JsonSyntaxException) {
                result.value = ApiResponse.error("Response Error", TaskUploadResponse())
            } catch (e: Exception) {
                result.value = ApiResponse.error("Response Error", TaskUploadResponse())
            }
        }
        return result
    }

    fun postTimezone(token: String, timezoneRequest: TimezoneRequest): LiveData<ApiResponse<TimezoneResponse>> {
        val result = MutableLiveData<ApiResponse<TimezoneResponse>>()
        viewModelScope.launch {
            try {
                result.value = ApiResponse.success(remoteDataHelper.postTimezone(timezoneRequest, token))
            } catch (networkError: IOException) {
                result.value = ApiResponse.error("Network Error", TimezoneResponse())
            } catch (jsonError: JsonSyntaxException) {
                result.value = ApiResponse.error("Response Error", TimezoneResponse())
            } catch (e: Exception) {
                result.value = ApiResponse.error("Response Error", TimezoneResponse())
            }
        }
        return result
    }

    fun postSession(token: String): LiveData<ApiResponse<SessionResponse>> {
        val result = MutableLiveData<ApiResponse<SessionResponse>>()
        viewModelScope.launch {
            try {
                result.value = ApiResponse.success(remoteDataHelper.postSession(token))
            } catch (networkError: IOException) {
                result.value = ApiResponse.error("Network Error", SessionResponse())
            } catch (jsonError: JsonSyntaxException) {
                result.value = ApiResponse.error("Response Error", SessionResponse())
            } catch (e: Exception) {
                result.value = ApiResponse.error("Response Error", SessionResponse())
            }
        }
        return result
    }

    fun getTemuanList(token: String): LiveData<ApiResponse<TemuanListResponse>> {
        val result = MutableLiveData<ApiResponse<TemuanListResponse>>()
        viewModelScope.launch {
            try {
                result.value = ApiResponse.success(remoteDataHelper.getTemuanList(token))
            } catch (networkError: IOException) {
                result.value = ApiResponse.error("Network Error", TemuanListResponse())
            } catch (jsonError: JsonSyntaxException) {
                result.value = ApiResponse.error("Response Error", TemuanListResponse())
            } catch (e: Exception) {
                result.value = ApiResponse.error("Response Error", TemuanListResponse())
            }
        }
        return result
    }

    fun postTemuanTambah(
        token: String,
        temuanTambahRequest: TemuanTambahRequest
    ): LiveData<ApiResponse<TemuanTambahResponse>> {
        val result = MutableLiveData<ApiResponse<TemuanTambahResponse>>()
        viewModelScope.launch {
            try {
                result.value = ApiResponse.success(
                    remoteDataHelper.postTemuanTambah(
                        token,
                        temuanTambahRequest
                    )
                )
            } catch (networkError: IOException) {
                result.value = ApiResponse.error("Network Error", TemuanTambahResponse())
            } catch (jsonError: JsonSyntaxException) {
                result.value = ApiResponse.error("Response Error", TemuanTambahResponse())
            } catch (e: Exception) {
                result.value = ApiResponse.error("Response Error", TemuanTambahResponse())
            }
        }
        return result
    }

    fun postTemuanKomentar(
        token: String,
        temuanKomentarRequest: TemuanKomentarRequest
    ): LiveData<ApiResponse<TemuanKomentarResponse>> {
        val result = MutableLiveData<ApiResponse<TemuanKomentarResponse>>()
        viewModelScope.launch {
            try {
                result.value = ApiResponse.success(
                    remoteDataHelper.postTemuanKomentar(
                        token,
                        temuanKomentarRequest
                    )
                )
            } catch (networkError: IOException) {
                result.value = ApiResponse.error("Network Error", TemuanKomentarResponse())
            } catch (jsonError: JsonSyntaxException) {
                result.value = ApiResponse.error("Response Error", TemuanKomentarResponse())
            } catch (e: Exception) {
                result.value = ApiResponse.error("Response Error", TemuanKomentarResponse())
            }
        }
        return result
    }

}