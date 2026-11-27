package com.example.data.repository

import com.example.data.local.CachedAyahEntity
import com.example.data.local.ContentReportEntity
import com.example.data.local.DailyProgressEntity
import com.example.data.local.DhikrEntity
import com.example.data.local.DuaEntity
import com.example.data.local.HadithEntity
import com.example.data.local.LibraryArticleEntity
import com.example.data.local.NoorDatabase
import com.example.data.local.NoorPreferencesDataStore
import com.example.data.local.NoorUserSettings
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.TasbihDhikrEntity
import com.example.data.local.TasbihLogEntity
import com.example.data.model.AyahItem
import com.example.data.model.QuranSearchHit
import com.example.data.remote.NoorNetworkClient
import com.example.data.seed.AdhkarSeedData
import com.example.data.seed.DuaSeedData
import com.example.data.seed.HadithSeedData
import com.example.data.seed.IslamicLibrarySeedData
import com.example.data.seed.SurahCatalog
import com.example.domain.HijriCalendarHelper
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NoorRepository(
    private val db: NoorDatabase,
    val prefs: NoorPreferencesDataStore
) {
    val settingsFlow: Flow<NoorUserSettings> = prefs.settingsFlow
    val adhkarFlow: Flow<List<DhikrEntity>> = db.dhikrDao().observeAll()
    val tasbihItemsFlow: Flow<List<TasbihDhikrEntity>> = db.tasbihDao().observeAllItems()
    val tasbihLogsFlow: Flow<List<TasbihLogEntity>> = db.tasbihDao().observeRecentLogs()
    val hadithsFlow: Flow<List<HadithEntity>> = db.hadithDao().observeAll()
    val duasFlow: Flow<List<DuaEntity>> = db.duaDao().observeAll()
    val bookmarksFlow: Flow<List<QuranBookmarkEntity>> = db.quranDao().observeBookmarks()
    val cachedSurahsCountFlow: Flow<Int> = db.quranDao().observeCachedSurahsCount()
    val libraryArticlesFlow: Flow<List<LibraryArticleEntity>> = db.libraryDao().observeAll()
    val recentProgressFlow: Flow<List<DailyProgressEntity>> = db.progressAndAdminDao().observeRecentProgress()
    val reportsFlow: Flow<List<ContentReportEntity>> = db.progressAndAdminDao().observeReports()

    suspend fun ensureSeeded() {
        if (db.dhikrDao().count() == 0) {
            db.dhikrDao().insertAll(AdhkarSeedData.initialAdhkar)
        }
        if (db.tasbihDao().count() == 0) {
            db.tasbihDao().insertAll(AdhkarSeedData.tasbihPresets)
        }
        if (db.hadithDao().count() == 0) {
            db.hadithDao().insertAll(HadithSeedData.initialHadiths)
        }
        if (db.duaDao().count() == 0) {
            db.duaDao().insertAll(DuaSeedData.initialDuas)
        }
        if (db.libraryDao().count() == 0) {
            db.libraryDao().insertAll(IslamicLibrarySeedData.initialArticles)
        }
        // Ensure today's progress row exists
        val today = HijriCalendarHelper.getTodayKey()
        if (db.progressAndAdminDao().getByDate(today) == null) {
            db.progressAndAdminDao().upsertProgress(DailyProgressEntity(dateKey = today))
        }
    }

    // --- Tasbih & Progress ---
    suspend fun recordTasbihTap(item: TasbihDhikrEntity) {
        val updated = item.copy(
            totalCount = item.totalCount + 1,
            todayCount = item.todayCount + 1
        )
        db.tasbihDao().update(updated)

        val today = HijriCalendarHelper.getTodayKey()
        db.tasbihDao().insertLog(
            TasbihLogEntity(
                dhikrText = item.textArabic,
                count = 1,
                dateKey = today
            )
        )

        val currentProg = db.progressAndAdminDao().getByDate(today) ?: DailyProgressEntity(today)
        val isIstighfar = item.textArabic.contains("أَسْتَغْفِرُ") || item.textArabic.contains("استغفر")
        val isSalawat = item.textArabic.contains("صَلِّ") || item.textArabic.contains("صل")
        db.progressAndAdminDao().upsertProgress(
            currentProg.copy(
                tasbihCount = currentProg.tasbihCount + 1,
                istighfarCount = currentProg.istighfarCount + if (isIstighfar) 1 else 0,
                salawatCount = currentProg.salawatCount + if (isSalawat) 1 else 0
            )
        )
    }

    suspend fun resetTasbihToday(item: TasbihDhikrEntity) {
        db.tasbihDao().update(item.copy(todayCount = 0))
    }

    suspend fun updateTasbihTarget(item: TasbihDhikrEntity, target: Int) {
        db.tasbihDao().update(item.copy(targetCount = target.coerceAtLeast(1)))
    }

    suspend fun addCustomTasbih(textArabic: String, target: Int) {
        db.tasbihDao().insert(
            TasbihDhikrEntity(
                textArabic = textArabic.trim(),
                targetCount = target.coerceAtLeast(1),
                isCustom = true
            )
        )
    }

    suspend fun deleteTasbihItem(item: TasbihDhikrEntity) {
        if (item.isCustom) {
            db.tasbihDao().delete(item)
        }
    }

    // --- Adhkar, Hadith, Dua ---
    suspend fun toggleDhikrFavorite(id: Int, fav: Boolean) = db.dhikrDao().setFavorite(id, fav)
    suspend fun toggleHadithFavorite(id: Int, fav: Boolean) = db.hadithDao().setFavorite(id, fav)
    suspend fun toggleDuaFavorite(id: Int, fav: Boolean) = db.duaDao().setFavorite(id, fav)

    suspend fun markAdhkarCompleted(categoryId: String) {
        val today = HijriCalendarHelper.getTodayKey()
        val prog = db.progressAndAdminDao().getByDate(today) ?: DailyProgressEntity(today)
        val updated = when (categoryId) {
            "morning" -> prog.copy(morningAdhkarDone = true)
            "evening" -> prog.copy(eveningAdhkarDone = true)
            else -> prog
        }
        db.progressAndAdminDao().upsertProgress(updated)
    }

    suspend fun logQuranPagesRead(pages: Int) {
        val today = HijriCalendarHelper.getTodayKey()
        val prog = db.progressAndAdminDao().getByDate(today) ?: DailyProgressEntity(today)
        db.progressAndAdminDao().upsertProgress(
            prog.copy(quranPagesRead = prog.quranPagesRead + pages)
        )
    }

    // --- Quran API + Local Room Cache ---
    fun observeCachedSurah(surahNumber: Int): Flow<List<AyahItem>> {
        return db.quranDao().observeSurahAyahs(surahNumber).map { list ->
            list.map {
                AyahItem(
                    numberGlobal = it.globalNumber,
                    numberInSurah = it.numberInSurah,
                    textUthmani = it.textUthmani,
                    tafsirMuyassar = it.tafsirMuyassar,
                    juz = it.juz,
                    page = it.page,
                    hizbQuarter = it.hizbQuarter
                )
            }
        }
    }

    suspend fun fetchAndCacheSurah(surahNumber: Int): Result<List<AyahItem>> {
        val cached = db.quranDao().getSurahAyahsOnce(surahNumber)
        if (cached.isNotEmpty()) {
            return Result.success(
                cached.map {
                    AyahItem(
                        numberGlobal = it.globalNumber,
                        numberInSurah = it.numberInSurah,
                        textUthmani = it.textUthmani,
                        tafsirMuyassar = it.tafsirMuyassar,
                        juz = it.juz,
                        page = it.page,
                        hizbQuarter = it.hizbQuarter
                    )
                }
            )
        }

        return try {
            coroutineScope {
                val uthmaniDeferred = async {
                    NoorNetworkClient.quranApi.getSurahEdition(surahNumber, "quran-uthmani")
                }
                val tafsirDeferred = async {
                    runCatching {
                        NoorNetworkClient.quranApi.getSurahEdition(surahNumber, "ar.muyassar")
                    }.getOrNull()
                }
                val uthmaniResp = uthmaniDeferred.await()
                val tafsirResp = tafsirDeferred.await()
                val uthmaniAyahs = uthmaniResp.data?.ayahs ?: emptyList()
                val tafsirMap = tafsirResp?.data?.ayahs?.associateBy({ it.numberInSurah }, { it.text })
                    ?: emptyMap()

                if (uthmaniAyahs.isEmpty()) {
                    val fallback = SurahCatalog.offlineFallbackSurahs[surahNumber]
                    if (fallback != null) {
                        cacheAyahItems(surahNumber, fallback)
                        return@coroutineScope Result.success(fallback)
                    }
                    return@coroutineScope Result.failure(IllegalStateException("لم يتم العثور على آيات السورة"))
                }

                val entities = uthmaniAyahs.map { dto ->
                    CachedAyahEntity(
                        globalNumber = dto.number,
                        surahNumber = surahNumber,
                        numberInSurah = dto.numberInSurah,
                        textUthmani = dto.text,
                        tafsirMuyassar = tafsirMap[dto.numberInSurah]
                            ?: "التفسير الميسر غير متاح حاليًا لهذه الآية.",
                        juz = dto.juz,
                        page = dto.page,
                        hizbQuarter = dto.hizbQuarter
                    )
                }
                db.quranDao().insertAyahs(entities)
                Result.success(
                    entities.map {
                        AyahItem(
                            numberGlobal = it.globalNumber,
                            numberInSurah = it.numberInSurah,
                            textUthmani = it.textUthmani,
                            tafsirMuyassar = it.tafsirMuyassar,
                            juz = it.juz,
                            page = it.page,
                            hizbQuarter = it.hizbQuarter
                        )
                    }
                )
            }
        } catch (e: Exception) {
            val fallback = SurahCatalog.offlineFallbackSurahs[surahNumber]
            if (fallback != null) {
                cacheAyahItems(surahNumber, fallback)
                Result.success(fallback)
            } else {
                Result.failure(e)
            }
        }
    }

    private suspend fun cacheAyahItems(surahNumber: Int, items: List<AyahItem>) {
        db.quranDao().insertAyahs(
            items.map {
                CachedAyahEntity(
                    globalNumber = it.numberGlobal,
                    surahNumber = surahNumber,
                    numberInSurah = it.numberInSurah,
                    textUthmani = it.textUthmani,
                    tafsirMuyassar = it.tafsirMuyassar,
                    juz = it.juz,
                    page = it.page,
                    hizbQuarter = it.hizbQuarter
                )
            }
        )
    }

    suspend fun searchQuran(keyword: String): Result<List<QuranSearchHit>> {
        val clean = keyword.trim()
        if (clean.length < 2) return Result.success(emptyList())
        return try {
            val response = NoorNetworkClient.quranApi.searchQuran(clean)
            val matches = response.data?.matches.orEmpty().take(30).map {
                QuranSearchHit(
                    surahNumber = it.surah.number,
                    surahName = it.surah.name,
                    ayahNumberInSurah = it.numberInSurah,
                    text = it.text
                )
            }
            Result.success(matches)
        } catch (e: Exception) {
            // Search offline fallback verses if no network
            val localHits = mutableListOf<QuranSearchHit>()
            SurahCatalog.offlineFallbackSurahs.forEach { (surahNum, ayahs) ->
                val surahName = SurahCatalog.all114Surahs.find { it.number == surahNum }?.nameArabic ?: ""
                ayahs.filter { it.textUthmani.contains(clean) }.forEach {
                    localHits.add(QuranSearchHit(surahNum, surahName, it.numberInSurah, it.textUthmani))
                }
            }
            if (localHits.isNotEmpty()) Result.success(localHits) else Result.failure(e)
        }
    }

    suspend fun saveBookmark(surahNumber: Int, surahName: String, ayahNumber: Int, ayahText: String, isFavorite: Boolean) {
        db.quranDao().insertBookmark(
            QuranBookmarkEntity(
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber,
                ayahText = ayahText,
                isFavorite = isFavorite
            )
        )
    }

    suspend fun deleteBookmark(bookmark: QuranBookmarkEntity) {
        db.quranDao().deleteBookmark(bookmark)
    }

    // --- Prayer Times API ---
    suspend fun fetchAlAdhanTimes(latitude: Double, longitude: Double, methodId: Int): Map<String, String>? {
        return try {
            val resp = NoorNetworkClient.alAdhanApi.getTimings(latitude, longitude, methodId)
            val t = resp.data?.timings ?: return null
            mapOf(
                "Fajr" to t.fajr,
                "Sunrise" to t.sunrise,
                "Dhuhr" to t.dhuhr,
                "Asr" to t.asr,
                "Maghrib" to t.maghrib,
                "Isha" to t.isha
            )
        } catch (_: Exception) {
            null
        }
    }

    // --- Admin Content Management ---
    suspend fun adminSaveDhikr(dhikr: DhikrEntity) {
        if (dhikr.id == 0) db.dhikrDao().insert(dhikr) else db.dhikrDao().update(dhikr)
    }

    suspend fun adminDeleteDhikr(dhikr: DhikrEntity) = db.dhikrDao().delete(dhikr)

    suspend fun adminSaveHadith(hadith: HadithEntity) {
        if (hadith.id == 0) db.hadithDao().insert(hadith) else db.hadithDao().update(hadith)
    }

    suspend fun adminDeleteHadith(hadith: HadithEntity) = db.hadithDao().delete(hadith)

    suspend fun adminSaveArticle(article: LibraryArticleEntity) {
        if (article.id == 0) db.libraryDao().insert(article) else db.libraryDao().update(article)
    }

    suspend fun adminDeleteArticle(article: LibraryArticleEntity) = db.libraryDao().delete(article)

    suspend fun submitReport(targetTitle: String, reason: String) {
        db.progressAndAdminDao().insertReport(
            ContentReportEntity(targetTitle = targetTitle, reason = reason)
        )
    }

    suspend fun resolveReport(report: ContentReportEntity, newStatus: String) {
        db.progressAndAdminDao().updateReport(report.copy(status = newStatus))
    }

    suspend fun deleteReport(report: ContentReportEntity) {
        db.progressAndAdminDao().deleteReport(report)
    }
}
