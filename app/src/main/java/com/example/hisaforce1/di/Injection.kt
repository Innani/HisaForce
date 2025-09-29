package com.example.hisaforce1.di

import android.content.Context
import com.example.hisaforce1.data.OtpRepository
import com.example.hisaforce1.data.remote.RemoteDataHelper
import com.example.hisaforce1.data.remote.RemoteDataSource

object Injection {

    fun provideRepository(): OtpRepository {
        val remoteDataSource = RemoteDataSource.getInstance(RemoteDataHelper())

        return OtpRepository.getInstance(remoteDataSource, )
    }

}