package com.example.hisaforce1.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import com.example.hisaforce1.data.remote.RemoteDataSource
import com.example.hisaforce1.data.remote.StatusResponse
import com.example.hisaforce1.data.remote.request.*
import com.example.hisaforce1.data.remote.response.*
import com.example.hisaforce1.vo.Resource

class OtpRepository (
    private val remoteDataSource: RemoteDataSource
) : AppDataSource {

    companion object {
        @Volatile
        private var instance: OtpRepository? = null

        fun getInstance(remoteData: RemoteDataSource): OtpRepository =
            instance ?: synchronized(this) {
                instance ?: OtpRepository(remoteData)
            }
    }

    override fun getOtp(otpRequest: OtpRequest): LiveData<Resource<OtpResponse>> {
        val result = MediatorLiveData<Resource<OtpResponse>>()

        val apiResponse = remoteDataSource.postOtp(otpRequest)

        result.addSource(apiResponse) { response ->
            result.removeSource(apiResponse)
            when (response.status) {
                StatusResponse.SUCCESS -> {
                    result.value = Resource.success(response.body)
                }
                StatusResponse.EMPTY -> {
                    result.value = Resource.success(OtpResponse())
                }
                StatusResponse.ERROR -> {
                    result.value = Resource.error(response.message, OtpResponse())
                }
            }
        }

        return result
    }

    override fun getValidasi(validasiRequest: ValidasiRequest): LiveData<Resource<ValidasiResponse>> {
        val result = MediatorLiveData<Resource<ValidasiResponse>>()

        val apiResponse = remoteDataSource.postValidasi(validasiRequest)

        result.addSource(apiResponse) { response ->
            result.removeSource(apiResponse)
            when (response.status) {
                StatusResponse.SUCCESS -> {
                    result.value = Resource.success(response.body)
                }
                StatusResponse.EMPTY -> {
                    result.value = Resource.success(ValidasiResponse())
                }
                StatusResponse.ERROR -> {
                    result.value = Resource.error(response.message, ValidasiResponse())
                }
            }
        }

        return result
    }

    override fun getCdn(token: String, cdnRequest: CdnRequest): LiveData<Resource<CdnResponse>> {
        val result = MediatorLiveData<Resource<CdnResponse>>()

        val apiResponse = remoteDataSource.postCdn(token, cdnRequest)

        result.addSource(apiResponse) { response ->
            result.removeSource(apiResponse)
            when (response.status) {
                StatusResponse.SUCCESS -> {
                    result.value = Resource.success(response.body)
                }
                StatusResponse.EMPTY -> {
                    result.value = Resource.success(CdnResponse())
                }
                StatusResponse.ERROR -> {
                    result.value = Resource.error(response.message, CdnResponse())
                }
            }
        }

        return result
    }

    override fun uploadTask(taskUploadRequest: TaskUploadRequest, token: String): LiveData<Resource<TaskUploadResponse>> {
        val result = MediatorLiveData<Resource<TaskUploadResponse>>()

        val apiResponse = remoteDataSource.postUpload(token, taskUploadRequest)

        result.addSource(apiResponse) { response ->
            result.removeSource(apiResponse)
            when (response.status) {
                StatusResponse.SUCCESS -> {
                    result.value = Resource.success(response.body)
                }
                StatusResponse.EMPTY -> {
                    result.value = Resource.success(TaskUploadResponse())
                }
                StatusResponse.ERROR -> {
                    result.value = Resource.error(response.message, TaskUploadResponse())
                }
            }
        }

        return result
    }

    override fun getTimezone(timezoneRequest: TimezoneRequest, token: String): LiveData<Resource<TimezoneResponse>> {
        val result = MediatorLiveData<Resource<TimezoneResponse>>()

        val apiResponse = remoteDataSource.postTimezone(token, timezoneRequest)

        result.addSource(apiResponse) { response ->
            result.removeSource(apiResponse)
            when (response.status) {
                StatusResponse.SUCCESS -> {
                    result.value = Resource.success(response.body)
                }
                StatusResponse.EMPTY -> {
                    result.value = Resource.success(TimezoneResponse())
                }
                StatusResponse.ERROR -> {
                    result.value = Resource.error(response.message, TimezoneResponse())
                }
            }
        }

        return result
    }

    override fun getSession(token: String): LiveData<Resource<SessionResponse>> {
        val result = MediatorLiveData<Resource<SessionResponse>>()

        val apiResponse = remoteDataSource.postSession(token)

        result.addSource(apiResponse) { response ->
            result.removeSource(apiResponse)
            when (response.status) {
                StatusResponse.SUCCESS -> {
                    result.value = Resource.success(response.body)
                }
                StatusResponse.EMPTY -> {
                    result.value = Resource.success(SessionResponse())
                }
                StatusResponse.ERROR -> {
                    result.value = Resource.error(response.message, SessionResponse())
                }
            }
        }

        return result
    }

    override fun getTemuanList(token: String): LiveData<Resource<TemuanListResponse>> {
        val result = MediatorLiveData<Resource<TemuanListResponse>>()

        val apiResponse = remoteDataSource.getTemuanList(token)

        result.addSource(apiResponse) { response ->
            result.removeSource(apiResponse)
            when (response.status) {
                StatusResponse.SUCCESS -> {
                    result.value = Resource.success(response.body)
                }
                StatusResponse.EMPTY -> {
                    result.value = Resource.success(TemuanListResponse())
                }
                StatusResponse.ERROR -> {
                    result.value = Resource.error(response.message, TemuanListResponse())
                }
            }
        }

        return result
    }

}