package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyProgressEntity
import com.example.data.model.BadgeItem
import com.example.data.model.ChallengeItem
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.SemanticSuccess

@Composable
fun AchievementsScreen(
    challenges: List<ChallengeItem>,
    badges: List<BadgeItem>,
    streakDays: Int,
    recentProgress: List<DailyProgressEntity>,
    onBack: (() -> Unit)? = null
) {
    val weeklyTasbih = recentProgress.take(7).sumOf { it.tasbihCount }
    val weeklyQuranPages = recentProgress.take(7).sumOf { it.quranPagesRead }

    ResponsiveCenteredContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NoorScreenHeader(
                    title = "التحديات والإنجازات",
                    subtitle = "تحفيز شخصي هادئ للمداومة على الطاعات",
                    onBack = onBack
                )
            }

            // Streak & Weekly Summary Card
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(LuxuryGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "سلسلة الاستمرارية",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LuxuryGold
                                )
                                Text(
                                    "$streakDays أيام متواصلة",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "أسبوعيًا: $weeklyTasbih تسبيحة",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "$weeklyQuranPages صفحات قرآن",
                                style = MaterialTheme.typography.labelMedium,
                                color = LuxuryGold
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "الأهداف والتحديات اليومية",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            items(challenges, key = { it.id }) { ch ->
                val progress = (ch.current.toFloat() / ch.target.coerceAtLeast(1)).coerceIn(0f, 1f)
                val completed = ch.current >= ch.target

                NoorLuxuryCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    borderColor = if (completed) SemanticSuccess.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ch.title, style = MaterialTheme.typography.titleMedium)
                        if (completed) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "مكتمل", tint = SemanticSuccess)
                        } else {
                            Text(
                                "${ch.current} / ${ch.target} ${ch.unit}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        ch.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (completed) SemanticSuccess else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            item {
                Text(
                    "شارات الإنجاز",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            items(badges, key = { it.id }) { badge ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (badge.unlocked) LuxuryGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (badge.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (badge.unlocked) LuxuryGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                badge.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                badge.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            if (badge.unlocked) "مفتوحة" else "قريبًا",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (badge.unlocked) SemanticSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
