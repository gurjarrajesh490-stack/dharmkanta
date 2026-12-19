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

    fun formatChargesPlain(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            amount.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", amount)
        }
    }

    fun formatWeightDotMatrix(weightKg: Long?): String {
        if (weightKg == null) return "PENDING"
        return "$weightKg Kg"
    }

    /**
     * Splits "12-12-2026 06:09 AM" or "19-12-2026 04:17 PM" into 24-hour format:
     * Pair(date="12/12/2026", time="06:09") / Pair(date="19/12/2026", time="16:17").
     */
    fun splitDateAndTime(dateTimeStr: String): Pair<String, String> {
        val trimmed = dateTimeStr.trim()
        if (trimmed.isBlank()) return "" to ""
        val firstSpace = trimmed.indexOf(' ')
        return if (firstSpace > 0) {
            val datePart = trimmed.substring(0, firstSpace).replace('-', '/')
            val rawTime = trimmed.substring(firstSpace + 1).trim()
            datePart to to24HourTime(rawTime)
        } else {
            trimmed.replace('-', '/') to ""
        }
    }

    private fun to24HourTime(rawTime: String): String {
        val match = Regex("""^(\d{1,2}):(\d{2})(?::\d{2})?\s*([APap][Mm])?$""").matchEntire(rawTime.trim())
            ?: return rawTime
        var hour = match.groupValues[1].toIntOrNull() ?: return rawTime
        val minute = match.groupValues[2]
        val amPm = match.groupValues[3].uppercase(Locale.US)
        if (amPm == "AM" && hour == 12) {
            hour = 0
        } else if (amPm == "PM" && hour < 12) {
            hour += 12
        }
        return String.format(Locale.US, "%02d:%s", hour.coerceIn(0, 23), minute)
    }
}
