package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object CatAgeUtils {

    private val thaiLocale = Locale("th", "TH")

    fun formatThaiDate(epochMs: Long): String {
        val sdf = SimpleDateFormat("d MMM yyyy", thaiLocale)
        return sdf.format(Date(epochMs))
    }

    fun formatShortDate(epochMs: Long): String {
        val sdf = SimpleDateFormat("d MMM", thaiLocale)
        return sdf.format(Date(epochMs))
    }

    fun formatMonthYear(year: Int, monthZeroIndexed: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", thaiLocale).format(cal.time)
    }

    fun ageInDays(birthDateEpochMs: Long?): Long? {
        if (birthDateEpochMs == null) return null
        val diff = System.currentTimeMillis() - birthDateEpochMs
        return TimeUnit.MILLISECONDS.toDays(diff).coerceAtLeast(0L)
    }

    fun formatAgeThai(birthDateEpochMs: Long?): String {
        val days = ageInDays(birthDateEpochMs) ?: return "แรกเกิด (ยังไม่ระบุวันเกิด)"
        return when {
            days < 7L -> "แรกเกิด ($days วัน)"
            days < 30L -> {
                val weeks = days / 7
                "$weeks สัปดาห์ ($days วัน)"
            }
            days < 365L -> {
                val months = days / 30
                val remDays = days % 30
                if (remDays > 0) "$months เดือน $remDays วัน" else "$months เดือน"
            }
            else -> {
                val years = days / 365
                val remMonths = (days % 365) / 30
                if (remMonths > 0) "$years ปี $remMonths เดือน" else "$years ปี"
            }
        }
    }

    fun daysUntilNextBirthday(birthDateEpochMs: Long?): Int? {
        if (birthDateEpochMs == null) return null
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val birth = Calendar.getInstance().apply { timeInMillis = birthDateEpochMs }
        val nextBirthday = Calendar.getInstance().apply {
            set(Calendar.YEAR, today.get(Calendar.YEAR))
            set(Calendar.MONTH, birth.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, birth.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (nextBirthday.before(today)) {
            nextBirthday.add(Calendar.YEAR, 1)
        }
        val diffMs = nextBirthday.timeInMillis - today.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
    }

    fun nextBirthdayEpochMs(birthDateEpochMs: Long): Long {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val birth = Calendar.getInstance().apply { timeInMillis = birthDateEpochMs }
        val next = Calendar.getInstance().apply {
            set(Calendar.YEAR, today.get(Calendar.YEAR))
            set(Calendar.MONTH, birth.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, birth.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (next.before(today)) {
            next.add(Calendar.YEAR, 1)
        }
        return next.timeInMillis
    }

    fun suggestLifeStageId(birthDateEpochMs: Long?): String {
        val days = ageInDays(birthDateEpochMs) ?: return "newborn"
        return when {
            days < 28L -> "newborn"
            days < 56L -> "weaning"
            days < 180L -> "kitten"
            days < 365L -> "junior"
            days < 2555L -> "adult"
            else -> "senior"
        }
    }

    fun startOfDayEpoch(year: Int, monthZeroIndexed: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun nextMonthSameDay(epochMs: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = epochMs
            add(Calendar.MONTH, 1)
        }.timeInMillis
    }
}
