package com.example.hisaforce1.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.hisaforce1.ui.dashboard.*
import com.example.hisaforce1.ui.kategori.KategoriViewModel
import com.example.hisaforce1.ui.kategori.TaskViewModel
import com.example.hisaforce1.ui.scanner.GeraiViewModel
import com.example.hisaforce1.ui.task.JawabanViewModel
import com.example.hisaforce1.ui.task.TaskDataViewModel

class ViewModelFactory private constructor(private val mApplication: Application) : ViewModelProvider.NewInstanceFactory() {

    companion object {
        @Volatile
        private var INSTANCE: ViewModelFactory? = null

        @JvmStatic
        fun getInstance(application: Application): ViewModelFactory {
            if (INSTANCE == null) {
                synchronized(ViewModelFactory::class.java) {
                    if (INSTANCE == null) {
                        INSTANCE = ViewModelFactory(application)
                    }
                }
            }
            return INSTANCE as ViewModelFactory
        }
    }

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(KunjunganViewModel::class.java)) {
            return KunjunganViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(KategoriViewModel::class.java)) {
            return KategoriViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            return TaskViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(GeraiViewModel::class.java)) {
            return GeraiViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(CekinViewModel::class.java)) {
            return CekinViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(JawabanViewModel::class.java)) {
            return JawabanViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(TimecanViewModel::class.java)) {
            return TimecanViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(FakegpsViewModel::class.java)) {
            return FakegpsViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(TaskDataViewModel::class.java)) {
            return TaskDataViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(KategoriViewModel::class.java)) {
            return KategoriViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(TemuanViewModel::class.java)) {
            return TemuanViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(TemuanLokalViewModel::class.java)) {
            return TemuanLokalViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(TambahTemuanViewModel::class.java)) {
            return TambahTemuanViewModel(mApplication) as T
        }
        if (modelClass.isAssignableFrom(KomentarViewModel::class.java)) {
            return KomentarViewModel(mApplication) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}