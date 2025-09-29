package com.example.hisaforce1.ui.task

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.DatePicker
import android.widget.EditText
import android.widget.TimePicker
import androidx.fragment.app.DialogFragment
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.*

class TimePickerFragment(val et1: EditText, val c: Calendar) : DialogFragment(), TimePickerDialog.OnTimeSetListener {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // Use the current date as the default date in the picker
        val year = c.get(Calendar.HOUR_OF_DAY)
        val month = c.get(Calendar.MINUTE)

        // Create a new instance of DatePickerDialog and return it
        return TimePickerDialog(requireContext(), this, year, month, android.text.format.DateFormat.is24HourFormat(requireContext()))
    }

    fun dateToString(date: Date): String {
        val dateFormat= SimpleDateFormat("HH:mm")
        return dateFormat.format(date)
    }

    override fun onTimeSet(p0: TimePicker?, p1: Int, p2: Int) {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, p1)
        c.set(Calendar.MINUTE, p2)
        et1.setText(dateToString(c.time))
    }

}