package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dhikr_items")
data class DhikrEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoryId: String,
    val textArabic: String,
    val repeatCount: Int,
    val explanation: String,
    val source: String,
    val grading: String,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false
)

@Entity(tableName = "tasbih_items")
data class TasbihDhikrEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val textArabic: String,
    val targetCount: Int = 33,
    val totalCount: Long = 0L,
    val todayCount: Int = 0,
    val isCustom: Boolean = false
)

@Entity(tableName = "tasbih_logs")
data class TasbihLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dhikrText: String,
    val count: Int,
    val dateKey: String, // yyyy-MM-dd
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "hadith_items")
data class HadithEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topic: String,
    val textArabic: String,
    val narrator: String,
    val source: String,
    val hadithNumber: String,
    val grading: String,
    val explanation: String,
    val isFavorite: Boolean = false
)

@Entity(tableName = "dua_items")
data class DuaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoryId: String,
    val title: String,
    val textArabic: String,
    val source: String,
    val isFavorite: Boolean = false
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val ayahText: String,
    val isFavorite: Boolean = false,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_ayahs")
data class CachedAyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val textUthmani: String,
    val tafsirMuyassar: String,
    val juz: Int,
    val page: Int,
    val hizbQuarter: Int
)

@Entity(tableName = "library_articles")
data class LibraryArticleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sectionType: String, // PROPHET_STORY, SEERAH, RUQYAH, FATWA
    val title: String,
    val subtitle: String,
    val content: String,
    val source: String
)

@Entity(tableName = "content_reports")
data class ContentReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val targetTitle: String,
    val reason: String,
    val status: String = "قيد المراجعة",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_progress")
data class DailyProgressEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val tasbihCount: Int = 0,
    val istighfarCount: Int = 0,
    val salawatCount: Int = 0,
    val quranPagesRead: Int = 0,
    val morningAdhkarDone: Boolean = false,
    val eveningAdhkarDone: Boolean = false
)
