package com.example.hisaforce1.ui.dashboard

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.KomentarEntity

class KomentarViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getAllKomentar(idTemuan: Int): LiveData<PagedList<KomentarEntity>> =
        LivePagedListBuilder(mAppRepository.getAllKomentar(idTemuan), 1000).build()

    fun insert(komentarEntity: KomentarEntity) {
        mAppRepository.insertKomentar(komentarEntity)
    }

    fun deleteAll() {
        mAppRepository.deleteAllKomentar()
    }

    private val _currentPhotoPath = MutableLiveData<String>()
    val currentPhotoPath: LiveData<String>
        get() = _currentPhotoPath

    fun setCurrentPhotoPath(path: String) {
        _currentPhotoPath.value = path
    }
}