package com.example.hisaforce1.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.paging.PagedList
import com.example.hisaforce1.data.OtpRepository
import com.example.hisaforce1.data.remote.request.OtpRequest
import com.example.hisaforce1.data.remote.response.OtpResponse
import com.example.hisaforce1.vo.Resource

class LoginViewModel constructor(private val otpRepository: OtpRepository) : ViewModel() {

    // req otp
    private val _otpReq = MutableLiveData<OtpRequest>()
    val otpReq: LiveData<OtpRequest>
        get() = _otpReq

    val otp: LiveData<Resource<OtpResponse>>
        get() = otpReq.switchMap { mOtpReq ->
            otpRepository.getOtp(mOtpReq)
        }

    fun setOtpReq(otpRequest: OtpRequest) {
        _otpReq.value = otpRequest
    }

}