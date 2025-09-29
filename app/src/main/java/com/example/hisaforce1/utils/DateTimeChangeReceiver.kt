package com.example.hisaforce1.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import com.example.hisaforce1.data.AppRepository
import com.example.hisaforce1.data.local.entity.TimecanEntity
import com.example.hisaforce1.data.local.room.AppDatabase
import com.example.hisaforce1.ui.dashboard.TimecanViewModel
import com.example.hisaforce1.viewmodel.ViewModelFactory
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class DateTimeChangeReceiver : BroadcastReceiver() {

    private lateinit var timecanViewModel: TimecanViewModel

    override fun onReceive(context: Context?, intent: Intent?) {
        try {
            if (intent != null) {
                val newDate = Calendar.getInstance()
                val newDateString = Converters.dateToStringTgl(newDate.time)
                val newTimeString = Converters.dateToStringWkt(newDate.time)
                Toast.makeText(context, "time change " + newTimeString, Toast.LENGTH_LONG).show()

                val executorService: ExecutorService = Executors.newSingleThreadExecutor()
                val db = context?.let { AppDatabase.getDatabase(it) }
                val timecanDao = db!!.timecanDao()

                val timecanEntity = TimecanEntity(tanggal = newDateString, jam = newTimeString)
                executorService.execute { timecanDao.insertTimecan(timecanEntity) }

            }
        } catch (e: Exception) {
            Toast.makeText(context, e.toString(), Toast.LENGTH_LONG).show()
        }
    }
}