package com.example.hisaforce1.ui.kategori

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.paging.LivePagedListBuilder
import androidx.paging.PagedList
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.TaskEntity

class TaskViewModel(application: Application) : ViewModel() {

    private val mAppRepository: AppRepository = AppRepository(application)

    fun getAllTask(idKat: Int): LiveData<PagedList<TaskEntity>> =
        LivePagedListBuilder(mAppRepository.getAllTask(idKat), 1000).build()

    fun insert(karyawanEntity: TaskEntity) {
        mAppRepository.insertTask(karyawanEntity)
    }

    fun deleteAll() {
        mAppRepository.deleteAllTask()
    }
}