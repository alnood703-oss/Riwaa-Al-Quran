package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.LibraryArticleEntity
import com.example.data.seed.IslamicLibrarySeedData
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LuxuryGold

@Composable
fun LibraryScreen(
    articles: List<LibraryArticleEntity>,
    onBack: (() -> Unit)? = null
) {
    val sections = listOf(
        "PROPHET_STORY" to "قصص الأنبياء",
        "SEERAH" to "السيرة النبوية",
        "RUQYAH" to "الرقية الشرعية",
        "FATWA" to "فتاوى موثوقة",
        "EVENTS" to "المناسبات الهجرية",
        "KIDS" to "ركن الأطفال",
        "FAQ" to "الأسئلة الشائعة"
    )
    var selectedSection by remember { mutableStateOf("PROPHET_STORY") }
    val kidsProgress = remember { mutableStateMapOf<String, Int>() }

    ResponsiveCenteredContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NoorScreenHeader(
                    title = "المكتبة الإسلامية",
                    subtitle = "قصص الأنبياء، السيرة، الرقية، الفتاوى، وركن الأطفال",
                    onBack = onBack
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(sections) { (key, label) ->
                        FilterChip(
                            selected = selectedSection == key,
                            onClick = { selectedSection = key },
                            label = { Text(label) }
                        )
                    }
                }
            }

            when (selectedSection) {
                "EVENTS" -> {
                    items(IslamicLibrarySeedData.islamicEvents) { ev ->
                        NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ev.title, style = MaterialTheme.typography.titleLarge)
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
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(ev.description, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                "KIDS" -> {
                    items(IslamicLibrarySeedData.kidsLessons, key = { it.id }) { lesson ->
                        val count = kidsProgress[lesson.id] ?: 0
                        NoorLuxuryCard(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            borderColor = LuxuryGold.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(lesson.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        lesson.type,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                lesson.textArabic,
                                fontFamily = AmiriFontFamily,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(lesson.explanation, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { kidsProgress[lesson.id] = count + 1 },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (count >= lesson.repeatCount) "أحسنت يا بطل! (تم الحفظ $count مرات)"
                                    else "ردّدتُها ($count / ${lesson.repeatCount})"
                                )
                            }
                        }
                    }
                }

                "FAQ" -> {
                    items(IslamicLibrarySeedData.faqs) { faq ->
                        NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(faq.question, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(faq.answer, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                else -> {
                    val filtered = articles.filter { it.sectionType == selectedSection }
                    items(filtered, key = { it.id }) { article ->
                        NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(article.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            if (article.subtitle.isNotBlank()) {
                                Text(
                                    article.subtitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(article.content, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "المصدر: ${article.source}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
