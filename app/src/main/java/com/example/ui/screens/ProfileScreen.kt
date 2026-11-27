package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyProgressEntity
import com.example.data.local.DhikrEntity
import com.example.data.local.DuaEntity
import com.example.data.local.HadithEntity
import com.example.data.local.NoorUserSettings
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.TasbihDhikrEntity
import com.example.data.seed.SurahCatalog
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.theme.LuxuryGold

@Composable
fun ProfileScreen(
    settings: NoorUserSettings,
    tasbihItems: List<TasbihDhikrEntity>,
    favoriteAdhkar: List<DhikrEntity>,
    favoriteHadiths: List<HadithEntity>,
    favoriteDuas: List<DuaEntity>,
    bookmarks: List<QuranBookmarkEntity>,
    recentProgress: List<DailyProgressEntity>,
    onUpdateProfile: (String, Int, Int) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var nameInput by remember(settings.userName) { mutableStateOf(settings.userName) }
    var quranGoalInput by remember(settings.dailyQuranPagesGoal) { mutableStateOf(settings.dailyQuranPagesGoal.toString()) }
    var tasbihGoalInput by remember(settings.dailyTasbihGoal) { mutableStateOf(settings.dailyTasbihGoal.toString()) }

    val totalTasbih = tasbihItems.sumOf { it.totalCount }
    val totalPagesRead = recentProgress.sumOf { it.quranPagesRead }
    val lastSurahName = SurahCatalog.all114Surahs.find { it.number == settings.lastReadSurah }?.nameArabic ?: "الفاتحة"

    ResponsiveCenteredContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NoorScreenHeader(
                    title = "الملف الشخصي",
                    subtitle = "إدارة الأهداف اليومية والمحفوظات وسجل الطاعات",
                    onBack = onBack
                )
            }

            // Profile Card & Local Persistence Info
            item {
                NoorLuxuryCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    borderColor = LuxuryGold.copy(alpha = 0.5f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("بياناتك وتقدمك", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "تُحفظ بياناتك وتقدمك ومفضلتك محليًا بأمان على هذا الجهاز.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("الاسم المعروض") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = quranGoalInput,
                            onValueChange = { quranGoalInput = it.filter { c -> c.isDigit() } },
                            label = { Text("هدف الصفحات يوميًا") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = tasbihGoalInput,
                            onValueChange = { tasbihGoalInput = it.filter { c -> c.isDigit() } },
                            label = { Text("هدف التسبيح يوميًا") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onUpdateProfile(
                                nameInput,
                                quranGoalInput.toIntOrNull() ?: 4,
                                tasbihGoalInput.toIntOrNull() ?: 100
                            )
                            Toast.makeText(context, "تم حفظ الملف الشخصي والأهداف", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_save_button")
                    ) {
                        Text("حفظ التغييرات")
                    }
                }
            }

            // Summary Stats
            item {
                NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("ملخص التقدم", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    StatLine("إجمالي التسبيحات المسجلة", "$totalTasbih تسبيحة")
                    StatLine("إجمالي صفحات القرآن المسجلة", "$totalPagesRead صفحة")
                    StatLine("آخر موضع قراءة", "$lastSurahName • آية ${settings.lastReadAyah}")
                    StatLine("السور المكتملة في الختمة", "${settings.completedSurahsCount} / ١١٤ سورة")
                }
            }

            // Saved Favorites Summary
            item {
                NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("المفضلة والعلامات المرجعية", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    StatLine("الأذكار المفضلة", "${favoriteAdhkar.size}")
                    StatLine("الأحاديث المفضلة", "${favoriteHadiths.size}")
                    StatLine("الأدعية المفضلة", "${favoriteDuas.size}")
                    StatLine("آيات القرآن المحفوظة", "${bookmarks.size}")
                }
            }

            if (bookmarks.isNotEmpty()) {
                items(bookmarks.take(5), key = { it.id }) { bm ->
                    NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${bm.surahName} • آية ${bm.ayahNumber}", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(bm.ayahText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
