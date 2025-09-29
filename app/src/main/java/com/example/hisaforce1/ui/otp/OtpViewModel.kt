package com.example.hisaforce1.ui.otp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.paging.PagedList
import com.example.hisaforce1.data.OtpRepository
import com.example.hisaforce1.data.remote.request.OtpRequest
import com.example.hisaforce1.data.remote.request.ValidasiRequest
import com.example.hisaforce1.data.remote.response.OtpResponse
import com.example.hisaforce1.data.remote.response.ValidasiResponse
import com.example.hisaforce1.vo.Resource

class OtpViewModel constructor(private val otpRepository: OtpRepository) : ViewModel() {

    // req validasi
    private val _validasiReq = MutableLiveData<ValidasiRequest>()
    val validasiReq: LiveData<ValidasiRequest>
        get() = _validasiReq

    val validasi: LiveData<Resource<ValidasiResponse>>
        get() = validasiReq.switchMap { mValidasiReq ->
            otpRepository.getValidasi(mValidasiReq)
        }

    fun setValidasiReq(validasiRequest: ValidasiRequest) {
        _validasiReq.value = validasiRequest
    }

}