package com.lucas.notasapp.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


object DateUtils {
    private val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    fun formatDate(date: Date?): String {
        return if (date != null) formatter.format(date) else ""
    }
}