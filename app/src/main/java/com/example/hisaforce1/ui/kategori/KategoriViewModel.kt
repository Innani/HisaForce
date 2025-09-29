package com.example.hisaforce1.ui.kategori

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.KategoriEntity

class KategoriViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getAllKategori(): LiveData<PagedList<KategoriEntity>> =
        LivePagedListBuilder(mAppRepository.getAllKategori(), 1000).build()

    fun insert(karyawanEntity: KategoriEntity) {
        mAppRepository.insertKategori(karyawanEntity)
    }

    fun deleteAll() {
        mAppRepository.deleteAllKategori()
    }

    fun updateIsiKategori(id: Int) {
        mAppRepository.updateIsiKategori(id)
    }

    fun resetIsiKategori() {
        mAppRepository.resetIsiKategori()
    }
}