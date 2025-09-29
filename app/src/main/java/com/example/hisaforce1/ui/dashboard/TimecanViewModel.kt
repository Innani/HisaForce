package com.example.hisaforce1.ui.dashboard

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.TimecanEntity
import com.example.hisaforce1.data.local.entity.JawabanEntity
import com.example.hisaforce1.data.local.entity.TaskEntity

class TimecanViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getAllTimecan(tanggal: String): LiveData<PagedList<TimecanEntity>> =
        LivePagedListBuilder(mAppRepository.getAllTimecan(tanggal), 1000).build()

    fun insert(karyawanEntity: TimecanEntity): Long = mAppRepository.insertTimecan(karyawanEntity)

    fun deleteAll() {
        mAppRepository.deleteAllTimecan()
    }
}