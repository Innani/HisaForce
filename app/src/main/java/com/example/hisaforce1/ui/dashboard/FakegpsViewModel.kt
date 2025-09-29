package com.example.hisaforce1.ui.dashboard

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.FakegpsEntity

class FakegpsViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getAllFakegps(tanggal: String): LiveData<PagedList<FakegpsEntity>> =
        LivePagedListBuilder(mAppRepository.getAllFakegps(tanggal), 1000).build()

    fun insert(karyawanEntity: FakegpsEntity): Long = mAppRepository.insertFakegps(karyawanEntity)

    fun deleteAll() {
        mAppRepository.deleteAllFakegps()
    }
}