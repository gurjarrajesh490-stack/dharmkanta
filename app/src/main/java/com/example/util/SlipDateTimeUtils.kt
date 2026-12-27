package com.example.util

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object SlipDateTimeUtils {
    private const val DISPLAY_PATTERN = "dd-MM-yyyy HH:mm"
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
     * Splits "19-12-2026 16:17" or legacy "19-12-2026 04:17 PM" into Pair(date="19/12/2026", time="16:17").
     */
    fun splitDateAndTime(dateTimeStr: String): Pair<String, String> {
        val trimmed = dateTimeStr.trim()
        if (trimmed.isBlank()) return "" to ""
        val firstSpace = trimmed.indexOf(' ')
        return if (firstSpace > 0) {
            val datePart = trimmed.substring(0, firstSpace).replace('-', '/')
            val timePart = to24HourTime(trimmed.substring(firstSpace + 1).trim())
            datePart to timePart
        } else {
            trimmed.replace('-', '/') to ""
        }
    }

    /**
     * Formats any time string ("04:17 PM", "6:09 AM", "15:51", "6:09") to 24-hour railway time (HH:mm).
     */
    fun to24HourTime(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        val amPmMatch = Regex("^(\\d{1,2}):(\\d{2})(?::\\d{2})?\\s*([AaPp][Mm])$").matchEntire(trimmed)
        if (amPmMatch != null) {
            var hour = amPmMatch.groupValues[1].toInt()
            val minute = amPmMatch.groupValues[2].toInt().coerceIn(0, 59)
            val period = amPmMatch.groupValues[3].uppercase(Locale.US)
            if (period == "AM" && hour == 12) {
                hour = 0
            } else if (period == "PM" && hour < 12) {
                hour += 12
            }
            return String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute)
        }
        val plainMatch = Regex("^(\\d{1,2}):(\\d{2})(?::\\d{2})?$").matchEntire(trimmed)
        if (plainMatch != null) {
            val hour = plainMatch.groupValues[1].toInt().coerceIn(0, 23)
            val minute = plainMatch.groupValues[2].toInt().coerceIn(0, 59)
            return String.format(Locale.US, "%02d:%02d", hour, minute)
        }
        return trimmed
    }

    /**
     * Normalizes "19-12-2026 04:17 PM" to "19-12-2026 16:17" for consistent 24-hour display.
     */
    fun format24HourDateTime(dateTimeStr: String): String {
        val trimmed = dateTimeStr.trim()
        if (trimmed.isBlank()) return ""
        val firstSpace = trimmed.indexOf(' ')
        return if (firstSpace > 0) {
            val datePart = trimmed.substring(0, firstSpace)
            val timePart = to24HourTime(trimmed.substring(firstSpace + 1).trim())
            "$datePart $timePart"
        } else {
            trimmed
        }
    }
}
