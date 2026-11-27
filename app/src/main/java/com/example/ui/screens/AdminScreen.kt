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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.local.ContentReportEntity
import com.example.data.local.DhikrEntity
import com.example.data.local.HadithEntity
import com.example.data.local.LibraryArticleEntity
import com.example.data.local.NoorUserSettings
import com.example.data.local.TasbihDhikrEntity
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer

@Composable
fun AdminScreen(
    settings: NoorUserSettings,
    adhkar: List<DhikrEntity>,
    hadiths: List<HadithEntity>,
    articles: List<LibraryArticleEntity>,
    tasbihItems: List<TasbihDhikrEntity>,
    reports: List<ContentReportEntity>,
    onSaveDhikr: (DhikrEntity) -> Unit,
    onDeleteDhikr: (DhikrEntity) -> Unit,
    onSaveHadith: (HadithEntity) -> Unit,
    onDeleteHadith: (HadithEntity) -> Unit,
    onSaveArticle: (LibraryArticleEntity) -> Unit,
    onDeleteArticle: (LibraryArticleEntity) -> Unit,
    onBroadcastNotification: (String, String) -> Unit,
    onSubmitReport: (String, String) -> Unit,
    onResolveReport: (ContentReportEntity, String) -> Unit,
    onDeleteReport: (ContentReportEntity) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: إحصائيات وإشعارات، 1: الأذكار، 2: الأحاديث، 3: المقالات والبلاغات
    var broadcastTitle by remember { mutableStateOf("رسالة من إدارة رواء القرآن") }
    var broadcastBody by remember { mutableStateOf(settings.adminAnnouncement) }

    var showAddDhikr by remember { mutableStateOf(false) }
    var showAddHadith by remember { mutableStateOf(false) }
    var showAddArticle by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf("") }
    var reportReason by remember { mutableStateOf("") }

    ResponsiveCenteredContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NoorScreenHeader(
                    title = "لوحة إدارة المحتوى",
                    subtitle = "إدارة الأذكار والأحاديث والمقالات والتنبيهات العامة",
                    onBack = onBack
                )
            }

            item {
                TabRow(selectedTabIndex = selectedTab, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("الإدارة") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("الأذكار") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("الأحاديث") })
                    Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("المقالات") })
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text("إحصائيات المنصة المحلية", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("إجمالي الأذكار: ${adhkar.size}", style = MaterialTheme.typography.bodyLarge)
                            Text("إجمالي الأحاديث: ${hadiths.size}", style = MaterialTheme.typography.bodyLarge)
                            Text("المقالات الإسلامية: ${articles.size}", style = MaterialTheme.typography.bodyLarge)
                            Text("مجموع التسبيحات: ${tasbihItems.sumOf { it.totalCount }}", style = MaterialTheme.typography.bodyLarge)
                            Text("البلاغات والملاحظات: ${reports.size}", style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    item {
                        NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(" إرسال إشعار وتحديث شريط الرئيسية", style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = broadcastTitle,
                                onValueChange = { broadcastTitle = it },
                                label = { Text("عنوان الإشعار") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = broadcastBody,
                                onValueChange = { broadcastBody = it },
                                label = { Text("نص الرسالة الإيمانية أو التنبيه") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onBroadcastNotification(broadcastTitle, broadcastBody)
                                    Toast.makeText(context, "تم إرسال الإشعار وتحديث الشريط", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth().testTag("admin_broadcast_button")
                            ) {
                                Text("إرسال الإشعار العام")
                            }
                        }
                    }

                    item {
                        NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text("تسجيل ملاحظة أو بلاغ مراجعة", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = reportTarget,
                                onValueChange = { reportTarget = it },
                                label = { Text("العنصر أو القسم") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = reportReason,
                                onValueChange = { reportReason = it },
                                label = { Text("تفاصيل الملاحظة") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    if (reportTarget.isNotBlank() && reportReason.isNotBlank()) {
                                        onSubmitReport(reportTarget, reportReason)
                                        reportTarget = ""
                                        reportReason = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("إضافة للمراجعة")
                            }
                        }
                    }

                    items(reports, key = { it.id }) { rep ->
                        NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rep.targetTitle, style = MaterialTheme.typography.titleMedium)
                                    Text("${rep.reason} • (${rep.status})", style = MaterialTheme.typography.bodyMedium)
                                }
                                Row {
                                    IconButton(onClick = { onResolveReport(rep, "تمت المراجعة") }) {
                                        Icon(Icons.Default.Check, contentDescription = "تمت المعالجة")
                                    }
                                    IconButton(onClick = { onDeleteReport(rep) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف")
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Button(
                            onClick = { showAddDhikr = true },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text(" إضافة ذكر جديد")
                        }
                    }
                    items(adhkar, key = { it.id }) { item ->
                        NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.textArabic, style = MaterialTheme.typography.bodyLarge, maxLines = 2)
                                    Text("${item.categoryId} • ${item.source}", style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { onDeleteDhikr(item) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف الذكر")
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Button(
                            onClick = { showAddHadith = true },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text(" إضافة حديث موثق")
                        }
                    }
                    items(hadiths, key = { it.id }) { item ->
                        NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.textArabic, style = MaterialTheme.typography.bodyLarge, maxLines = 2)
                                    Text("${item.source} (${item.hadithNumber}) • ${item.grading}", style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { onDeleteHadith(item) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف الحديث")
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        Button(
                            onClick = { showAddArticle = true },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text(" إضافة مقال أو فائدة إسلامية")
                        }
                    }
                    items(articles, key = { it.id }) { item ->
                        NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                                    Text("${item.sectionType} • ${item.source}", style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { onDeleteArticle(item) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف المقال")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDhikr) {
        var text by remember { mutableStateOf("") }
        var source by remember { mutableStateOf("") }
        var explanation by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDhikr = false },
            title = { Text("إضافة ذكر موثق") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("نص الذكر") })
                    OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("المصدر") })
                    OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("الشرح المختصر") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (text.isNotBlank()) {
                        onSaveDhikr(
                            DhikrEntity(
                                categoryId = "sunnah_duas",
                                textArabic = text,
                                repeatCount = 1,
                                explanation = explanation.ifBlank { "ذكر مبارك مأثور." },
                                source = source.ifBlank { "كتب السنة" },
                                grading = "صحيح",
                                isCustom = true
                            )
                        )
                        showAddDhikr = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAddDhikr = false }) { Text("إلغاء") } }
        )
    }

    if (showAddHadith) {
        var text by remember { mutableStateOf("") }
        var narrator by remember { mutableStateOf("") }
        var source by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddHadith = false },
            title = { Text("إضافة حديث موثق") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("نص الحديث") })
                    OutlinedTextField(value = narrator, onValueChange = { narrator = it }, label = { Text("الراوي") })
                    OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("المصدر ورقم الحديث") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (text.isNotBlank()) {
                        onSaveHadith(
                            HadithEntity(
                                topic = "الأخلاق والمعاملة",
                                textArabic = text,
                                narrator = narrator.ifBlank { "الصحابي الجليل" },
                                source = source.ifBlank { "صحيح البخاري" },
                                hadithNumber = "موثق",
                                grading = "صحيح",
                                explanation = "حديث شريف مضاف عبر لوحة الإدارة."
                            )
                        )
                        showAddHadith = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAddHadith = false }) { Text("إلغاء") } }
        )
    }

    if (showAddArticle) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var source by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddArticle = false },
            title = { Text("إضافة مقال للمكتبة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") })
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("المحتوى") })
                    OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("المصدر") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        onSaveArticle(
                            LibraryArticleEntity(
                                sectionType = "FATWA",
                                title = title,
                                subtitle = "محتوى مضاف من الإدارة",
                                content = content,
                                source = source.ifBlank { "مصدر إسلامي موثوق" }
                            )
                        )
                        showAddArticle = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAddArticle = false }) { Text("إلغاء") } }
        )
    }
}
