package com.example.hisaforce1.ui.scanner

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.example.hisaforce1.data.OtpRepository
import com.example.hisaforce1.data.remote.request.CdnRequest
import com.example.hisaforce1.data.remote.request.TimezoneRequest
import com.example.hisaforce1.data.remote.response.CdnResponse
import com.example.hisaforce1.data.remote.response.SessionResponse
import com.example.hisaforce1.data.remote.response.TimezoneResponse
import com.example.hisaforce1.vo.Resource

class TimezoneViewModel constructor(private val otpRepository: OtpRepository) : ViewModel() {

    private val _token = MutableLiveData<String>()
    val token: LiveData<String>
        get() = _token

    private val _reqTimezone = MutableLiveData<TimezoneRequest>()
    val reqTimezone: LiveData<TimezoneRequest>
        get() = _reqTimezone

    fun setToken(token: String) {
        _token.value = token
    }

    val timezone: LiveData<Resource<TimezoneResponse>>
        get() = reqTimezone.switchMap { mReq ->
            token.switchMap { mToken ->
                otpRepository.getTimezone(mReq, mToken)
            }
        }

    fun setReqTimezone(timezoneRequest: TimezoneRequest) {
        _reqTimezone.value = timezoneRequest
    }

}