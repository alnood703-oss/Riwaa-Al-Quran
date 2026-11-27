package com.example.domain

import com.example.data.model.CityPreset
import com.example.data.model.DailyPrayerTimes
import com.example.data.model.PrayerCalculationMethod
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    val calculationMethods = listOf(
        PrayerCalculationMethod(1, 4, "أم القرى — مكة المكرمة", 18.5, 0.0, ishaMinutesAfterMaghrib = 90),
        PrayerCalculationMethod(2, 3, "رابطة العالم الإسلامي", 18.0, 17.0),
        PrayerCalculationMethod(3, 5, "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
        PrayerCalculationMethod(4, 1, "جامعة العلوم الإسلامية — كراتشي", 18.0, 18.0),
        PrayerCalculationMethod(5, 2, "الجمعية الإسلامية لأمريكا الشمالية (ISNA)", 15.0, 15.0)
    )

    val cityPresets = listOf(
        CityPreset("makkah", "مكة المكرمة", "السعودية", 21.3891, 39.8579, "Asia/Riyadh"),
        CityPreset("madinah", "المدينة المنورة", "السعودية", 24.5247, 39.5692, "Asia/Riyadh"),
        CityPreset("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh"),
        CityPreset("jeddah", "جدة", "السعودية", 21.4858, 39.1925, "Asia/Riyadh"),
        CityPreset("cairo", "القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo"),
        CityPreset("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo"),
        CityPreset("dubai", "دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai"),
        CityPreset("abudhabi", "أبوظبي", "الإمارات", 24.4539, 54.3773, "Asia/Dubai"),
        CityPreset("doha", "الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar"),
        CityPreset("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait"),
        CityPreset("muscat", "مسقط", "عُمان", 23.5880, 58.3829, "Asia/Muscat"),
        CityPreset("manama", "المنامة", "البحرين", 26.2285, 50.5860, "Asia/Bahrain"),
        CityPreset("amman", "عمّان", "الأردن", 31.9454, 35.9284, "Asia/Amman"),
        CityPreset("jerusalem", "القدس الشريف", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem"),
        CityPreset("baghdad", "بغداد", "العراق", 33.3152, 44.3661, "Asia/Baghdad"),
        CityPreset("damascus", "دمشق", "سوريا", 33.5138, 36.2765, "Asia/Damascus"),
        CityPreset("beirut", "بيروت", "لبنان", 33.8938, 35.5018, "Asia/Beirut"),
        CityPreset("rabat", "الرباط", "المغرب", 34.0209, -6.8416, "Africa/Casablanca"),
        CityPreset("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, "Africa/Casablanca"),
        CityPreset("tunis", "تونس", "تونس", 36.8065, 10.1815, "Africa/Tunis"),
        CityPreset("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, "Africa/Algiers"),
        CityPreset("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, "Africa/Khartoum"),
        CityPreset("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul"),
        CityPreset("london", "لندن", "المملكة المتحدة", 51.5072, -0.1276, "Europe/London")
    )

    fun calculate(
        latitude: Double,
        longitude: Double,
        timezoneId: String,
        methodId: Int,
        cityLabel: String,
        overrideApiTimes: Map<String, String>? = null
    ): DailyPrayerTimes {
        val method = calculationMethods.find { it.id == methodId } ?: calculationMethods.first()
        val tz = TimeZone.getTimeZone(timezoneId)
        val nowCal = Calendar.getInstance(tz)

        val timesMap: Map<String, Double> = if (overrideApiTimes != null && overrideApiTimes.size >= 6) {
            mapOf(
                "Fajr" to parseTimeToHours(overrideApiTimes["Fajr"] ?: "05:00"),
                "Sunrise" to parseTimeToHours(overrideApiTimes["Sunrise"] ?: "06:20"),
                "Dhuhr" to parseTimeToHours(overrideApiTimes["Dhuhr"] ?: "12:15"),
                "Asr" to parseTimeToHours(overrideApiTimes["Asr"] ?: "15:35"),
                "Maghrib" to parseTimeToHours(overrideApiTimes["Maghrib"] ?: "18:00"),
                "Isha" to parseTimeToHours(overrideApiTimes["Isha"] ?: "19:30")
            )
        } else {
            computeAstronomicalHours(nowCal, latitude, longitude, tz, method)
        }

        val fajrH = timesMap["Fajr"] ?: 5.0
        val sunriseH = timesMap["Sunrise"] ?: 6.2
        val dhuhrH = timesMap["Dhuhr"] ?: 12.2
        val asrH = timesMap["Asr"] ?: 15.5
        val maghribH = timesMap["Maghrib"] ?: 18.0
        val ishaH = timesMap["Isha"] ?: 19.5

        val currentHours = nowCal.get(Calendar.HOUR_OF_DAY) +
            nowCal.get(Calendar.MINUTE) / 60.0 +
            nowCal.get(Calendar.SECOND) / 3600.0

        val schedule = listOf(
            "الفجر" to fajrH,
            "الشروق" to sunriseH,
            "الظهر" to dhuhrH,
            "العصر" to asrH,
            "المغرب" to maghribH,
            "العشاء" to ishaH
        )

        var nextName = "الفجر"
        var nextHour = fajrH + 24.0
        for ((name, h) in schedule) {
            if (h > currentHours) {
                nextName = name
                nextHour = h
                break
            }
        }
        val remainingSeconds = ((nextHour - currentHours) * 3600.0).toLong().coerceAtLeast(0L)

        return DailyPrayerTimes(
            fajr = formatHours(fajrH),
            sunrise = formatHours(sunriseH),
            dhuhr = formatHours(dhuhrH),
            asr = formatHours(asrH),
            maghrib = formatHours(maghribH),
            isha = formatHours(ishaH),
            nextPrayerName = nextName,
            nextPrayerTime = formatHours(nextHour % 24.0),
            remainingSeconds = remainingSeconds,
            cityLabel = cityLabel,
            hijriDate = HijriCalendarHelper.getCurrentHijriDateString(),
            gregorianDate = HijriCalendarHelper.getCurrentGregorianDateString()
        )
    }

    private fun computeAstronomicalHours(
        cal: Calendar,
        lat: Double,
        lon: Double,
        tz: TimeZone,
        method: PrayerCalculationMethod
    ): Map<String, Double> {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzHours = tz.getOffset(cal.timeInMillis) / 3600000.0

        val jd = julianDate(year, month, day) - lon / (15.0 * 24.0)
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqt = q / 15.0 - fixHour(ra)

        val dhuhr = fixHour(12.0 + tzHours - lon / 15.0 - eqt)
        val sunrise = dhuhr - sunHourAngle(lat, decl, 0.833) / 15.0
        val sunset = dhuhr + sunHourAngle(lat, decl, 0.833) / 15.0
        val fajr = dhuhr - sunHourAngle(lat, decl, method.fajrAngle) / 15.0
        val asr = dhuhr + asrHourAngle(lat, decl, 1.0) / 15.0
        val isha = if (method.ishaMinutesAfterMaghrib != null) {
            sunset + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            dhuhr + sunHourAngle(lat, decl, method.ishaAngle) / 15.0
        }

        return mapOf(
            "Fajr" to fajr,
            "Sunrise" to sunrise,
            "Dhuhr" to dhuhr,
            "Asr" to asr,
            "Maghrib" to sunset,
            "Isha" to isha
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunHourAngle(lat: Double, decl: Double, angle: Double): Double {
        val term = (-sinDeg(angle) - sinDeg(lat) * sinDeg(decl)) / (cosDeg(lat) * cosDeg(decl))
        return acosDeg(term.coerceIn(-0.999, 0.999))
    }

    private fun asrHourAngle(lat: Double, decl: Double, shadowFactor: Double): Double {
        val target = atanDeg(1.0 / (shadowFactor + tanDeg(kotlin.math.abs(lat - decl))))
        val term = (sinDeg(target) - sinDeg(lat) * sinDeg(decl)) / (cosDeg(lat) * cosDeg(decl))
        return acosDeg(term.coerceIn(-0.999, 0.999))
    }

    private fun parseTimeToHours(hhmm: String): Double {
        val clean = hhmm.substringBefore(" ").trim()
        val parts = clean.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h + m / 60.0
    }

    private fun formatHours(hoursRaw: Double): String {
        val hNorm = fixHour(hoursRaw + 0.5 / 60.0)
        val h = floor(hNorm).toInt()
        val m = floor((hNorm - h) * 60.0).toInt()
        return String.format("%02d:%02d", h % 24, m % 60)
    }

    fun formatCountdown(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0L)
        val hrs = s / 3600
        val mins = (s % 3600) / 60
        val secs = s % 60
        return String.format("%02d:%02d:%02d", hrs, mins, secs)
    }

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI
    private fun sinDeg(d: Double) = sin(degToRad(d))
    private fun cosDeg(d: Double) = cos(degToRad(d))
    private fun tanDeg(d: Double) = tan(degToRad(d))
    private fun asinDeg(x: Double) = radToDeg(asin(x))
    private fun acosDeg(x: Double) = radToDeg(acos(x))
    private fun atanDeg(x: Double) = radToDeg(atan(x))
    private fun atan2Deg(y: Double, x: Double) = radToDeg(atan2(y, x))
    private fun fixAngle(a: Double): Double {
        val v = a - 360.0 * floor(a / 360.0)
        return if (v < 0) v + 360.0 else v
    }

    private fun fixHour(h: Double): Double {
        val v = h - 24.0 * floor(h / 24.0)
        return if (v < 0) v + 24.0 else v
    }
}
