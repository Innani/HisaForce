package com.example.hisaforce1.ui.dashboard

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.KunjunganEntity

class KunjunganViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getAllKunjungan(): LiveData<PagedList<KunjunganEntity>> =
        LivePagedListBuilder(mAppRepository.getAllKunjungan(), 1000).build()

    fun insert(karyawanEntity: KunjunganEntity) {
        mAppRepository.insertKunjungan(karyawanEntity)
    }

    fun deleteAll() {
        mAppRepository.deleteAllKunjungan()
    }
}