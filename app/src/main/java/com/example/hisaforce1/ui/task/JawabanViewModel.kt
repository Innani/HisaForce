package com.example.hisaforce1.ui.task

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.JawabanEntity

class JawabanViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getAllJawaban(cekinId: Int): LiveData<PagedList<JawabanEntity>> =
        LivePagedListBuilder(mAppRepository.getAllJawaban(cekinId), 1000).build()

    fun insert(jawabanEntity: JawabanEntity) {
        mAppRepository.insertJawaban(jawabanEntity)
    }

    fun updateKunjungan(id: Int) {
        mAppRepository.updateIsiCekin(id)
    }

    fun deleteAll() {
        mAppRepository.deleteAllJawaban()
    }
}