package com.example.hisaforce1.ui.dashboard

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.TemuanLokalEntity

class TemuanLokalViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getAllTemuanLokal(): LiveData<PagedList<TemuanLokalEntity>> =
        LivePagedListBuilder(mAppRepository.getAllTemuanLokal(), 1000).build()

    fun insert(temuanEntity: TemuanLokalEntity) {
        mAppRepository.insertTemuanLokal(temuanEntity)
    }

    fun deleteAll() {
        mAppRepository.deleteAllTemuanLokal()
    }

    fun updateStatus(id: Int, status: String) {
        mAppRepository.updateStatusTemuanLokal(id, status)
    }

}