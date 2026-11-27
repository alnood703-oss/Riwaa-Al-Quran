package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DhikrDao {
    @Query("SELECT * FROM dhikr_items ORDER BY id ASC")
    fun observeAll(): Flow<List<DhikrEntity>>

    @Query("SELECT COUNT(*) FROM dhikr_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DhikrEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DhikrEntity)

    @Update
    suspend fun update(item: DhikrEntity)

    @Delete
    suspend fun delete(item: DhikrEntity)

    @Query("UPDATE dhikr_items SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: Int, fav: Boolean)
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_items ORDER BY id ASC")
    fun observeAllItems(): Flow<List<TasbihDhikrEntity>>

    @Query("SELECT * FROM tasbih_logs ORDER BY timestamp DESC LIMIT 200")
    fun observeRecentLogs(): Flow<List<TasbihLogEntity>>

    @Query("SELECT COUNT(*) FROM tasbih_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TasbihDhikrEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TasbihDhikrEntity): Long

    @Update
    suspend fun update(item: TasbihDhikrEntity)

    @Delete
    suspend fun delete(item: TasbihDhikrEntity)

    @Insert
    suspend fun insertLog(log: TasbihLogEntity)
}

@Dao
interface HadithDao {
    @Query("SELECT * FROM hadith_items ORDER BY id ASC")
    fun observeAll(): Flow<List<HadithEntity>>

    @Query("SELECT COUNT(*) FROM hadith_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HadithEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: HadithEntity)

    @Update
    suspend fun update(item: HadithEntity)

    @Delete
    suspend fun delete(item: HadithEntity)

    @Query("UPDATE hadith_items SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: Int, fav: Boolean)
}

@Dao
interface DuaDao {
    @Query("SELECT * FROM dua_items ORDER BY id ASC")
    fun observeAll(): Flow<List<DuaEntity>>

    @Query("SELECT COUNT(*) FROM dua_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DuaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DuaEntity)

    @Query("UPDATE dua_items SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: Int, fav: Boolean)
}

@Dao
interface QuranDao {
    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    fun observeSurahAyahs(surahNumber: Int): Flow<List<CachedAyahEntity>>

    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getSurahAyahsOnce(surahNumber: Int): List<CachedAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: QuranBookmarkEntity)

    @Delete
    suspend fun deleteBookmark(bookmark: QuranBookmarkEntity)

    @Query("SELECT COUNT(DISTINCT surahNumber) FROM cached_ayahs")
    fun observeCachedSurahsCount(): Flow<Int>
}

@Dao
interface LibraryDao {
    @Query("SELECT * FROM library_articles ORDER BY id ASC")
    fun observeAll(): Flow<List<LibraryArticleEntity>>

    @Query("SELECT COUNT(*) FROM library_articles")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<LibraryArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: LibraryArticleEntity)

    @Update
    suspend fun update(item: LibraryArticleEntity)

    @Delete
    suspend fun delete(item: LibraryArticleEntity)
}

@Dao
interface ProgressAndAdminDao {
    @Query("SELECT * FROM daily_progress ORDER BY dateKey DESC LIMIT 30")
    fun observeRecentProgress(): Flow<List<DailyProgressEntity>>

    @Query("SELECT * FROM daily_progress WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getByDate(dateKey: String): DailyProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: DailyProgressEntity)

    @Query("SELECT * FROM content_reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<ContentReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ContentReportEntity)

    @Update
    suspend fun updateReport(report: ContentReportEntity)

    @Delete
    suspend fun deleteReport(report: ContentReportEntity)
}
