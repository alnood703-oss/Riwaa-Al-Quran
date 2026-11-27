package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_preferences")

data class NoorUserSettings(
    val userName: String = "ضيف رواء القرآن",
    val darkTheme: Boolean = true,
    val eyeComfortReading: Boolean = false,
    val quranFontSizeSp: Int = 24,
    val dailyQuranPagesGoal: Int = 4,
    val dailyTasbihGoal: Int = 100,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val completedSurahsCount: Int = 0,
    val selectedReciterId: String = "ar.alafasy",
    val selectedCityId: String = "makkah",
    val customCityName: String = "مكة المكرمة",
    val latitude: Double = 21.3891,
    val longitude: Double = 39.8579,
    val timezoneId: String = "Asia/Riyadh",
    val calculationMethodId: Int = 4, // Umm al-Qura
    val notificationsEnabled: Boolean = true,
    val dhikrIntervalMinutes: Int = 20,
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 5,
    val morningEveningAdhkarAlert: Boolean = true,
    val prayerAlertsEnabled: Boolean = true,
    val dailyWirdAlertEnabled: Boolean = true,
    val tasbihVibration: Boolean = true,
    val tasbihSound: Boolean = true,
    val adminAnnouncement: String = "مرحبًا بك في منصة رواء القرآن — اللَّهُمَّ اجْعَلِ الْقُرْآنَ رَبِيعَ قُلُوبِنَا"
)

