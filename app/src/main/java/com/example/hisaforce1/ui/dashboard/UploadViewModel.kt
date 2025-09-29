package com.example.hisaforce1.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.example.hisaforce1.data.OtpRepository
import com.example.hisaforce1.data.remote.request.TaskUploadRequest
import com.example.hisaforce1.data.remote.response.TaskUploadResponse
import com.example.hisaforce1.vo.Resource

class UploadViewModel constructor(private val otpRepository: OtpRepository) : ViewModel() {

    // req upload
    private val _uploadReq = MutableLiveData<TaskUploadRequest>()
    val uploadReq: LiveData<TaskUploadRequest>
        get() = _uploadReq

    private val _token = MutableLiveData<String>()
    val token: LiveData<String>
        get() = _token

    val upload: LiveData<Resource<TaskUploadResponse>>
        get() = uploadReq.switchMap { mUploadReq ->
            token.switchMap { mToken ->
                otpRepository.uploadTask(mUploadReq, mToken)
            }
        }

    fun setUploadReq(uploadRequest: TaskUploadRequest) {
        _uploadReq.value = uploadRequest
    }

    fun setToken(token: String) {
        _token.value = token
    }

}