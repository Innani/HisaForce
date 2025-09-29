package com.example.hisaforce1.ui.scanner

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.GeraiEntity

class GeraiViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getGerai(qrCode: String): LiveData<PagedList<GeraiEntity>> =
        LivePagedListBuilder(mAppRepository.getGerai(qrCode), 20).build()

    fun insert(geraiEntity: GeraiEntity) {
        mAppRepository.insertGerai(geraiEntity)
    }

    fun deleteAll() {
        mAppRepository.deleteAllGerai()
    }
}