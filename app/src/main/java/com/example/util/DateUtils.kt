package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    private const val ISO_FORMAT = "yyyy-MM-dd"

    fun todayIso(): String = formatCalendar(Calendar.getInstance())

    fun formatMillisToIso(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return formatCalendar(cal)
    }

    fun formatCalendar(cal: Calendar): String {
        val sdf = SimpleDateFormat(ISO_FORMAT, Locale.US)
        return sdf.format(cal.time)
    }

    fun parseIsoToCalendar(dateIso: String): Calendar {
        val sdf = SimpleDateFormat(ISO_FORMAT, Locale.US).apply { isLenient = false }
        val parsed = runCatching { sdf.parse(dateIso) }.getOrNull() ?: Date()
        return Calendar.getInstance().apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun addDays(dateIso: String, days: Int): String {
        val cal = parseIsoToCalendar(dateIso)
        cal.add(Calendar.DAY_OF_YEAR, days)
        return formatCalendar(cal)
    }

    fun daysBetween(startIso: String, endIso: String): Int {
        val startCal = parseIsoToCalendar(startIso)
        val endCal = parseIsoToCalendar(endIso)
        val diffMillis = endCal.timeInMillis - startCal.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diffMillis).toInt()
    }

    fun formatPrettyDate(dateIso: String): String {
        val cal = parseIsoToCalendar(dateIso)
        val sdf = SimpleDateFormat("EEE, MMM d", Locale.US)
        return sdf.format(cal.time)
    }

    fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("h:mm a", Locale.US)
        return sdf.format(Date(millis))
    }

    fun formatTwoDigits(value: Int): String = String.format(Locale.US, "%02d", value)
}
