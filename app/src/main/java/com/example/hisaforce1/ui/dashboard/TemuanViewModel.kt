package com.example.hisaforce1.ui.dashboard

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.TemuanEntity
import com.example.hisaforce1.data.remote.response.CdnResponse
import com.example.hisaforce1.data.remote.response.TemuanListResponse
import com.example.hisaforce1.vo.Resource

class TemuanViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getAllTemuan(): LiveData<PagedList<TemuanEntity>> =
        LivePagedListBuilder(mAppRepository.getAllTemuan(), 1000).build()

    fun insert(temuanEntity: TemuanEntity) {
        mAppRepository.insertTemuan(temuanEntity)
    }

    fun deleteAll() {
        mAppRepository.deleteAllTemuan()
    }

}