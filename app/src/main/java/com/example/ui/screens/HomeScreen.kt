package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DhikrEntity
import com.example.data.local.HadithEntity
import com.example.data.local.NoorUserSettings
import com.example.data.model.DailyPrayerTimes
import com.example.domain.HijriCalendarHelper
import com.example.domain.PrayerTimeCalculator
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.navigation.NoorRoutes
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldOrnamentDivider
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NightBlack

@Composable
fun HomeScreen(
    settings: NoorUserSettings,
    prayerTimes: DailyPrayerTimes,
    dailyCompletion: Float,
    streakDays: Int,
    dailyAyah: Pair<String, String>,
    dailyQuote: String,
    dailyHadith: HadithEntity?,
    dailyDhikr: DhikrEntity?,
    onNavigate: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onPreviewSmartNotification: () -> Unit
) {
    val context = LocalContext.current
    val greeting = HijriCalendarHelper.getTimeGreeting()

    ResponsiveCenteredContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Greeting & Theme Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$greeting، ${settings.userName}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${prayerTimes.hijriDate}  •  ${prayerTimes.gregorianDate}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row {
                        IconButton(
                            onClick = onPreviewSmartNotification,
                            modifier = Modifier.testTag("home_test_dhikr_notif")
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "تذكير ذكي فوري",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("home_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (settings.darkTheme) Icons.Default.Brightness7 else Icons.Default.Brightness4,
                                contentDescription = "تبديل الوضع الليلي والنهاري",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Hero Prayer Banner with Islamic Archway Image
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(NoorRoutes.PRAYER) }
                        .testTag("home_prayer_hero_card"),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_islamic),
                            contentDescription = "واجهة مواقيت الصلاة في رواء القرآن",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            NightBlack.copy(alpha = 0.45f),
                                            NightBlack.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                                .height(184.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = EmeraldDeep.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = prayerTimes.cityLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = LuxuryGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "الصلاة القادمة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = LuxuryGold
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = "صلاة ${prayerTimes.nextPrayerName}",
                                        style = MaterialTheme.typography.displayMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "الأذان الساعة ${prayerTimes.nextPrayerTime}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "المتبقي",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LuxuryGold
                                    )
                                    Text(
                                        text = PrayerTimeCalculator.formatCountdown(prayerTimes.remainingSeconds),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = LuxuryGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Mini 5 prayers strip
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MiniPrayerSlot("الفجر", prayerTimes.fajr, prayerTimes.nextPrayerName == "الفجر")
                                MiniPrayerSlot("الظهر", prayerTimes.dhuhr, prayerTimes.nextPrayerName == "الظهر")
                                MiniPrayerSlot("العصر", prayerTimes.asr, prayerTimes.nextPrayerName == "العصر")
                                MiniPrayerSlot("المغرب", prayerTimes.maghrib, prayerTimes.nextPrayerName == "المغرب")
                                MiniPrayerSlot("العشاء", prayerTimes.isha, prayerTimes.nextPrayerName == "العشاء")
                            }
                        }
                    }
                }
            }

            // Admin / Platform Welcome Announcement
            if (settings.adminAnnouncement.isNotBlank()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = settings.adminAnnouncement,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // Quick Actions Row + Prominent Quick Tasbih Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onNavigate(NoorRoutes.TASBIH) },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(54.dp)
                            .testTag("home_quick_tasbih_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.RadioButtonChecked, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("السبحة الإلكترونية", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = { onNavigate(NoorRoutes.QURAN) },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("home_continue_quran_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("متابعة الورد", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Quick Feature Shortcuts
            item {
                val shortcuts = listOf(
                    Triple("الأذكار", Icons.Default.Favorite, NoorRoutes.ADHKAR),
                    Triple("الأدعية", Icons.Default.VolunteerActivism, NoorRoutes.DUAS),
                    Triple("الأحاديث", Icons.Default.Book, NoorRoutes.HADITH),
                    Triple("الأسماء الحسنى", Icons.Default.AutoAwesome, NoorRoutes.ASMA),
                    Triple("الإنجازات", Icons.Default.EmojiEvents, NoorRoutes.ACHIEVEMENTS),
                    Triple("المواقيت", Icons.Default.AccessTime, NoorRoutes.PRAYER)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(shortcuts) { (label, icon, route) ->
                        Surface(
                            modifier = Modifier
                                .clickable { onNavigate(route) }
                                .testTag("shortcut_$route"),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(label, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Daily Goals Progress Card
            item {
                val percentInt = (dailyCompletion * 100).toInt()
                NoorLuxuryCard(
                    modifier = Modifier
                        .clickable { onNavigate(NoorRoutes.ACHIEVEMENTS) }
                        .testTag("home_daily_goals_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "إنجاز أهداف اليوم",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "سلسلة الاستمرارية: $streakDays أيام مباركة",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$percentInt%",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { dailyCompletion },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            // Daily Quranic Ayah
            item {
                NoorLuxuryCard(borderColor = LuxuryGold.copy(alpha = 0.65f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "آية اليوم القرآنية",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(onClick = { onNavigate(NoorRoutes.QURAN) }) {
                            Text("المصحف")
                        }
                    }
                    GoldOrnamentDivider()
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dailyAyah.first,
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = dailyAyah.second,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Daily Authentic Hadith
            if (dailyHadith != null) {
                item {
                    NoorLuxuryCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "حديث اليوم الموثق",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(onClick = { onNavigate(NoorRoutes.HADITH) }) {
                                Text("المزيد")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "«${dailyHadith.textArabic}»",
                            fontFamily = AmiriFontFamily,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${dailyHadith.narrator} • ${dailyHadith.source} (${dailyHadith.hadithNumber}) — ${dailyHadith.grading}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Daily Dhikr
            if (dailyDhikr != null) {
                item {
                    NoorLuxuryCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ذكر اليوم",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(onClick = { onNavigate(NoorRoutes.ADHKAR) }) {
                                Text("حصن المسلم")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = dailyDhikr.textArabic,
                            fontFamily = AmiriFontFamily,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = dailyDhikr.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Short Faith Quote
            item {
                NoorLuxuryCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FormatQuote,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = dailyQuote,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MiniPrayerSlot(name: String, time: String, isNext: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isNext) LuxuryGold.copy(alpha = 0.22f) else Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = if (isNext) LuxuryGold else Color.White.copy(alpha = 0.78f)
        )
        Text(
            text = time,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
            color = if (isNext) LuxuryGold else Color.White
        )
    }
}
