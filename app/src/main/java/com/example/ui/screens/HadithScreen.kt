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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.local.HadithEntity
import com.example.data.seed.HadithSeedData
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.components.copyIslamicText
import com.example.ui.components.shareIslamicText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LuxuryGold

@Composable
fun HadithScreen(
    hadiths: List<HadithEntity>,
    onToggleFavorite: (HadithEntity) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedTopic by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(hadiths, selectedTopic, searchQuery) {
        hadiths.filter { item ->
            val topicOk = when (selectedTopic) {
                "الكل" -> true
                "المفضلة" -> item.isFavorite
                else -> item.topic == selectedTopic
            }
            val queryOk = searchQuery.isBlank() ||
                item.textArabic.contains(searchQuery) ||
                item.narrator.contains(searchQuery) ||
                item.explanation.contains(searchQuery)
            topicOk && queryOk
        }
    }

    ResponsiveCenteredContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NoorScreenHeader(
                    title = "الأحاديث النبوية",
                    subtitle = "أحاديث صحيحة موثقة من البخاري ومسلم والسنن",
                    onBack = onBack
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("ابحث في الأحاديث أو الراوي") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedTopic == "المفضلة",
                            onClick = { selectedTopic = "المفضلة" },
                            label = { Text("المفضلة") }
                        )
                    }
                    items(HadithSeedData.topics) { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = { selectedTopic = topic },
                            label = { Text(topic) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { hadith ->
                NoorLuxuryCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    borderColor = LuxuryGold.copy(alpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                "${hadith.topic} • ${hadith.grading}",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Row {
                            IconButton(onClick = { onToggleFavorite(hadith) }) {
                                Icon(
                                    imageVector = if (hadith.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "حفظ الحديث",
                                    tint = if (hadith.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { copyIslamicText(context, clipboard, hadith.textArabic) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "نسخ")
                            }
                            IconButton(onClick = {
                                shareIslamicText(
                                    context,
                                    "حديث نبوي",
                                    "«${hadith.textArabic}»\nالراوي: ${hadith.narrator} | ${hadith.source} (${hadith.hadithNumber})"
                                )
                            }) {
                                Icon(Icons.Default.Share, contentDescription = "مشاركة")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "«${hadith.textArabic}»",
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "الراوي: ${hadith.narrator}  •  المصدر: ${hadith.source} (رقم ${hadith.hadithNumber})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = hadith.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
