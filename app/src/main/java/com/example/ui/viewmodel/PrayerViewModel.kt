package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.NoorUserSettings
import com.example.data.model.CityPreset
import com.example.data.model.DailyPrayerTimes
import com.example.data.repository.NoorRepository
import com.example.domain.PrayerTimeCalculator
import com.example.notifications.NoorNotificationHelper
import com.example.notifications.NoorReminderScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.TimeZone

class PrayerViewModel(
    private val repository: NoorRepository,
    private val appContext: Context
) : ViewModel() {

    val settings: StateFlow<NoorUserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NoorUserSettings())

    private val _prayerTimes = MutableStateFlow(
        PrayerTimeCalculator.calculate(
            latitude = 21.3891,
            longitude = 39.8579,
            timezoneId = "Asia/Riyadh",
            methodId = 1,
            cityLabel = "مكة المكرمة"
        )
    )
    val prayerTimes: StateFlow<DailyPrayerTimes> = _prayerTimes.asStateFlow()

    private val _activePrayerAlert = MutableStateFlow<String?>(null)
    val activePrayerAlert: StateFlow<String?> = _activePrayerAlert.asStateFlow()

    private var cachedApiTimes: Map<String, String>? = null
    private var lastFetchKey: String = ""
    private var lastAlertedPrayer: String = ""

    init {
        observeSettingsAndTick()
    }

    private fun observeSettingsAndTick() {
        viewModelScope.launch {
            settings.collectLatest { s ->
                val fetchKey = "${s.latitude}_${s.longitude}_${s.calculationMethodId}"
                if (fetchKey != lastFetchKey) {
                    lastFetchKey = fetchKey
                    val method = PrayerTimeCalculator.calculationMethods
                        .find { it.id == s.calculationMethodId }
                        ?: PrayerTimeCalculator.calculationMethods.first()
                    cachedApiTimes = repository.fetchAlAdhanTimes(
                        latitude = s.latitude,
                        longitude = s.longitude,
                        methodId = method.alAdhanMethodId
                    )
                }

                val initialCalc = PrayerTimeCalculator.calculate(
                    latitude = s.latitude,
                    longitude = s.longitude,
                    timezoneId = s.timezoneId,
                    methodId = s.calculationMethodId,
                    cityLabel = s.customCityName,
                    overrideApiTimes = cachedApiTimes
                )
                _prayerTimes.value = initialCalc
                NoorReminderScheduler.schedulePrayerAlarms(
                    context = appContext,
                    enabled = s.notificationsEnabled && s.prayerAlertsEnabled,
                    prayerTimes = initialCalc
                )

                while (true) {
                    val calc = PrayerTimeCalculator.calculate(
                        latitude = s.latitude,
                        longitude = s.longitude,
                        timezoneId = s.timezoneId,
                        methodId = s.calculationMethodId,
                        cityLabel = s.customCityName,
                        overrideApiTimes = cachedApiTimes
                    )
                    _prayerTimes.value = calc

                    if (s.notificationsEnabled && s.prayerAlertsEnabled &&
                        calc.remainingSeconds in 1L..30L &&
                        calc.nextPrayerName != lastAlertedPrayer
                    ) {
                        lastAlertedPrayer = calc.nextPrayerName
                        _activePrayerAlert.value = "اقترب موعد صلاة ${calc.nextPrayerName} (${calc.nextPrayerTime})"
                        NoorNotificationHelper.showNotification(
                            context = appContext,
                            channelId = NoorNotificationHelper.CHANNEL_PRAYER,
                            notificationId = 2055,
                            title = "تذكير بموعد الصلاة • رواء القرآن",
                            body = "اقترب موعد صلاة ${calc.nextPrayerName} الساعة ${calc.nextPrayerTime}"
                        )
                    }
                    delay(1000L)
                }
            }
        }
    }

    fun triggerPrayerAlarmPreview(context: Context) {
        val current = _prayerTimes.value
        val msg = "حان موعد صلاة ${current.nextPrayerName} (${current.nextPrayerTime}) — حيّ على الصلاة"
        _activePrayerAlert.value = msg
        NoorNotificationHelper.showNotification(
            context = context,
            channelId = NoorNotificationHelper.CHANNEL_PRAYER,
            notificationId = 2055,
            title = "منبه الصلاة • صلاة ${current.nextPrayerName}",
            body = msg
        )
    }

    fun dismissPrayerAlert() {
        _activePrayerAlert.value = null
        NoorNotificationHelper.cancelNotification(appContext, 2055)
    }

    fun selectCity(city: CityPreset) {
        viewModelScope.launch {
            repository.prefs.setLocation(
                cityId = city.id,
                cityName = "${city.nameArabic}، ${city.countryArabic}",
                lat = city.latitude,
                lon = city.longitude,
                timezoneId = city.timezoneId
            )
        }
    }

    fun setGpsCoordinates(latitude: Double, longitude: Double, label: String = "موقعك الحالي (GPS)") {
        viewModelScope.launch {
            repository.prefs.setLocation(
                cityId = "gps",
                cityName = label,
                lat = latitude,
                lon = longitude,
                timezoneId = TimeZone.getDefault().id
            )
        }
    }

    fun selectCalculationMethod(methodId: Int) {
        viewModelScope.launch {
            repository.prefs.setCalculationMethod(methodId)
        }
    }

    class Factory(
        private val repository: NoorRepository,
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrayerViewModel(repository, context.applicationContext) as T
        }
    }
}
