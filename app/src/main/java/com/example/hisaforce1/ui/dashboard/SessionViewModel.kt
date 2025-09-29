package com.example.hisaforce1.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.example.hisaforce1.data.OtpRepository
import com.example.hisaforce1.data.remote.request.CdnRequest
import com.example.hisaforce1.data.remote.response.CdnResponse
import com.example.hisaforce1.data.remote.response.SessionResponse
import com.example.hisaforce1.vo.Resource

class SessionViewModel constructor(private val otpRepository: OtpRepository) : ViewModel() {

    private val _token = MutableLiveData<String>()
    val token: LiveData<String>
        get() = _token

    private val _reqCdn = MutableLiveData<CdnRequest>()
    val reqCdn: LiveData<CdnRequest>
        get() = _reqCdn

    val session: LiveData<Resource<SessionResponse>>
        get() = token.switchMap { mToken ->
            otpRepository.getSession(mToken)
        }

    fun setToken(token: String) {
        _token.value = token
    }

    val cdn: LiveData<Resource<CdnResponse>>
        get() = reqCdn.switchMap { mReq ->
            token.switchMap { mToken ->
                otpRepository.getCdn(mToken, mReq)
            }
        }

    fun setReqCdn(cdnRequest: CdnRequest) {
        _reqCdn.value = cdnRequest
    }

}