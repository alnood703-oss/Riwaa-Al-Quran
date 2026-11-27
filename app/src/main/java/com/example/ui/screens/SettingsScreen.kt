package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.NoorUserSettings
import com.example.notifications.NoorReminderScheduler
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.theme.LuxuryGold
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: NoorUserSettings,
    onToggleTheme: () -> Unit,
    onUpdateNotifications: (
        enabled: Boolean,
        intervalMinutes: Int,
        quietEnabled: Boolean,
        quietStart: Int,
        quietEnd: Int,
        morningEvening: Boolean,
        prayerAlerts: Boolean,
        wirdAlert: Boolean
    ) -> Unit,
    onPreviewSmartDhikr: () -> Unit,
    onPreviewPrayerAlarm: () -> Unit = {},
    onSetQuranFontSize: (Int) -> Unit,
    onUpdateTasbihFeedback: (Boolean, Boolean) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var notifEnabled by remember(settings.notificationsEnabled) { mutableStateOf(settings.notificationsEnabled) }
    var intervalMin by remember(settings.dhikrIntervalMinutes) { mutableIntStateOf(settings.dhikrIntervalMinutes) }
    var quietEnabled by remember(settings.quietHoursEnabled) { mutableStateOf(settings.quietHoursEnabled) }
    var quietStart by remember(settings.quietStartHour) { mutableIntStateOf(settings.quietStartHour) }
    var quietEnd by remember(settings.quietEndHour) { mutableIntStateOf(settings.quietEndHour) }
    var morningEvening by remember(settings.morningEveningAdhkarAlert) { mutableStateOf(settings.morningEveningAdhkarAlert) }
    var prayerAlerts by remember(settings.prayerAlertsEnabled) { mutableStateOf(settings.prayerAlertsEnabled) }
    var wirdAlert by remember(settings.dailyWirdAlertEnabled) { mutableStateOf(settings.dailyWirdAlertEnabled) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            Toast.makeText(context, "تم تفعيل صلاحية الإشعارات بنجاح", Toast.LENGTH_SHORT).show()
            onPreviewSmartDhikr()
        } else {
            Toast.makeText(context, "يمكنك تفعيل الإشعارات لاحقًا من إعدادات الهاتف", Toast.LENGTH_SHORT).show()
        }
    }

    fun ensureNotificationPermissionAndPreview() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        onPreviewSmartDhikr()
    }

    ResponsiveCenteredContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NoorScreenHeader(
                    title = "الإعدادات",
                    subtitle = "المظهر، منبه الذكر كل ٢٠ دقيقة، ومواعيد الصلاة",
                    onBack = onBack
                )
            }

            // Appearance
            item {
                NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("المظهر والقراءة", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "الوضع الليلي الهادئ",
                        subtitle = "ألوان الأسود الليلي والأخضر الزمردي والذهبي",
                        checked = settings.darkTheme,
                        onCheckedChange = { onToggleTheme() }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("حجم خط المصحف: ${settings.quranFontSizeSp}sp", style = MaterialTheme.typography.bodyLarge)
                    Slider(
                        value = settings.quranFontSizeSp.toFloat(),
                        onValueChange = { onSetQuranFontSize(it.roundToInt()) },
                        valueRange = 18f..34f
                    )
                }
            }

            // Smart Dhikr Reminder Settings (20 min default!)
            item {
                NoorLuxuryCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    borderColor = LuxuryGold.copy(alpha = 0.55f)
                ) {
                    Text("منبه الذكر والتنبيهات الذكية", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    SettingSwitchRow(
                        title = "تفعيل منبه الذكر والإشعارات",
                        subtitle = "يظهر الذكر حتى خارج التطبيق ويبقى حتى تضغط (لقد قرأته)",
                        checked = notifEnabled,
                        onCheckedChange = { notifEnabled = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("الفاصل الزمني لمنبه الذكر:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(15, 20, 30, 60, 120)) { mins ->
                            FilterChip(
                                selected = intervalMin == mins,
                                onClick = { intervalMin = mins },
                                label = { Text(if (mins == 20) "كل ٢٠ دقيقة (افتراضي)" else "كل $mins دقيقة") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SettingSwitchRow(
                        title = "تذكير مواقيت الصلاة الخمس",
                        subtitle = "تنبيه عند دخول وقت كل صلاة",
                        checked = prayerAlerts,
                        onCheckedChange = { prayerAlerts = it }
                    )
                    SettingSwitchRow(
                        title = "تنبيه أذكار الصباح والمساء",
                        subtitle = "تذكير لطيف صباحًا ومساءً",
                        checked = morningEvening,
                        onCheckedChange = { morningEvening = it }
                    )
                    SettingSwitchRow(
                        title = "تذكير ورد القرآن اليومي",
                        subtitle = "تنبيه يومي لمواصلة الختمة",
                        checked = wirdAlert,
                        onCheckedChange = { wirdAlert = it }
                    )
                    SettingSwitchRow(
                        title = "ساعات الهدوء (النوم / الدراسة)",
                        subtitle = "إيقاف منبه الذكر بين الساعة $quietStart:00 و $quietEnd:00",
                        checked = quietEnabled,
                        onCheckedChange = { quietEnabled = it }
                    )
                    if (quietEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { quietStart = (quietStart + 1) % 24 },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("بداية الهدوء: $quietStart:00")
                            }
                            OutlinedButton(
                                onClick = { quietEnd = (quietEnd + 1) % 24 },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("نهاية الهدوء: $quietEnd:00")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onUpdateNotifications(
                                    notifEnabled,
                                    intervalMin,
                                    quietEnabled,
                                    quietStart,
                                    quietEnd,
                                    morningEvening,
                                    prayerAlerts,
                                    wirdAlert
                                )
                                Toast.makeText(context, "تم حفظ إعدادات المنبه والإشعارات", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f).testTag("settings_save_notifications")
                        ) {
                            Text("حفظ الإعدادات")
                        }
                        OutlinedButton(
                            onClick = { ensureNotificationPermissionAndPreview() },
                            modifier = Modifier.weight(1f).testTag("settings_preview_dhikr")
                        ) {
                            Text("معاينة منبه الذكر")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onPreviewPrayerAlarm,
                        modifier = Modifier.fillMaxWidth().testTag("settings_preview_prayer")
                    ) {
                        Text("تجربة منبه الصلاة الآن")
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        !NoorReminderScheduler.hasExactAlarmPermission(context)
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth().testTag("settings_exact_alarm_permission")
                        ) {
                            Text("تفعيل المنبه الدقيق خارج التطبيق")
                        }
                    }
                }
            }

            // Tasbih Feedback
            item {
                NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("إعدادات السبحة الإلكترونية", style = MaterialTheme.typography.titleLarge)
                    SettingSwitchRow(
                        title = "الاهتزاز عند التسبيح",
                        subtitle = "استجابة لمسية لطيفة عند كل ضغطة",
                        checked = settings.tasbihVibration,
                        onCheckedChange = { onUpdateTasbihFeedback(it, settings.tasbihSound) }
                    )
                    SettingSwitchRow(
                        title = "صوت التسبيح الخفيف",
                        subtitle = "نغمة هادئة عند الضغط على السبحة",
                        checked = settings.tasbihSound,
                        onCheckedChange = { onUpdateTasbihFeedback(settings.tasbihVibration, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
