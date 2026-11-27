package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import com.example.data.local.DuaEntity
import com.example.data.seed.DuaSeedData
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.components.copyIslamicText
import com.example.ui.components.shareIslamicText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LuxuryGold

@Composable
fun DuasScreen(
    duas: List<DuaEntity>,
    onToggleFavorite: (DuaEntity) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedCategory by remember { mutableStateOf("all") }
    var query by remember { mutableStateOf("") }

    val filtered = remember(duas, selectedCategory, query) {
        duas.filter { item ->
            val catOk = when (selectedCategory) {
                "all" -> true
                "fav" -> item.isFavorite
                else -> item.categoryId == selectedCategory
            }
            val qOk = query.isBlank() || item.title.contains(query) || item.textArabic.contains(query)
            catOk && qOk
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
                    title = "مكتبة الأدعية",
                    subtitle = "جوامع الدعاء من القرآن الكريم والسنة النبوية",
                    onBack = onBack
                )
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("ابحث في الأدعية") },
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
                        FilterChip(selected = selectedCategory == "all", onClick = { selectedCategory = "all" }, label = { Text("الكل") })
                    }
                    item {
                        FilterChip(selected = selectedCategory == "fav", onClick = { selectedCategory = "fav" }, label = { Text("المفضلة") })
                    }
                    items(DuaSeedData.categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.id,
                            onClick = { selectedCategory = cat.id },
                            label = { Text(cat.title) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { dua ->
                NoorLuxuryCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    borderColor = LuxuryGold.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dua.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            IconButton(onClick = { onToggleFavorite(dua) }) {
                                Icon(
                                    imageVector = if (dua.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "حفظ الدعاء",
                                    tint = if (dua.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { copyIslamicText(context, clipboard, dua.textArabic) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "نسخ الدعاء")
                            }
                            IconButton(onClick = { shareIslamicText(context, dua.title, "${dua.textArabic}\n(${dua.source})") }) {
                                Icon(Icons.Default.Share, contentDescription = "مشاركة الدعاء")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dua.textArabic,
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "المصدر: ${dua.source}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
