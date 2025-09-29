package com.example.hisaforce1.ui.task

import android.app.Application
import android.widget.ImageView
import android.widget.VideoView
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.paging.PagedList
import com.example.hisaforce1.data.local.entity.TaskEntity

class TaskDataViewModel(application: Application) : ViewModel() {

    private val _currentPhotoPath = MutableLiveData<String>()
    val currentPhotoPath: LiveData<String>
        get() = _currentPhotoPath

    fun setCurrentPhotoPath(path: String) {
        _currentPhotoPath.value = path
    }

    private val _currentVideoPath = MutableLiveData<String>()
    val currentVideoPath: LiveData<String>
        get() = _currentVideoPath

    fun setCurrentVideoPath(path: String) {
        _currentVideoPath.value = path
    }

    private val _currentPhotoPath1 = MutableLiveData<String>()
    val currentPhotoPath1: LiveData<String>
        get() = _currentPhotoPath1

    fun setCurrentPhotoPath1(path: String) {
        _currentPhotoPath1.value = path
    }

    private val _ivFoto1 = MutableLiveData<ImageView>()
    val ivFoto1: LiveData<ImageView>
        get() = _ivFoto1

    fun setIvFoto1(path: ImageView) {
        _ivFoto1.value = path
    }

    private val _ivVideo1 = MutableLiveData<VideoView>()
    val ivVideo1: LiveData<VideoView>
        get() = _ivVideo1

    fun setIvVideo1(path: VideoView) {
        _ivVideo1.value = path
    }

    private val _taskCounter = MutableLiveData<Int>()
    val taskCounter: LiveData<Int>
        get() = _taskCounter

    fun setTaskCounter(path: Int) {
        _taskCounter.value = path
    }

    fun setTaskCounterPlus1() {
        _taskCounter.value = _taskCounter.value!! + 1
    }

    private val _taskList = MutableLiveData<ArrayList<TaskEntity>>()
    val taskList: LiveData<ArrayList<TaskEntity>>
        get() = _taskList

    fun setTaskList(list: PagedList<TaskEntity>) {
        val tasklistArray: ArrayList<TaskEntity> = ArrayList()
        tasklistArray.addAll(list)
        _taskList.value = tasklistArray
    }

    fun setTaskListArray(list: ArrayList<TaskEntity>) {
        _taskList.value = list
    }

    fun setTaskList0() {
        val tasklistArray: ArrayList<TaskEntity> = ArrayList()
        _taskList.value = tasklistArray
    }

    fun shiftTaskList() {

        val temp = _taskList.value!!.get(_taskCounter.value!!)

        for (i in _taskCounter.value!! .. _taskList.value!!.size - 2) {
            _taskList.value!!.set(i, _taskList.value!!.get(i+1))
        }

        _taskList.value!!.set(_taskList.value!!.size-1, temp)
    }

    val currentName: MutableLiveData<String> by lazy {
        MutableLiveData<String>()
    }

    private val _noList = MutableLiveData<ArrayList<TaskEntity>>()
    val noList: LiveData<ArrayList<TaskEntity>>
        get() = _noList

    fun setNoList(list: PagedList<TaskEntity>) {
        val nolistArray: ArrayList<TaskEntity> = ArrayList()
        nolistArray.addAll(list)
        _taskList.value = nolistArray
    }

    fun setNoList0() {
        val nolistArray: ArrayList<TaskEntity> = ArrayList()
        _noList.value = nolistArray
    }

}