package com.example.data.model

data class SurahInfo(
    val number: Int,
    val nameArabic: String,
    val englishName: String,
    val revelationType: String, // "مكية" or "مدنية"
    val numberOfAyahs: Int,
    val juzStart: Int,
    val pageStart: Int
)

data class AyahItem(
    val numberGlobal: Int,
    val numberInSurah: Int,
    val textUthmani: String,
    val tafsirMuyassar: String,
    val wordMeaning: String = "",
    val juz: Int = 1,
    val page: Int = 1,
    val hizbQuarter: Int = 1
)

data class ReciterOption(
    val id: String,
    val nameArabic: String,
    val audioEdition: String
)

data class PrayerCalculationMethod(
    val id: Int,
    val alAdhanMethodId: Int,
    val nameArabic: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
)

data class CityPreset(
    val id: String,
    val nameArabic: String,
    val countryArabic: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String
)

data class DailyPrayerTimes(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val nextPrayerName: String,
    val nextPrayerTime: String,
    val remainingSeconds: Long,
    val cityLabel: String,
    val hijriDate: String,
    val gregorianDate: String
)

data class AdhkarCategory(
    val id: String,
    val title: String,
    val subtitle: String
)

data class DuaCategory(
    val id: String,
    val title: String
)

data class AsmaName(
    val number: Int,
    val name: String,
    val meaning: String,
    val reflection: String
)

data class IslamicEvent(
    val title: String,
    val hijriDateLabel: String,
    val description: String
)

data class KidsLesson(
    val id: String,
    val title: String,
    val type: String,
    val textArabic: String,
    val explanation: String,
    val repeatCount: Int
)

data class FaqItem(
    val question: String,
    val answer: String
)

data class ChallengeItem(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val current: Int,
    val unit: String
)

data class BadgeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlocked: Boolean
)

data class QuranSearchHit(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumberInSurah: Int,
    val text: String
)
