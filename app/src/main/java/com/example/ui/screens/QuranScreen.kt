package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.QuranAudioPlayer
import com.example.audio.QuranAudioState
import com.example.data.local.NoorUserSettings
import com.example.data.local.QuranBookmarkEntity
import com.example.data.model.AyahItem
import com.example.data.model.QuranSearchHit
import com.example.data.model.SurahInfo
import com.example.data.seed.SurahCatalog
import com.example.ui.components.NoorLuxuryCard
import com.example.ui.components.NoorScreenHeader
import com.example.ui.components.ResponsiveCenteredContainer
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NightBlack
import com.example.ui.theme.SepiaBackground
import com.example.ui.theme.SepiaText
import com.example.ui.viewmodel.SurahContentState

@Composable
fun QuranScreen(
    settings: NoorUserSettings,
    surahState: SurahContentState,
    bookmarks: List<QuranBookmarkEntity>,
    searchResults: List<QuranSearchHit>,
    isSearching: Boolean,
    searchError: String?,
    audioState: QuranAudioState,
    onOpenSurah: (Int) -> Unit,
    onCloseReader: () -> Unit,
    onSearch: (String) -> Unit,
    onSaveLastRead: (Int, Int) -> Unit,
    onLogPagesRead: (Int) -> Unit,
    onUpdateCompletedSurahs: (Int) -> Unit,
    onSaveBookmark: (SurahInfo, AyahItem, Boolean) -> Unit,
    onDeleteBookmark: (QuranBookmarkEntity) -> Unit,
    onToggleEyeComfort: () -> Unit,
    onChangeFontSize: (Int) -> Unit,
    onSelectReciter: (String) -> Unit,
    onPlayFromAyah: (SurahInfo, List<AyahItem>, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextAyah: () -> Unit,
    onPrevAyah: () -> Unit,
    onChangeSpeed: (Float) -> Unit,
    onToggleRepeat: () -> Unit,
    onStopAudio: () -> Unit
) {
    if (surahState !is SurahContentState.Idle) {
        BackHandler { onCloseReader() }
        QuranSurahReaderView(
            settings = settings,
            surahState = surahState,
            audioState = audioState,
            onBack = onCloseReader,
            onRetry = { surahNum -> onOpenSurah(surahNum) },
            onSaveLastRead = onSaveLastRead,
            onLogPagesRead = onLogPagesRead,
            onSaveBookmark = onSaveBookmark,
            onToggleEyeComfort = onToggleEyeComfort,
            onChangeFontSize = onChangeFontSize,
            onSelectReciter = onSelectReciter,
            onPlayFromAyah = onPlayFromAyah,
            onTogglePlayPause = onTogglePlayPause,
            onNextAyah = onNextAyah,
            onPrevAyah = onPrevAyah,
            onChangeSpeed = onChangeSpeed,
            onToggleRepeat = onToggleRepeat,
            onStopAudio = onStopAudio
        )
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: السور، 1: الأجزاء والأحزاب، 2: البحث، 3: المفضلة والعلامات
    var surahFilter by remember { mutableStateOf("") }
    var globalSearchQuery by remember { mutableStateOf("") }

    val filteredSurahs = remember(surahFilter) {
        if (surahFilter.isBlank()) SurahCatalog.all114Surahs
        else SurahCatalog.all114Surahs.filter {
            it.nameArabic.contains(surahFilter) ||
                it.englishName.contains(surahFilter, ignoreCase = true) ||
                it.number.toString() == surahFilter.trim()
        }
    }

    val lastSurahInfo = remember(settings.lastReadSurah) {
        SurahCatalog.all114Surahs.find { it.number == settings.lastReadSurah } ?: SurahCatalog.all114Surahs.first()
    }
    val khatmahProgress = (settings.completedSurahsCount / 114f).coerceIn(0f, 1f)

    ResponsiveCenteredContainer {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NoorScreenHeader(
                    title = "القرآن الكريم",
                    subtitle = "١١٤ سورة بالرسم العثماني والتفسير الميسر والتلاوة"
                )
            }

            // Quran Banner + Resume Reading + Khatmah Progress
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_quran_banner),
                            contentDescription = "المصحف الشريف",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(NightBlack.copy(alpha = 0.45f), NightBlack.copy(alpha = 0.90f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("آخر موضع قراءة", style = MaterialTheme.typography.labelMedium, color = LuxuryGold)
                                    Text(
                                        text = "${lastSurahInfo.nameArabic} • آية ${settings.lastReadAyah}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                }
                                Button(
                                    onClick = { onOpenSurah(lastSurahInfo.number) },
                                    modifier = Modifier.testTag("quran_resume_button")
                                ) {
                                    Text("متابعة")
                                }
                            }

                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "تقدم الختمة (${settings.completedSurahsCount} / ١١٤ سورة)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "+١ سورة",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = LuxuryGold,
                                            modifier = Modifier
                                                .clickable { onUpdateCompletedSurahs(settings.completedSurahsCount + 1) }
                                                .padding(horizontal = 4.dp)
                                        )
                                        Text(
                                            "ورد اليوم: ${settings.dailyQuranPagesGoal} ص",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { khatmahProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = LuxuryGold,
                                    trackColor = Color.White.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }
                }
            }

            // Tabs: Surahs | Juz & Hizb | Search | Bookmarks
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("السور") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("الأجزاء") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("بحث") })
                    Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("العلامات") })
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        OutlinedTextField(
                            value = surahFilter,
                            onValueChange = { surahFilter = it },
                            label = { Text("تصفية السور بالاسم أو الرقم") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )
                    }
                    items(filteredSurahs, key = { it.number }) { surah ->
                        SurahIndexCard(surah = surah, onClick = { onOpenSurah(surah.number) })
                    }
                }

                1 -> {
                    items((1..30).toList()) { juzNumber ->
                        val startSurah = SurahCatalog.all114Surahs.firstOrNull { it.juzStart >= juzNumber }
                            ?: SurahCatalog.all114Surahs.last()
                        val hizb1 = juzNumber * 2 - 1
                        val hizb2 = juzNumber * 2
                        NoorLuxuryCard(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .clickable { onOpenSurah(startSurah.number) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("الجزء $juzNumber", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        "الحزب $hizb1 والحزب $hizb2 • يبدأ عند ${startSurah.nameArabic}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = globalSearchQuery,
                                    onValueChange = { globalSearchQuery = it },
                                    label = { Text("ابحث عن كلمة أو آية في القرآن") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { onSearch(globalSearchQuery) },
                                    modifier = Modifier.height(54.dp)
                                ) {
                                    Text("بحث")
                                }
                            }
                            if (isSearching) {
                                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                            }
                            if (searchError != null) {
                                Text(searchError, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    items(searchResults) { hit ->
                        NoorLuxuryCard(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .clickable { onOpenSurah(hit.surahNumber) }
                        ) {
                            Text(
                                "${hit.surahName} • آية ${hit.ayahNumberInSurah}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                hit.text,
                                fontFamily = AmiriFontFamily,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }

                3 -> {
                    if (bookmarks.isEmpty()) {
                        item {
                            NoorLuxuryCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text("لا توجد آيات محفوظة بعد. يمكنك حفظ أي آية أثناء القراءة.")
                            }
                        }
                    } else {
                        items(bookmarks, key = { it.id }) { bm ->
                            NoorLuxuryCard(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .clickable { onOpenSurah(bm.surahNumber) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (bm.isFavorite) Icons.Default.Favorite else Icons.Default.Bookmark,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "${bm.surahName} • آية ${bm.ayahNumber}",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }
                                    IconButton(onClick = { onDeleteBookmark(bm) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف العلامة")
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    bm.ayahText,
                                    fontFamily = AmiriFontFamily,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahIndexCard(surah: SurahInfo, onClick: () -> Unit) {
    NoorLuxuryCard(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick)
            .testTag("surah_card_${surah.number}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${surah.number}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = surah.nameArabic,
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${surah.revelationType} • ${surah.numberOfAyahs} آية • الجزء ${surah.juzStart}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "ص ${surah.pageStart}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun QuranSurahReaderView(
    settings: NoorUserSettings,
    surahState: SurahContentState,
    audioState: QuranAudioState,
    onBack: () -> Unit,
    onRetry: (Int) -> Unit,
    onSaveLastRead: (Int, Int) -> Unit,
    onLogPagesRead: (Int) -> Unit,
    onSaveBookmark: (SurahInfo, AyahItem, Boolean) -> Unit,
    onToggleEyeComfort: () -> Unit,
    onChangeFontSize: (Int) -> Unit,
    onSelectReciter: (String) -> Unit,
    onPlayFromAyah: (SurahInfo, List<AyahItem>, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextAyah: () -> Unit,
    onPrevAyah: () -> Unit,
    onChangeSpeed: (Float) -> Unit,
    onToggleRepeat: () -> Unit,
    onStopAudio: () -> Unit
) {
    val readerBg = if (settings.eyeComfortReading) SepiaBackground else MaterialTheme.colorScheme.background
    val readerText = if (settings.eyeComfortReading) SepiaText else MaterialTheme.colorScheme.onBackground
    var showTafsirId by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(readerBg)
    ) {
        val surahTitle = when (surahState) {
            is SurahContentState.Loaded -> surahState.surah.nameArabic
            is SurahContentState.Error -> surahState.surah.nameArabic
            else -> "جاري التحميل..."
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("quran_reader_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "العودة للفهرس", tint = readerText)
                }
                Text(
                    surahTitle,
                    fontFamily = AmiriFontFamily,
                    style = MaterialTheme.typography.titleLarge,
                    color = readerText
                )
            }
            Row {
                IconButton(onClick = { onChangeFontSize(-2) }) {
                    Icon(Icons.Default.ZoomOut, contentDescription = "تصغير الخط", tint = readerText)
                }
                IconButton(onClick = { onChangeFontSize(2) }) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "تكبير الخط", tint = readerText)
                }
                IconButton(onClick = onToggleEyeComfort) {
                    Icon(
                        Icons.Default.RemoveRedEye,
                        contentDescription = "وضع القراءة المريح للعين",
                        tint = if (settings.eyeComfortReading) MaterialTheme.colorScheme.primary else readerText
                    )
                }
            }
        }

        // Reciter & Audio Bar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QuranAudioPlayer.reciters) { reciter ->
                FilterChip(
                    selected = settings.selectedReciterId == reciter.id,
                    onClick = { onSelectReciter(reciter.id) },
                    label = { Text(reciter.nameArabic) }
                )
            }
        }

        if (audioState.isPlaying || audioState.isPreparing || audioState.currentAyahNumberInSurah > 0) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (audioState.isPreparing) "جاري تحميل التلاوة..." else "تلاوة الآية ${audioState.currentAyahNumberInSurah}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Row {
                            IconButton(onClick = onPrevAyah) {
                                Icon(Icons.Default.FastRewind, contentDescription = "السابقة", tint = Color.White)
                            }
                            IconButton(onClick = onTogglePlayPause) {
                                Icon(
                                    imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "تشغيل أو إيقاف",
                                    tint = LuxuryGold
                                )
                            }
                            IconButton(onClick = onNextAyah) {
                                Icon(Icons.Default.FastForward, contentDescription = "التالية", tint = Color.White)
                            }
                            IconButton(onClick = onToggleRepeat) {
                                Icon(
                                    Icons.Default.Repeat,
                                    contentDescription = "تكرار الآية",
                                    tint = if (audioState.repeatAyah) LuxuryGold else Color.White.copy(alpha = 0.6f)
                                )
                            }
                            IconButton(onClick = onStopAudio) {
                                Icon(Icons.Default.Stop, contentDescription = "إيقاف", tint = Color.White)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                            FilterChip(
                                selected = audioState.playbackSpeed == speed,
                                onClick = { onChangeSpeed(speed) },
                                label = { Text("${speed}x") }
                            )
                        }
                    }
                    audioState.errorMessage?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = LuxuryGold)
                    }
                }
            }
        }

        when (surahState) {
            is SurahContentState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is SurahContentState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    NoorLuxuryCard {
                        Text(surahState.message, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { onRetry(surahState.surah.number) }) {
                            Text("إعادة المحاولة")
                        }
                    }
                }
            }
            is SurahContentState.Loaded -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onPlayFromAyah(surahState.surah, surahState.ayahs, 1) }
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("استماع للسورة")
                            }
                            Button(
                                onClick = { onLogPagesRead(1) },
                                modifier = Modifier.testTag("quran_log_page_button")
                            ) {
                                Text("تسجيل قراءة صفحة لوردي")
                            }
                        }
                    }

                    if (surahState.surah.number != 1 && surahState.surah.number != 9) {
                        item {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontFamily = AmiriFontFamily,
                                fontSize = (settings.quranFontSizeSp + 2).sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            )
                        }
                    }

                    items(surahState.ayahs, key = { it.numberGlobal }) { ayah ->
                        val isCurrentlyPlaying = audioState.currentGlobalAyah == ayah.numberGlobal && audioState.isPlaying
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrentlyPlaying) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                else if (settings.eyeComfortReading) Color(0xFFEDE1C7)
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isCurrentlyPlaying) LuxuryGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${ayah.textUthmani} ﴿${ayah.numberInSurah}﴾",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = settings.quranFontSizeSp.sp,
                                    lineHeight = (settings.quranFontSizeSp * 1.65f).sp,
                                    color = readerText
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "الجزء ${ayah.juz} • ص ${ayah.page}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row {
                                        IconButton(onClick = { onPlayFromAyah(surahState.surah, surahState.ayahs, ayah.numberInSurah) }) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = "تشغيل الآية")
                                        }
                                        IconButton(onClick = { onSaveBookmark(surahState.surah, ayah, true) }) {
                                            Icon(Icons.Default.BookmarkAdd, contentDescription = "حفظ الآية")
                                        }
                                        TextButton(onClick = {
                                            onSaveLastRead(surahState.surah.number, ayah.numberInSurah)
                                            showTafsirId = if (showTafsirId == ayah.numberInSurah) null else ayah.numberInSurah
                                        }) {
                                            Text("التفسير")
                                        }
                                    }
                                }
                                if (showTafsirId == ayah.numberInSurah) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                "التفسير الميسر:",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(ayah.tafsirMuyassar, style = MaterialTheme.typography.bodyMedium)
                                            if (ayah.wordMeaning.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    "معاني الكلمات: ${ayah.wordMeaning}",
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
                }
            }
            else -> Unit
        }
    }
}
