package com.example.hisaforce1.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.hisaforce1.data.OtpRepository
import com.example.hisaforce1.di.Injection
import com.example.hisaforce1.ui.dashboard.SessionViewModel
import com.example.hisaforce1.ui.dashboard.TemuanListViewModel
import com.example.hisaforce1.ui.dashboard.UploadViewModel
import com.example.hisaforce1.ui.login.LoginViewModel
import com.example.hisaforce1.ui.otp.OtpViewModel
import com.example.hisaforce1.ui.scanner.TimezoneViewModel

class OtpViewModelFactory private constructor(private val otpRepository: OtpRepository) :
    ViewModelProvider.NewInstanceFactory() {

    companion object {
        @Volatile
        private var instance: OtpViewModelFactory? = null

        fun getInstance(context: Context): OtpViewModelFactory =
            instance ?: synchronized(this) {
                instance ?: OtpViewModelFactory(Injection.provideRepository())
            }
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                return LoginViewModel(
                    otpRepository
                ) as T
            }
            modelClass.isAssignableFrom(OtpViewModel::class.java) -> {
                return OtpViewModel(
                    otpRepository
                ) as T
            }
            modelClass.isAssignableFrom(UploadViewModel::class.java) -> {
                return UploadViewModel(
                    otpRepository
                ) as T
            }
            modelClass.isAssignableFrom(SessionViewModel::class.java) -> {
                return SessionViewModel(
                    otpRepository
                ) as T
            }
            modelClass.isAssignableFrom(TimezoneViewModel::class.java) -> {
                return TimezoneViewModel(
                    otpRepository
                ) as T
            }
            modelClass.isAssignableFrom(TemuanListViewModel::class.java) -> {
                return TemuanListViewModel(
                    otpRepository
                ) as T
            }
            else -> throw Throwable("Unknown ViewModel class: " + modelClass.name)
        }

    }
}