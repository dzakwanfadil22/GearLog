package com.example.gearlog.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {

    private val formatter = SimpleDateFormat(
        "dd MMM yyyy",
        Locale("id", "ID")
    )

    fun format(millis: Long): String {
        return formatter.format(Date(millis))
    }
}
