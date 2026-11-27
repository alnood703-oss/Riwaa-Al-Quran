package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.NoorUserSettings
import com.example.data.seed.SurahCatalog
import com.example.domain.HijriCalendarHelper
import com.example.domain.PrayerTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Riwa Al-Quran`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("رواء القرآن", appName)
    }

    @Test
    fun `default reminder settings use 20 minute interval and prayer alerts enabled`() {
        val defaults = NoorUserSettings()
        assertEquals(20, defaults.dhikrIntervalMinutes)
        assertTrue(defaults.notificationsEnabled)
        assertTrue(defaults.prayerAlertsEnabled)
    }

    @Test
    fun `surah catalog contains all 114 surahs`() {
        assertEquals(114, SurahCatalog.all114Surahs.size)
    }

    @Test
    fun `prayer calculator produces valid times for Makkah`() {
        val makkah = PrayerTimeCalculator.cityPresets.first()
        val times = PrayerTimeCalculator.calculate(
            latitude = makkah.latitude,
            longitude = makkah.longitude,
            timezoneId = makkah.timezoneId,
            methodId = 1,
            cityLabel = makkah.nameArabic
        )
        assertTrue(times.fajr.contains(":"))
        assertTrue(times.dhuhr.contains(":"))
        assertTrue(times.asr.contains(":"))
        assertTrue(times.maghrib.contains(":"))
        assertTrue(times.isha.contains(":"))
        assertTrue(HijriCalendarHelper.getCurrentHijriDateString().isNotBlank())
    }
}
