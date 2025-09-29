package com.example.hisaforce1.ui.dashboard

import android.app.Application
import androidx.lifecycle.LiveData
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.CekinEntity
import com.example.hisaforce1.data.local.entity.JawabanEntity
import com.example.hisaforce1.data.local.entity.TaskEntity

class CekinViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getAllCekin(): LiveData<PagedList<CekinEntity>> =
        LivePagedListBuilder(mAppRepository.getAllCekin(), 1000).build()

    fun getAllCekinByStatus(): LiveData<PagedList<CekinEntity>> =
        LivePagedListBuilder(mAppRepository.getAllCekinByStatus(), 1000).build()

    fun getAllJawabanByStatus(): LiveData<PagedList<JawabanEntity>> =
        LivePagedListBuilder(mAppRepository.getAllJawabanByStatus(), 1000).build()

    fun getAllJawabanByTgl(tgl: String): LiveData<PagedList<JawabanEntity>> =
        LivePagedListBuilder(mAppRepository.getAllJawabanByTgl(tgl), 1000).build()

    fun insert(karyawanEntity: CekinEntity): Long = mAppRepository.insertCekin(karyawanEntity)
    fun updateCekin(cekinEntity: CekinEntity) {
        mAppRepository.updateCekin(cekinEntity)
    }

    fun deleteAll() {
        mAppRepository.deleteAllCekin()
    }

    fun updateStatus(status: String, id: Int) {
        mAppRepository.updateStatusCekin(status, id)
    }

    fun updateStatusJawaban(status: String, id: Int) {
        mAppRepository.updateStatusJawaban(status, id)
    }

    fun updateFotoCloudJawaban(foto: String, id: Int) {
        mAppRepository.updateFotoCloudJawaban(foto, id)
    }

    fun updateJawaban(jawaban: String, id: Int) {
        mAppRepository.updateJawaban(jawaban, id)
    }
}