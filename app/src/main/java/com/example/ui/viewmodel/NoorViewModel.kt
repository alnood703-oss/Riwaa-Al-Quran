package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ContentReportEntity
import com.example.data.local.DailyProgressEntity
import com.example.data.local.DhikrEntity
import com.example.data.local.DuaEntity
import com.example.data.local.HadithEntity
import com.example.data.local.LibraryArticleEntity
import com.example.data.local.NoorUserSettings
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.TasbihDhikrEntity
import com.example.data.local.TasbihLogEntity
import com.example.data.model.BadgeItem
import com.example.data.model.ChallengeItem
import com.example.data.repository.NoorRepository
import com.example.data.seed.IslamicLibrarySeedData
import com.example.data.seed.SurahCatalog
import com.example.domain.HijriCalendarHelper
import com.example.notifications.NoorNotificationHelper
import com.example.notifications.NoorReminderScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class NoorViewModel(private val repository: NoorRepository) : ViewModel() {

    val settings: StateFlow<NoorUserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NoorUserSettings())

    val adhkar: StateFlow<List<DhikrEntity>> = repository.adhkarFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihItems: StateFlow<List<TasbihDhikrEntity>> = repository.tasbihItemsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihLogs: StateFlow<List<TasbihLogEntity>> = repository.tasbihLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hadiths: StateFlow<List<HadithEntity>> = repository.hadithsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val duas: StateFlow<List<DuaEntity>> = repository.duasFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<QuranBookmarkEntity>> = repository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryArticles: StateFlow<List<LibraryArticleEntity>> = repository.libraryArticlesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentProgress: StateFlow<List<DailyProgressEntity>> = repository.recentProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<ContentReportEntity>> = repository.reportsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTasbihId = MutableStateFlow(1)
    val selectedTasbihId: StateFlow<Int> = _selectedTasbihId.asStateFlow()

    private val _inAppDhikrBanner = MutableStateFlow<String?>(null)
    val inAppDhikrBanner: StateFlow<String?> = _inAppDhikrBanner.asStateFlow()

    val challenges: StateFlow<List<ChallengeItem>> = combine(
        recentProgress,
        settings
    ) { progressList, userSettings ->
        val today = HijriCalendarHelper.getTodayKey()
        val p = progressList.firstOrNull { it.dateKey == today } ?: DailyProgressEntity(today)
        listOf(
            ChallengeItem(
                id = "istighfar_100",
                title = "تحدي ١٠٠ استغفار يوميًا",
                description = "ردّد أستغفر الله عبر السبحة الإلكترونية لتنقية القلب وتفريج الهم.",
                target = 100,
                current = p.istighfarCount,
                unit = "مرة"
            ),
            ChallengeItem(
                id = "quran_pages",
                title = "تحدي قراءة صفحتين من القرآن",
                description = "واظب على وردك القرآني اليومي ولو بصفحتين مباركتين.",
                target = userSettings.dailyQuranPagesGoal.coerceAtLeast(2),
                current = p.quranPagesRead,
                unit = "صفحة"
            ),
            ChallengeItem(
                id = "morning_evening",
                title = "تحدي أذكار الصباح والمساء",
                description = "حصّن يومك وليلتك بأذكار الصباح والمساء المأثورة.",
                target = 2,
                current = (if (p.morningAdhkarDone) 1 else 0) + (if (p.eveningAdhkarDone) 1 else 0),
                unit = "فترة"
            ),
            ChallengeItem(
                id = "salawat",
                title = "تحدي الصلاة على النبي ﷺ",
                description = "أكثر من الصلاة والسلام على رسول الله ﷺ في يومك.",
                target = 50,
                current = p.salawatCount,
                unit = "مرة"
            )
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streakDays: StateFlow<Int> = recentProgress.combine(settings) { list, _ ->
        list.count { it.tasbihCount > 0 || it.quranPagesRead > 0 || it.morningAdhkarDone || it.eveningAdhkarDone }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val badges: StateFlow<List<BadgeItem>> = combine(
        recentProgress,
        tasbihItems,
        bookmarks
    ) { progressList, tasbihList, bookmarkList ->
        val totalTasbih = tasbihList.sumOf { it.totalCount }
        val activeDays = progressList.count { it.tasbihCount > 0 || it.quranPagesRead > 0 }
        val pagesRead = progressList.sumOf { it.quranPagesRead }
        listOf(
            BadgeItem("b1", "قلب ذاكر", "إتمام أول ١٠٠ تسبيحة", totalTasbih >= 100),
            BadgeItem("b2", "رفيق القرآن", "حفظ علامة أو قراءة ٥ صفحات", pagesRead >= 5 || bookmarkList.isNotEmpty()),
            BadgeItem("b3", "حافظ الحصن", "إتمام أذكار الصباح أو المساء", progressList.any { it.morningAdhkarDone || it.eveningAdhkarDone }),
            BadgeItem("b4", "أسبوع الطاعة", "الاستمرار ٣ أيام متواصلة", activeDays >= 3),
            BadgeItem("b5", "ألفية الذكر", "بلوغ ١٠٠٠ تسبيحة في السجل", totalTasbih >= 1000)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyCompletionPercent: StateFlow<Float> = combine(
        recentProgress,
        settings
    ) { progressList, userSettings ->
        val today = HijriCalendarHelper.getTodayKey()
        val p = progressList.firstOrNull { it.dateKey == today } ?: return@combine 0f
        val tasbihRatio = (p.tasbihCount.toFloat() / userSettings.dailyTasbihGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
        val quranRatio = (p.quranPagesRead.toFloat() / userSettings.dailyQuranPagesGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
        val adhkarRatio = ((if (p.morningAdhkarDone) 0.5f else 0f) + (if (p.eveningAdhkarDone) 0.5f else 0f))
        ((tasbihRatio + quranRatio + adhkarRatio) / 3f).coerceIn(0f, 1f)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    init {
        startInAppSmartDhikrLoop()
    }

    private fun startInAppSmartDhikrLoop() {
        viewModelScope.launch {
            settings
                .map { it.dhikrIntervalMinutes.coerceAtLeast(15) to it.notificationsEnabled }
                .distinctUntilChanged()
                .collectLatest { (intervalMinutes, enabled) ->
                    if (!enabled) return@collectLatest
                    while (true) {
                        delay(intervalMinutes * 60_000L)
                        val latest = settings.value
                        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                        val inQuiet = latest.quietHoursEnabled && if (latest.quietStartHour <= latest.quietEndHour) {
                            hour in latest.quietStartHour until latest.quietEndHour
                        } else {
                            hour >= latest.quietStartHour || hour < latest.quietEndHour
                        }
                        if (latest.notificationsEnabled && !inQuiet && _inAppDhikrBanner.value == null) {
                            _inAppDhikrBanner.value = NoorReminderScheduler.getRandomDhikrReminder()
                        }
                    }
                }
        }
    }

    fun showPersistentDhikr(phrase: String) {
        if (phrase.isNotBlank()) {
            _inAppDhikrBanner.value = phrase
        }
    }

    fun dismissInAppBanner(context: Context? = null, markAsRead: Boolean = true) {
        _inAppDhikrBanner.value = null
        context?.let {
            NoorNotificationHelper.cancelNotification(it, 1001)
            NoorNotificationHelper.cancelNotification(it, 1099)
        }
        if (markAsRead) {
            tasbihItems.value.firstOrNull()?.let { firstItem ->
                viewModelScope.launch { repository.recordTasbihTap(firstItem) }
            }
        }
    }

    fun triggerSmartDhikrPreview(context: Context) {
        val msg = NoorReminderScheduler.getRandomDhikrReminder()
        _inAppDhikrBanner.value = msg
        NoorNotificationHelper.showNotification(
            context = context,
            channelId = NoorNotificationHelper.CHANNEL_DHIKR,
            notificationId = 1099,
            title = "منبه الذكر • رواء القرآن",
            body = msg
        )
    }

    fun getDailyAyah(): Pair<String, String> {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return SurahCatalog.dailyAyat[day % SurahCatalog.dailyAyat.size]
    }

    fun getDailyQuote(): String {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return IslamicLibrarySeedData.faithQuotes[day % IslamicLibrarySeedData.faithQuotes.size]
    }

    fun selectTasbihItem(id: Int) {
        _selectedTasbihId.value = id
    }

    fun incrementTasbih(item: TasbihDhikrEntity) {
        viewModelScope.launch { repository.recordTasbihTap(item) }
    }

    fun resetTasbih(item: TasbihDhikrEntity) {
        viewModelScope.launch { repository.resetTasbihToday(item) }
    }

    fun setTasbihTarget(item: TasbihDhikrEntity, target: Int) {
        viewModelScope.launch { repository.updateTasbihTarget(item, target) }
    }

    fun addCustomTasbih(text: String, target: Int) {
        if (text.isBlank()) return
        viewModelScope.launch { repository.addCustomTasbih(text, target) }
    }

    fun deleteCustomTasbih(item: TasbihDhikrEntity) {
        viewModelScope.launch { repository.deleteTasbihItem(item) }
    }

    fun toggleDhikrFavorite(item: DhikrEntity) {
        viewModelScope.launch { repository.toggleDhikrFavorite(item.id, !item.isFavorite) }
    }

    fun markAdhkarCategoryDone(categoryId: String) {
        viewModelScope.launch { repository.markAdhkarCompleted(categoryId) }
    }

    fun toggleHadithFavorite(item: HadithEntity) {
        viewModelScope.launch { repository.toggleHadithFavorite(item.id, !item.isFavorite) }
    }

    fun toggleDuaFavorite(item: DuaEntity) {
        viewModelScope.launch { repository.toggleDuaFavorite(item.id, !item.isFavorite) }
    }

    fun deleteBookmark(bookmark: QuranBookmarkEntity) {
        viewModelScope.launch { repository.deleteBookmark(bookmark) }
    }

    fun toggleTheme() {
        viewModelScope.launch { repository.prefs.setDarkTheme(!settings.value.darkTheme) }
    }

    fun updateUserProfile(name: String, quranGoal: Int, tasbihGoal: Int) {
        viewModelScope.launch {
            if (name.isNotBlank()) repository.prefs.setUserName(name.trim())
            repository.prefs.setDailyGoals(quranGoal.coerceIn(1, 50), tasbihGoal.coerceIn(10, 5000))
        }
    }

    fun updateTasbihFeedback(vibration: Boolean, sound: Boolean) {
        viewModelScope.launch { repository.prefs.setTasbihFeedback(vibration, sound) }
    }

    fun updateNotificationSettings(
        context: Context,
        enabled: Boolean,
        intervalMinutes: Int,
        quietEnabled: Boolean,
        quietStart: Int,
        quietEnd: Int,
        morningEvening: Boolean,
        prayerAlerts: Boolean,
        wirdAlert: Boolean
    ) {
        viewModelScope.launch {
            repository.prefs.setNotificationPreferences(
                enabled = enabled,
                intervalMinutes = intervalMinutes,
                quietEnabled = quietEnabled,
                quietStart = quietStart,
                quietEnd = quietEnd,
                morningEvening = morningEvening,
                prayerAlerts = prayerAlerts,
                wirdAlert = wirdAlert
            )
            NoorReminderScheduler.scheduleSmartReminders(
                context = context,
                enabled = enabled,
                intervalMinutes = intervalMinutes,
                morningEveningEnabled = morningEvening,
                wirdEnabled = wirdAlert
            )
        }
    }

    fun setQuranFontSize(sizeSp: Int) {
        viewModelScope.launch { repository.prefs.setQuranFontSize(sizeSp.coerceIn(18, 36)) }
    }

    // --- Admin Actions ---
    fun adminSaveDhikr(item: DhikrEntity) {
        viewModelScope.launch { repository.adminSaveDhikr(item) }
    }

    fun adminDeleteDhikr(item: DhikrEntity) {
        viewModelScope.launch { repository.adminDeleteDhikr(item) }
    }

    fun adminSaveHadith(item: HadithEntity) {
        viewModelScope.launch { repository.adminSaveHadith(item) }
    }

    fun adminDeleteHadith(item: HadithEntity) {
        viewModelScope.launch { repository.adminDeleteHadith(item) }
    }

    fun adminSaveArticle(item: LibraryArticleEntity) {
        viewModelScope.launch { repository.adminSaveArticle(item) }
    }

    fun adminDeleteArticle(item: LibraryArticleEntity) {
        viewModelScope.launch { repository.adminDeleteArticle(item) }
    }

    fun adminBroadcastNotification(context: Context, title: String, message: String) {
        viewModelScope.launch {
            repository.prefs.setAdminAnnouncement(message)
            NoorNotificationHelper.showNotification(
                context = context,
                channelId = NoorNotificationHelper.CHANNEL_ADMIN,
                notificationId = 3001,
                title = title.ifBlank { "إشعار من رواء القرآن" },
                body = message
            )
        }
    }

    fun submitContentReport(title: String, reason: String) {
        viewModelScope.launch { repository.submitReport(title, reason) }
    }

    fun resolveReport(report: ContentReportEntity, status: String) {
        viewModelScope.launch { repository.resolveReport(report, status) }
    }

    fun deleteReport(report: ContentReportEntity) {
        viewModelScope.launch { repository.deleteReport(report) }
    }

    class Factory(private val repository: NoorRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NoorViewModel(repository) as T
        }
    }
}
