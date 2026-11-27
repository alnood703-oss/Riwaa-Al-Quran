package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.NoorUserSettings
import com.example.data.local.TasbihDhikrEntity
import com.example.data.local.TasbihLogEntity
import com.example.domain.HijriCalendarHelper
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.LuxuryGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TasbihScreen(
    settings: NoorUserSettings,
    tasbihItems: List<TasbihDhikrEntity>,
    selectedTasbihId: Int,
    logs: List<TasbihLogEntity>,
    onSelectItem: (Int) -> Unit,
    onTapTasbih: (TasbihDhikrEntity) -> Unit,
    onResetToday: (TasbihDhikrEntity) -> Unit,
    onChangeTarget: (TasbihDhikrEntity, Int) -> Unit,
    onAddCustomDhikr: (String, Int) -> Unit,
    onDeleteCustomDhikr: (TasbihDhikrEntity) -> Unit,
    onUpdateFeedback: (Boolean, Boolean) -> Unit
) {
    val activeItem = tasbihItems.find { it.id == selectedTasbihId } ?: tasbihItems.firstOrNull()
    val haptic = LocalHapticFeedback.current
    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_SYSTEM, 35) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose { toneGenerator?.release() }
    }

    var pulseTrigger by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pulseTrigger) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        finishedListener = { pulseTrigger = false },
        label = "tasbih_pulse"
    )

    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var customTargetInput by remember { mutableStateOf("") }
    var showAddDhikrDialog by remember { mutableStateOf(false) }
    var newDhikrText by remember { mutableStateOf("") }
    var newDhikrTarget by remember { mutableStateOf("33") }
    var statsTabIndex by remember { mutableIntStateOf(0) } // 0: يومي، 1: أسبوعي، 2: شهري

    val todayKey = remember { HijriCalendarHelper.getTodayKey() }
    val todayTotal = logs.filter { it.dateKey == todayKey }.sumOf { it.count }
    val weekCutoff = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
    val monthCutoff = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
    val weekTotal = logs.filter { it.timestamp >= weekCutoff }.sumOf { it.count }
    val monthTotal = logs.filter { it.timestamp >= monthCutoff }.sumOf { it.count }

    ResponsiveCenteredContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NoorScreenHeader(
                    title = "السبحة الإلكترونية",
                    subtitle = "عداد تسبيح تفاعلي مع حفظ تلقائي وسجل دوري",
                    trailingAction = {
                        Row {
                            IconButton(
                                onClick = { onUpdateFeedback(!settings.tasbihVibration, settings.tasbihSound) },
                                modifier = Modifier.testTag("tasbih_vibration_toggle")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Vibration,
                                    contentDescription = "تبديل الاهتزاز",
                                    tint = if (settings.tasbihVibration) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                )
                            }
                            IconButton(
                                onClick = { onUpdateFeedback(settings.tasbihVibration, !settings.tasbihSound) },
                                modifier = Modifier.testTag("tasbih_sound_toggle")
                            ) {
                                Icon(
                                    imageVector = if (settings.tasbihSound) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                    contentDescription = "تبديل الصوت",
                                    tint = if (settings.tasbihSound) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                )
            }

            // Preset & Custom Dhikr Selector
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tasbihItems, key = { it.id }) { item ->
                        val selected = item.id == activeItem?.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectItem(item.id) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.textArabic)
                                    if (item.isCustom) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "حذف الذكر المخصص",
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { onDeleteCustomDhikr(item) }
                                        )
                                    }
                                }
                            }
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { showAddDhikrDialog = true },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ذكر مخصص")
                                }
                            },
                            modifier = Modifier.testTag("tasbih_add_custom_button")
                        )
                    }
                }
            }

            // Main Animated Circular Tasbih Ring
            if (activeItem != null) {
                item {
                    val progress = (activeItem.todayCount.toFloat() / activeItem.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NoorLuxuryCard(borderColor = LuxuryGold.copy(alpha = 0.55f)) {
                            Text(
                                text = activeItem.textArabic,
                                fontFamily = AmiriFontFamily,
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .size(250.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .scale(scale)
                                    .clip(CircleShape)
                                    .clickable {
                                        pulseTrigger = true
                                        if (settings.tasbihVibration) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        if (settings.tasbihSound) {
                                            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 35)
                                        }
                                        onTapTasbih(activeItem)
                                    }
                                    .testTag("tasbih_main_tap_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 14.dp.toPx()
                                    val diameter = size.minDimension - strokeWidth * 2
                                    val topLeft = Offset(strokeWidth, strokeWidth)

                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                primaryColor.copy(alpha = 0.16f),
                                                EmeraldLight.copy(alpha = 0.04f)
                                            )
                                        ),
                                        radius = diameter / 2f
                                    )

                                    drawArc(
                                        color = trackColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = Size(diameter, diameter),
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )

                                    drawArc(
                                        brush = Brush.sweepGradient(
                                            colors = listOf(LuxuryGold, primaryColor, LuxuryGold)
                                        ),
                                        startAngle = -90f,
                                        sweepAngle = progress * 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = Size(diameter, diameter),
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )

                                    // 33 Rotating Bead Dots on Outer Rim
                                    val beadCount = 33
                                    val beadRadius = diameter / 2f
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val filledBeads = (progress * beadCount).toInt()
                                    for (i in 0 until beadCount) {
                                        val angle = (-90.0 + (360.0 / beadCount) * i) * PI / 180.0
                                        val bx = cx + beadRadius * cos(angle).toFloat()
                                        val by = cy + beadRadius * sin(angle).toFloat()
                                        drawCircle(
                                            color = if (i < filledBeads) LuxuryGold else trackColor.copy(alpha = 0.8f),
                                            radius = if (i < filledBeads) 4.dp.toPx() else 2.5.dp.toPx(),
                                            center = Offset(bx, by)
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${activeItem.todayCount}",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "الهدف: ${activeItem.targetCount}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "اضغط للتسبيح",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الإجمالي الكلي: ${activeItem.totalCount}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                OutlinedButton(
                                    onClick = { onResetToday(activeItem) },
                                    modifier = Modifier.testTag("tasbih_reset_button")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تصفير")
                                }
                            }
                        }
                    }
                }

                // Target Selector (33, 100, 500, 1000, Custom)
                item {
                    NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text("تحديد هدف التسبيح", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(33, 100, 500, 1000).forEach { goal ->
                                FilterChip(
                                    selected = activeItem.targetCount == goal,
                                    onClick = { onChangeTarget(activeItem, goal) },
                                    label = { Text("$goal") }
                                )
                            }
                            FilterChip(
                                selected = activeItem.targetCount !in listOf(33, 100, 500, 1000),
                                onClick = {
                                    customTargetInput = activeItem.targetCount.toString()
                                    showCustomTargetDialog = true
                                },
                                label = { Text("مخصص") }
                            )
                        }
                    }
                }
            }

            // Daily / Weekly / Monthly History Stats
            item {
                NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("سجل التسبيحات", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    TabRow(selectedTabIndex = statsTabIndex) {
                        Tab(selected = statsTabIndex == 0, onClick = { statsTabIndex = 0 }, text = { Text("يومي") })
                        Tab(selected = statsTabIndex == 1, onClick = { statsTabIndex = 1 }, text = { Text("أسبوعي") })
                        Tab(selected = statsTabIndex == 2, onClick = { statsTabIndex = 2 }, text = { Text("شهري") })
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val displayedCount = when (statsTabIndex) {
                        0 -> todayTotal
                        1 -> weekTotal
                        else -> monthTotal
                    }
                    val periodLabel = when (statsTabIndex) {
                        0 -> "مجموع تسبيحات اليوم"
                        1 -> "مجموع تسبيحات آخر ٧ أيام"
                        else -> "مجموع تسبيحات آخر ٣٠ يومًا"
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(periodLabel, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "$displayedCount تسبيحة",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (logs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val formatter = remember { SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault()) }
                        logs.take(5).forEach { log ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(log.dhikrText, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    formatter.format(Date(log.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomTargetDialog && activeItem != null) {
        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = { Text("هدف تسبيح مخصص") },
            text = {
                OutlinedTextField(
                    value = customTargetInput,
                    onValueChange = { customTargetInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("العدد المطلوب") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val v = customTargetInput.toIntOrNull() ?: 33
                    onChangeTarget(activeItem, v.coerceIn(1, 100000))
                    showCustomTargetDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomTargetDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showAddDhikrDialog) {
        AlertDialog(
            onDismissRequest = { showAddDhikrDialog = false },
            title = { Text("إضافة ذكر مخصص للسبحة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newDhikrText,
                        onValueChange = { newDhikrText = it },
                        label = { Text("نص الذكر") },
                        placeholder = { Text("مثال: لا حول ولا قوة إلا بالله") }
                    )
                    OutlinedTextField(
                        value = newDhikrTarget,
                        onValueChange = { newDhikrTarget = it.filter { c -> c.isDigit() } },
                        label = { Text("الهدف الافتراضي") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newDhikrText.isNotBlank()) {
                        onAddCustomDhikr(newDhikrText, newDhikrTarget.toIntOrNull() ?: 33)
                        newDhikrText = ""
                        newDhikrTarget = "33"
                        showAddDhikrDialog = false
                    }
                }) { Text("إضافة") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDhikrDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