class NoorPreferencesDataStore(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val EYE_COMFORT = booleanPreferencesKey("eye_comfort")
        val QURAN_FONT_SIZE = intPreferencesKey("quran_font_size")
        val DAILY_QURAN_GOAL = intPreferencesKey("daily_quran_goal")
        val DAILY_TASBIH_GOAL = intPreferencesKey("daily_tasbih_goal")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val COMPLETED_SURAHS = intPreferencesKey("completed_surahs")
        val SELECTED_RECITER = stringPreferencesKey("selected_reciter")
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val CUSTOM_CITY_NAME = stringPreferencesKey("custom_city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val CALC_METHOD = intPreferencesKey("calc_method")
        val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
        val DHIKR_INTERVAL = intPreferencesKey("dhikr_interval")
        val QUIET_ENABLED = booleanPreferencesKey("quiet_enabled")
        val QUIET_START = intPreferencesKey("quiet_start")
        val QUIET_END = intPreferencesKey("quiet_end")
        val MORNING_EVENING_ALERT = booleanPreferencesKey("morning_evening_alert")
        val PRAYER_ALERTS = booleanPreferencesKey("prayer_alerts")
        val WIRD_ALERT = booleanPreferencesKey("wird_alert")
        val TASBIH_VIBRATION = booleanPreferencesKey("tasbih_vibration")
        val TASBIH_SOUND = booleanPreferencesKey("tasbih_sound")
        val ADMIN_ANNOUNCEMENT = stringPreferencesKey("admin_announcement")
    }

    val settingsFlow: Flow<NoorUserSettings> = context.dataStore.data.map { prefs ->
        NoorUserSettings(
            userName = prefs[Keys.USER_NAME] ?: "ضيف رواء القرآن",
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            eyeComfortReading = prefs[Keys.EYE_COMFORT] ?: false,
            quranFontSizeSp = prefs[Keys.QURAN_FONT_SIZE] ?: 24,
            dailyQuranPagesGoal = prefs[Keys.DAILY_QURAN_GOAL] ?: 4,
            dailyTasbihGoal = prefs[Keys.DAILY_TASBIH_GOAL] ?: 100,
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            completedSurahsCount = prefs[Keys.COMPLETED_SURAHS] ?: 0,
            selectedReciterId = prefs[Keys.SELECTED_RECITER] ?: "ar.alafasy",
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: "makkah",
            customCityName = prefs[Keys.CUSTOM_CITY_NAME] ?: "مكة المكرمة",
            latitude = prefs[Keys.LATITUDE] ?: 21.3891,
            longitude = prefs[Keys.LONGITUDE] ?: 39.8579,
            timezoneId = prefs[Keys.TIMEZONE_ID] ?: "Asia/Riyadh",
            calculationMethodId = prefs[Keys.CALC_METHOD] ?: 4,
            notificationsEnabled = prefs[Keys.NOTIF_ENABLED] ?: true,
            dhikrIntervalMinutes = prefs[Keys.DHIKR_INTERVAL] ?: 20,
            quietHoursEnabled = prefs[Keys.QUIET_ENABLED] ?: true,
            quietStartHour = prefs[Keys.QUIET_START] ?: 23,
            quietEndHour = prefs[Keys.QUIET_END] ?: 5,
            morningEveningAdhkarAlert = prefs[Keys.MORNING_EVENING_ALERT] ?: true,
            prayerAlertsEnabled = prefs[Keys.PRAYER_ALERTS] ?: true,
            dailyWirdAlertEnabled = prefs[Keys.WIRD_ALERT] ?: true,
            tasbihVibration = prefs[Keys.TASBIH_VIBRATION] ?: true,
            tasbihSound = prefs[Keys.TASBIH_SOUND] ?: true,
            adminAnnouncement = prefs[Keys.ADMIN_ANNOUNCEMENT]
                ?: "مرحبًا بك في منصة رواء القرآن — اللَّهُمَّ اجْعَلِ الْقُرْآنَ رَبِيعَ قُلُوبِنَا"
        )
    }

    suspend fun updateSettings(transform: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.dataStore.edit { transform(it) }
    }

    suspend fun setUserName(name: String) = context.dataStore.edit { it[Keys.USER_NAME] = name }
    suspend fun setDarkTheme(enabled: Boolean) = context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    suspend fun setEyeComfort(enabled: Boolean) = context.dataStore.edit { it[Keys.EYE_COMFORT] = enabled }
    suspend fun setQuranFontSize(sizeSp: Int) = context.dataStore.edit { it[Keys.QURAN_FONT_SIZE] = sizeSp }
    suspend fun setDailyGoals(quranPages: Int, tasbihTarget: Int) = context.dataStore.edit {
        it[Keys.DAILY_QURAN_GOAL] = quranPages
        it[Keys.DAILY_TASBIH_GOAL] = tasbihTarget
    }

    suspend fun setLastRead(surah: Int, ayah: Int) = context.dataStore.edit {
        it[Keys.LAST_READ_SURAH] = surah
        it[Keys.LAST_READ_AYAH] = ayah
    }

    suspend fun setCompletedSurahsCount(count: Int) = context.dataStore.edit {
        it[Keys.COMPLETED_SURAHS] = count.coerceIn(0, 114)
    }

    suspend fun setReciter(reciterId: String) = context.dataStore.edit {
        it[Keys.SELECTED_RECITER] = reciterId
    }

    suspend fun setLocation(
        cityId: String,
        cityName: String,
        lat: Double,
        lon: Double,
        timezoneId: String
    ) = context.dataStore.edit {
        it[Keys.SELECTED_CITY_ID] = cityId
        it[Keys.CUSTOM_CITY_NAME] = cityName
        it[Keys.LATITUDE] = lat
        it[Keys.LONGITUDE] = lon
        it[Keys.TIMEZONE_ID] = timezoneId
    }

    suspend fun setCalculationMethod(methodId: Int) = context.dataStore.edit {
        it[Keys.CALC_METHOD] = methodId
    }

    suspend fun setNotificationPreferences(
        enabled: Boolean,
        intervalMinutes: Int,
        quietEnabled: Boolean,
        quietStart: Int,
        quietEnd: Int,
        morningEvening: Boolean,
        prayerAlerts: Boolean,
        wirdAlert: Boolean
    ) = context.dataStore.edit {
        it[Keys.NOTIF_ENABLED] = enabled
        it[Keys.DHIKR_INTERVAL] = intervalMinutes
        it[Keys.QUIET_ENABLED] = quietEnabled
        it[Keys.QUIET_START] = quietStart
        it[Keys.QUIET_END] = quietEnd
        it[Keys.MORNING_EVENING_ALERT] = morningEvening
        it[Keys.PRAYER_ALERTS] = prayerAlerts
        it[Keys.WIRD_ALERT] = wirdAlert
    }

    suspend fun setTasbihFeedback(vibration: Boolean, sound: Boolean) = context.dataStore.edit {
        it[Keys.TASBIH_VIBRATION] = vibration
        it[Keys.TASBIH_SOUND] = sound
    }

    suspend fun setAdminAnnouncement(message: String) = context.dataStore.edit {
        it[Keys.ADMIN_ANNOUNCEMENT] = message
    }
}
