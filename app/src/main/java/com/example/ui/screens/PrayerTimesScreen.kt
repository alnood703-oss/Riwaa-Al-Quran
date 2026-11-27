package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.NoorUserSettings
import com.example.data.model.CityPreset
import com.example.data.model.DailyPrayerTimes
import com.example.data.seed.IslamicLibrarySeedData
import com.example.domain.PrayerTimeCalculator
import com.example.notifications.NoorNotificationHelper
import com.example.notifications.NoorReminderScheduler
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.theme.LuxuryGold
import com.google.android.gms.location.LocationServices

@Composable
fun PrayerTimesScreen(
    settings: NoorUserSettings,
    prayerTimes: DailyPrayerTimes,
    onSelectCity: (CityPreset) -> Unit,
    onGpsCoordinates: (Double, Double) -> Unit,
    onSelectMethod: (Int) -> Unit,
    onTogglePrayerAlerts: (Boolean) -> Unit,
    onTestPrayerAlarm: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var showCityDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }

    @SuppressLint("MissingPermission")
    fun fetchGpsLocation() {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                onGpsCoordinates(loc.latitude, loc.longitude)
                Toast.makeText(context, "تم تحديث مواقيت الصلاة حسب موقعك الجغرافي", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "تعذر تحديد الإحداثيات حاليًا، يمكنك اختيار المدينة يدويًا", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(context, "تعذر الوصول للموقع الجغرافي", Toast.LENGTH_SHORT).show()
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchGpsLocation()
        } else {
            Toast.makeText(context, "يمكنك اختيار مدينتك يدويًا لعرض المواقيت الدقيقة", Toast.LENGTH_SHORT).show()
        }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onTestPrayerAlarm()
        } else {
            Toast.makeText(context, "فعّل صلاحية الإشعارات ليظهر منبه الصلاة خارج التطبيق", Toast.LENGTH_SHORT).show()
        }
    }

    val activeMethod = PrayerTimeCalculator.calculationMethods.find { it.id == settings.calculationMethodId }
        ?: PrayerTimeCalculator.calculationMethods.first()

    ResponsiveCenteredContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NoorScreenHeader(
                    title = "مواقيت الصلاة",
                    subtitle = "${prayerTimes.hijriDate}  •  ${prayerTimes.gregorianDate}",
                    onBack = onBack
                )
            }

            // Next Prayer Countdown Card
            item {
                NoorLuxuryCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    borderColor = LuxuryGold.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("الصلاة القادمة", style = MaterialTheme.typography.labelLarge, color = LuxuryGold)
                            Text(
                                "صلاة ${prayerTimes.nextPrayerName}",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "الموقع: ${prayerTimes.cityLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = LuxuryGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                PrayerTimeCalculator.formatCountdown(prayerTimes.remainingSeconds),
                                style = MaterialTheme.typography.headlineMedium,
                                color = LuxuryGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "الأذان ${prayerTimes.nextPrayerTime}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // GPS + Manual City + Method Buttons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) fetchGpsLocation()
                            else locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        modifier = Modifier.weight(1f).testTag("prayer_gps_button")
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تحديد تلقائي")
                    }
                    OutlinedButton(
                        onClick = { showCityDialog = true },
                        modifier = Modifier.weight(1f).testTag("prayer_city_button")
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("اختيار المدينة")
                    }
                }
            }

            // 5 Prayers + Sunrise
            item {
                val prayers = listOf(
                    "الفجر" to prayerTimes.fajr,
                    "الشروق" to prayerTimes.sunrise,
                    "الظهر" to prayerTimes.dhuhr,
                    "العصر" to prayerTimes.asr,
                    "المغرب" to prayerTimes.maghrib,
                    "العشاء" to prayerTimes.isha
                )
                NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    prayers.forEachIndexed { idx, (name, time) ->
                        val isNext = name == prayerTimes.nextPrayerName
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surface,
                            border = if (isNext) BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.6f)) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    time,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (idx < prayers.lastIndex) Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            // Calculation Method & Pre-Prayer Alerts
            item {
                NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMethodDialog = true },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("طريقة الحساب المعتمدة", style = MaterialTheme.typography.titleMedium)
                            Text(
                                activeMethod.nameArabic,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        TextButton(onClick = { showMethodDialog = true }) {
                            Text("تغيير")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("منبه الصلوات الخمس", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "ينبهك بالصوت والإشعار حتى خارج التطبيق",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.prayerAlertsEnabled,
                            onCheckedChange = onTogglePrayerAlerts
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !NoorNotificationHelper.hasNotificationPermission(context)
                            ) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onTestPrayerAlarm()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("test_prayer_alarm_button")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تجربة منبه الصلاة الآن")
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        !NoorReminderScheduler.hasExactAlarmPermission(context)
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("تفعيل دقة المنبه في الخلفية من إعدادات النظام")
                        }
                    }
                }
            }

            // Hijri Events Calendar Preview
            item {
                NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("التقويم الهجري والمناسبات الإسلامية", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    IslamicLibrarySeedData.islamicEvents.take(4).forEach { ev ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ev.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    ev.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    ev.hijriDateLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("اختر المدينة") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(PrayerTimeCalculator.cityPresets) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city)
                                    showCityDialog = false
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(city.nameArabic, style = MaterialTheme.typography.titleMedium)
                            Text(city.countryArabic, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) { Text("إغلاق") }
            }
        )
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text("طريقة حساب مواقيت الصلاة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrayerTimeCalculator.calculationMethods.forEach { method ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectMethod(method.id)
                                    showMethodDialog = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (method.id == settings.calculationMethodId)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                method.nameArabic,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMethodDialog = false }) { Text("إغلاق") }
            }
        )
    }
}
