package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DhikrEntity
import com.example.data.seed.AdhkarSeedData
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.components.copyIslamicText
import com.example.ui.components.shareIslamicText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SemanticSuccess

@Composable
fun AdhkarScreen(
    adhkarList: List<DhikrEntity>,
    onToggleFavorite: (DhikrEntity) -> Unit,
    onCategoryCompleted: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedCategoryId by remember { mutableStateOf("morning") }
    val remainingMap = remember { mutableStateMapOf<Int, Int>() }

    val filtered = remember(adhkarList, selectedCategoryId) {
        if (selectedCategoryId == "favorites") {
            adhkarList.filter { it.isFavorite }
        } else {
            adhkarList.filter { it.categoryId == selectedCategoryId }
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
                    title = "مكتبة الأذكار",
                    subtitle = "حصن المسلم اليومي من الكتاب والسنة"
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == "favorites",
                            onClick = { selectedCategoryId = "favorites" },
                            label = { Text("المفضلة") }
                        )
                    }
                    items(AdhkarSeedData.categories) { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text(cat.title) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = "لا توجد أذكار في هذا القسم حاليًا.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { dhikr ->
                    val remaining = remainingMap[dhikr.id] ?: dhikr.repeatCount
                    val isDone = remaining <= 0

                    NoorLuxuryCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        borderColor = if (isDone) SemanticSuccess.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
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
                                    text = "التكرار: ${dhikr.repeatCount} • ${dhikr.grading}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { onToggleFavorite(dhikr) },
                                    modifier = Modifier.testTag("dhikr_fav_${dhikr.id}")
                                ) {
                                    Icon(
                                        imageVector = if (dhikr.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "حفظ في المفضلة",
                                        tint = if (dhikr.isFavorite) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { copyIslamicText(context, clipboard, dhikr.textArabic) }
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "نسخ الذكر")
                                }
                                IconButton(
                                    onClick = { shareIslamicText(context, "ذكر من رواء القرآن", "${dhikr.textArabic}\n(${dhikr.source})") }
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "مشاركة الذكر")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dhikr.textArabic,
                            fontFamily = AmiriFontFamily,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dhikr.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "المصدر: ${dhikr.source}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val next = (remaining - 1).coerceAtLeast(0)
                                remainingMap[dhikr.id] = next
                                if (next == 0) {
                                    val allDone = filtered.all { (remainingMap[it.id] ?: it.repeatCount) <= 0 }
                                    if (allDone) onCategoryCompleted(selectedCategoryId)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dhikr_tap_${dhikr.id}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDone) SemanticSuccess else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            if (isDone) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تم الترديد بحمد الله", fontWeight = FontWeight.Bold)
                            } else {
                                Text("تم الترديد (المتبقي: $remaining)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
