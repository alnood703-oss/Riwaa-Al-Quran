package com.example.domain

import android.icu.util.Calendar
import android.icu.util.IslamicCalendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object HijriCalendarHelper {

    private val hijriMonthsArabic = listOf(
        "محرّم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوّال",
        "ذو القعدة",
        "ذو الحجة"
    )

    private val gregorianMonthsArabic = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val arabicWeekdays = mapOf(
        Calendar.SATURDAY to "السبت",
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة"
    )

    fun getCurrentHijriDateString(): String {
        val hijri = IslamicCalendar()
        hijri.calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
        val day = hijri.get(Calendar.DAY_OF_MONTH)
        val monthIdx = hijri.get(Calendar.MONTH).coerceIn(0, 11)
        val year = hijri.get(Calendar.YEAR)
        return "$day ${hijriMonthsArabic[monthIdx]} $year هـ"
    }

    fun getCurrentGregorianDateString(): String {
        val cal = Calendar.getInstance()
        val weekday = arabicWeekdays[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = gregorianMonthsArabic[cal.get(Calendar.MONTH).coerceIn(0, 11)]
        val year = cal.get(Calendar.YEAR)
        return "$weekday، $day $month $year م"
    }

    fun getTodayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun getTimeGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..11 -> "صباح النور والبركة"
            in 12..15 -> "طاب يومك بذكر الله"
            in 16..18 -> "مساء السكينة والطمأنينة"
            else -> "طابت ليلتك بذكر الله"
        }
    }

    fun getHijriMonthDaysPreview(): Pair<String, Int> {
        val hijri = IslamicCalendar()
        hijri.calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
        val monthIdx = hijri.get(Calendar.MONTH).coerceIn(0, 11)
        val day = hijri.get(Calendar.DAY_OF_MONTH)
        return hijriMonthsArabic[monthIdx] to day
    }
}
