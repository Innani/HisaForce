package com.example.hisaforce1.utils

import androidx.room.TypeConverter
import com.google.gson.Gson

import com.google.gson.reflect.TypeToken
import com.example.hisaforce1.data.local.entity.KategoriEntity
import com.example.hisaforce1.data.local.entity.TaskEntity
import com.example.hisaforce1.ui.catatan.CatatanEntity
import java.lang.reflect.Type
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList


object Converters {
    @TypeConverter
    fun fromString(value: String?): ArrayList<CatatanEntity> {
        val listType: Type = object : TypeToken<ArrayList<CatatanEntity?>?>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromArrayList(list: ArrayList<CatatanEntity>): String {
        val gson = Gson()
        return gson.toJson(list)
    }

    @TypeConverter
    fun fromStringTask(value: String?): ArrayList<TaskEntity> {
        val listType: Type = object : TypeToken<ArrayList<TaskEntity?>?>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromArrayListTask(list: ArrayList<TaskEntity>): String {
        val gson = Gson()
        return gson.toJson(list)
    }

    @TypeConverter
    fun fromString1(value: String?): ArrayList<String> {
        val listType: Type = object : TypeToken<ArrayList<String?>?>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromStringToIntArray(value: String?): ArrayList<Int> {
        val listType: Type = object : TypeToken<ArrayList<Int?>?>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromArrayIntToString(list: ArrayList<Int>): String {
        val gson = Gson()
        return gson.toJson(list)
    }

    @TypeConverter
    fun fromArrayList1(list: ArrayList<String>): String {
        val gson = Gson()
        return gson.toJson(list)
    }

    fun stringUtcToDate(date: String): Date {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        return dateFormat.parse(date)
    }

    fun dateToString(date: Date): String {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy HH:mm")
        return dateFormat.format(date)
    }

    fun dateToStringTgl(date: Date): String {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy")
        return dateFormat.format(date)
    }

    fun dateToStringWkt(date: Date): String {
        val dateFormat = SimpleDateFormat("HH:mm")
        return dateFormat.format(date)
    }

    fun dateToStringWktSec(date: Date): String {
        val dateFormat = SimpleDateFormat("HH:mm:ss")
        return dateFormat.format(date)
    }
}