package com.example.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object SlipDateTimeUtils {
    private const val DISPLAY_PATTERN = "dd-MM-yyyy hh:mm a"
    private const val ISO_DATE_PATTERN = "yyyy-MM-dd"
    private const val READABLE_DATE_PATTERN = "dd MMM yyyy"

    fun nowDisplayDateTime(): String {
        val formatter = SimpleDateFormat(DISPLAY_PATTERN, Locale.US)
        return formatter.format(Date())
    }

    fun todayIsoDate(): String {
        val formatter = SimpleDateFormat(ISO_DATE_PATTERN, Locale.US)
        return formatter.format(Date())
    }

    fun yesterdayIsoDate(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val formatter = SimpleDateFormat(ISO_DATE_PATTERN, Locale.US)
        return formatter.format(cal.time)
    }

    fun formatMillisToIsoDate(utcMillis: Long): String {
        val formatter = SimpleDateFormat(ISO_DATE_PATTERN, Locale.US)
        return formatter.format(Date(utcMillis))
    }

    fun formatIsoDateReadable(isoDate: String): String {
        return try {
            val parsed = SimpleDateFormat(ISO_DATE_PATTERN, Locale.US).parse(isoDate)
            if (parsed != null) {
                SimpleDateFormat(READABLE_DATE_PATTERN, Locale.US).format(parsed)
            } else {
                isoDate
            }
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatDateAndTime(year: Int, monthZeroBased: Int, dayOfMonth: Int, hour24: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }
        return SimpleDateFormat(DISPLAY_PATTERN, Locale.US).format(cal.time)
    }

    fun formatWeightKg(weightKg: Long?): String {
        if (weightKg == null) return "PENDING"
        val formatter = DecimalFormat("#,##0")
        return "${formatter.format(weightKg)} kg"
    }

    fun formatWeightPlain(weightKg: Long?): String {
        if (weightKg == null) return "---"
        val formatter = DecimalFormat("#,##0")
        return formatter.format(weightKg)
    }

    fun formatTonnes(weightKg: Long?): String {
        if (weightKg == null) return ""
        val tonnes = weightKg / 1000.0
        return String.format(Locale.US, "%.3f MT", tonnes)
    }

    fun formatCharges(amount: Double): String {
        val formatter = if (amount % 1.0 == 0.0) {
            DecimalFormat("#,##0")
        } else {
            DecimalFormat("#,##0.00")
        }
        return "Rs. ${formatter.format(amount)}"
    }
}
