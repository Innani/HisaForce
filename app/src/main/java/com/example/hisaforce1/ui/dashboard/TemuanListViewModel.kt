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
import com.example.hisaforce1.data.remote.response.TemuanListResponse
import com.example.hisaforce1.vo.Resource

class TemuanListViewModel constructor(private val otpRepository: OtpRepository) : ViewModel() {

    private val _token = MutableLiveData<String>()
    val token: LiveData<String>
        get() = _token


    val temuanList: LiveData<Resource<TemuanListResponse>>
        get() = token.switchMap { mToken ->
            otpRepository.getTemuanList(mToken)
        }

    fun setToken(token: String) {
        _token.value = token
    }

}