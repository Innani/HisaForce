package com.example.hisaforce1.ui.dashboard

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class TambahTemuanViewModel(application: Application) : ViewModel() {

    private val _currentPhotoPath = MutableLiveData<String>()
    val currentPhotoPath: LiveData<String>
        get() = _currentPhotoPath

    fun setCurrentPhotoPath(path: String) {
        _currentPhotoPath.value = path
    }

}