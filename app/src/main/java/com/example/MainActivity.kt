package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.notifications.NoorNotificationHelper
import com.example.ui.components.SmartDhikrOverlayBanner
import com.example.ui.navigation.NoorRoutes
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AsmaAlHusnaScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.HadithScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasbihScreen
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.IslamicGeometricBackground
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NoorTheme
import com.example.ui.viewmodel.NoorViewModel
import com.example.ui.viewmodel.PrayerViewModel
import com.example.ui.viewmodel.QuranViewModel

private data class TopNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    private val pendingDhikrPhraseState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingDhikrPhraseState.value = intent?.getStringExtra(NoorNotificationHelper.EXTRA_DHIKR_PHRASE)
        val app = application as NoorApplication
        setContent {
            val noorViewModel: NoorViewModel = viewModel(
                factory = NoorViewModel.Factory(app.repository)
            )
            val quranViewModel: QuranViewModel = viewModel(
                factory = QuranViewModel.Factory(app.repository, app.audioPlayer)
            )
            val prayerViewModel: PrayerViewModel = viewModel(
                factory = PrayerViewModel.Factory(app.repository, applicationContext)
            )

            val pendingPhrase by pendingDhikrPhraseState
            LaunchedEffect(pendingPhrase) {
                pendingPhrase?.let { phrase ->
                    noorViewModel.showPersistentDhikr(phrase)
                    pendingDhikrPhraseState.value = null
                }
            }

            val settings by noorViewModel.settings.collectAsStateWithLifecycle()

            NoorTheme(darkTheme = settings.darkTheme) {
                RiwaAlQuranAppRoot(
                    noorViewModel = noorViewModel,
                    quranViewModel = quranViewModel,
                    prayerViewModel = prayerViewModel
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(NoorNotificationHelper.EXTRA_DHIKR_PHRASE)?.let {
            pendingDhikrPhraseState.value = it
        }
    }
}

@Composable
fun RiwaAlQuranAppRoot(
    noorViewModel: NoorViewModel,
    quranViewModel: QuranViewModel,
    prayerViewModel: PrayerViewModel
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NoorRoutes.HOME

    val settings by noorViewModel.settings.collectAsStateWithLifecycle()
    val adhkar by noorViewModel.adhkar.collectAsStateWithLifecycle()
    val tasbihItems by noorViewModel.tasbihItems.collectAsStateWithLifecycle()
    val tasbihLogs by noorViewModel.tasbihLogs.collectAsStateWithLifecycle()
    val selectedTasbihId by noorViewModel.selectedTasbihId.collectAsStateWithLifecycle()
    val hadiths by noorViewModel.hadiths.collectAsStateWithLifecycle()
    val duas by noorViewModel.duas.collectAsStateWithLifecycle()
    val bookmarks by quranViewModel.bookmarks.collectAsStateWithLifecycle()
    val libraryArticles by noorViewModel.libraryArticles.collectAsStateWithLifecycle()
    val recentProgress by noorViewModel.recentProgress.collectAsStateWithLifecycle()
    val reports by noorViewModel.reports.collectAsStateWithLifecycle()
    val challenges by noorViewModel.challenges.collectAsStateWithLifecycle()
    val badges by noorViewModel.badges.collectAsStateWithLifecycle()
    val streakDays by noorViewModel.streakDays.collectAsStateWithLifecycle()
    val dailyCompletion by noorViewModel.dailyCompletionPercent.collectAsStateWithLifecycle()
    val inAppDhikrMessage by noorViewModel.inAppDhikrBanner.collectAsStateWithLifecycle()

    val prayerTimes by prayerViewModel.prayerTimes.collectAsStateWithLifecycle()
    val activePrayerAlert by prayerViewModel.activePrayerAlert.collectAsStateWithLifecycle()

    val surahState by quranViewModel.surahContentState.collectAsStateWithLifecycle()
    val searchResults by quranViewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by quranViewModel.isSearching.collectAsStateWithLifecycle()
    val searchError by quranViewModel.searchError.collectAsStateWithLifecycle()
    val audioState by quranViewModel.audioState.collectAsStateWithLifecycle()

    val topLevelItems = listOf(
        TopNavItem(NoorRoutes.HOME, "الرئيسية", Icons.Default.Home),
        TopNavItem(NoorRoutes.QURAN, "القرآن", Icons.Default.MenuBook),
        TopNavItem(NoorRoutes.TASBIH, "السبحة", Icons.Default.RadioButtonChecked),
        TopNavItem(NoorRoutes.ADHKAR, "الأذكار", Icons.Default.Favorite),
        TopNavItem(NoorRoutes.MORE, "المزيد", Icons.Default.Apps)
    )

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateSubScreen(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NoorNotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (!useRail && currentRoute in topLevelItems.map { it.route }) {
                        NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                            topLevelItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) },
                                    modifier = Modifier.testTag("bottom_nav_${item.route}")
                                )
                            }
                        }
                    }
                    SadaqahJariyahFooter()
                }
            }
        ) { innerPadding ->
            IslamicGeometricBackground(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail {
                            topLevelItems.forEach { item ->
                                NavigationRailItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = NoorRoutes.HOME
                        ) {
                            composable(NoorRoutes.HOME) {
                                HomeScreen(
                                    settings = settings,
                                    prayerTimes = prayerTimes,
                                    dailyCompletion = dailyCompletion,
                                    streakDays = streakDays,
                                    dailyAyah = noorViewModel.getDailyAyah(),
                                    dailyQuote = noorViewModel.getDailyQuote(),
                                    dailyHadith = hadiths.firstOrNull(),
                                    dailyDhikr = adhkar.firstOrNull(),
                                    onNavigate = { route ->
                                        if (route in topLevelItems.map { it.route }) navigateTopLevel(route)
                                        else navigateSubScreen(route)
                                    },
                                    onToggleTheme = { noorViewModel.toggleTheme() },
                                    onPreviewSmartNotification = { noorViewModel.triggerSmartDhikrPreview(context) }
                                )
                            }

                            composable(NoorRoutes.QURAN) {
                                QuranScreen(
                                    settings = settings,
                                    surahState = surahState,
                                    bookmarks = bookmarks,
                                    searchResults = searchResults,
                                    isSearching = isSearching,
                                    searchError = searchError,
                                    audioState = audioState,
                                    onOpenSurah = { quranViewModel.openSurah(it) },
                                    onCloseReader = { quranViewModel.closeSurahReader() },
                                    onSearch = { quranViewModel.searchAyahs(it) },
                                    onSaveLastRead = { s, a -> quranViewModel.saveLastRead(s, a) },
                                    onLogPagesRead = { quranViewModel.logPagesRead(it) },
                                    onUpdateCompletedSurahs = { quranViewModel.updateCompletedSurahs(it) },
                                    onSaveBookmark = { s, a, fav -> quranViewModel.toggleBookmarkOrFavorite(s, a, fav) },
                                    onDeleteBookmark = { quranViewModel.deleteBookmark(it) },
                                    onToggleEyeComfort = { quranViewModel.toggleEyeComfort() },
                                    onChangeFontSize = { quranViewModel.changeFontSize(it) },
                                    onSelectReciter = { quranViewModel.selectReciter(it) },
                                    onPlayFromAyah = { s, list, ayah -> quranViewModel.playFromAyah(s, list, ayah) },
                                    onTogglePlayPause = { quranViewModel.togglePlayPause() },
                                    onNextAyah = { quranViewModel.nextAyah() },
                                    onPrevAyah = { quranViewModel.previousAyah() },
                                    onChangeSpeed = { quranViewModel.setAudioSpeed(it) },
                                    onToggleRepeat = { quranViewModel.toggleAudioRepeat() },
                                    onStopAudio = { quranViewModel.stopAudio() }
                                )
                            }

                            composable(NoorRoutes.TASBIH) {
                                TasbihScreen(
                                    settings = settings,
                                    tasbihItems = tasbihItems,
                                    selectedTasbihId = selectedTasbihId,
                                    logs = tasbihLogs,
                                    onSelectItem = { noorViewModel.selectTasbihItem(it) },
                                    onTapTasbih = { noorViewModel.incrementTasbih(it) },
                                    onResetToday = { noorViewModel.resetTasbih(it) },
                                    onChangeTarget = { item, target -> noorViewModel.setTasbihTarget(item, target) },
                                    onAddCustomDhikr = { text, target -> noorViewModel.addCustomTasbih(text, target) },
                                    onDeleteCustomDhikr = { noorViewModel.deleteCustomTasbih(it) },
                                    onUpdateFeedback = { vib, snd -> noorViewModel.updateTasbihFeedback(vib, snd) }
                                )
                            }

                            composable(NoorRoutes.ADHKAR) {
                                AdhkarScreen(
                                    adhkarList = adhkar,
                                    onToggleFavorite = { noorViewModel.toggleDhikrFavorite(it) },
                                    onCategoryCompleted = { noorViewModel.markAdhkarCategoryDone(it) }
                                )
                            }

                            composable(NoorRoutes.MORE) {
                                MoreHubScreen(onNavigate = { navigateSubScreen(it) })
                            }

                            composable(NoorRoutes.PRAYER) {
                                PrayerTimesScreen(
                                    settings = settings,
                                    prayerTimes = prayerTimes,
                                    onSelectCity = { prayerViewModel.selectCity(it) },
                                    onGpsCoordinates = { lat, lon -> prayerViewModel.setGpsCoordinates(lat, lon) },
                                    onSelectMethod = { prayerViewModel.selectCalculationMethod(it) },
                                    onTogglePrayerAlerts = { enabled ->
                                        noorViewModel.updateNotificationSettings(
                                            context = context,
                                            enabled = settings.notificationsEnabled,
                                            intervalMinutes = settings.dhikrIntervalMinutes,
                                            quietEnabled = settings.quietHoursEnabled,
                                            quietStart = settings.quietStartHour,
                                            quietEnd = settings.quietEndHour,
                                            morningEvening = settings.morningEveningAdhkarAlert,
                                            prayerAlerts = enabled,
                                            wirdAlert = settings.dailyWirdAlertEnabled
                                        )
                                    },
                                    onTestPrayerAlarm = { prayerViewModel.triggerPrayerAlarmPreview(context) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NoorRoutes.HADITH) {
                                HadithScreen(
                                    hadiths = hadiths,
                                    onToggleFavorite = { noorViewModel.toggleHadithFavorite(it) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NoorRoutes.DUAS) {
                                DuasScreen(
                                    duas = duas,
                                    onToggleFavorite = { noorViewModel.toggleDuaFavorite(it) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NoorRoutes.ASMA) {
                                AsmaAlHusnaScreen(onBack = { navController.popBackStack() })
                            }

                            composable(NoorRoutes.LIBRARY) {
                                LibraryScreen(
                                    articles = libraryArticles,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NoorRoutes.ACHIEVEMENTS) {
                                AchievementsScreen(
                                    challenges = challenges,
                                    badges = badges,
                                    streakDays = streakDays,
                                    recentProgress = recentProgress,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NoorRoutes.PROFILE) {
                                ProfileScreen(
                                    settings = settings,
                                    tasbihItems = tasbihItems,
                                    favoriteAdhkar = adhkar.filter { it.isFavorite },
                                    favoriteHadiths = hadiths.filter { it.isFavorite },
                                    favoriteDuas = duas.filter { it.isFavorite },
                                    bookmarks = bookmarks,
                                    recentProgress = recentProgress,
                                    onUpdateProfile = { name, qGoal, tGoal ->
                                        noorViewModel.updateUserProfile(name, qGoal, tGoal)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NoorRoutes.SETTINGS) {
                                SettingsScreen(
                                    settings = settings,
                                    onToggleTheme = { noorViewModel.toggleTheme() },
                                    onUpdateNotifications = { en, interval, qEn, qStart, qEnd, me, pr, wd ->
                                        noorViewModel.updateNotificationSettings(
                                            context = context,
                                            enabled = en,
                                            intervalMinutes = interval,
                                            quietEnabled = qEn,
                                            quietStart = qStart,
                                            quietEnd = qEnd,
                                            morningEvening = me,
                                            prayerAlerts = pr,
                                            wirdAlert = wd
                                        )
                                    },
                                    onPreviewSmartDhikr = { noorViewModel.triggerSmartDhikrPreview(context) },
                                    onPreviewPrayerAlarm = { prayerViewModel.triggerPrayerAlarmPreview(context) },
                                    onSetQuranFontSize = { noorViewModel.setQuranFontSize(it) },
                                    onUpdateTasbihFeedback = { vib, snd -> noorViewModel.updateTasbihFeedback(vib, snd) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NoorRoutes.ADMIN) {
                                AdminScreen(
                                    settings = settings,
                                    adhkar = adhkar,
                                    hadiths = hadiths,
                                    articles = libraryArticles,
                                    tasbihItems = tasbihItems,
                                    reports = reports,
                                    onSaveDhikr = { noorViewModel.adminSaveDhikr(it) },
                                    onDeleteDhikr = { noorViewModel.adminDeleteDhikr(it) },
                                    onSaveHadith = { noorViewModel.adminSaveHadith(it) },
                                    onDeleteHadith = { noorViewModel.adminDeleteHadith(it) },
                                    onSaveArticle = { noorViewModel.adminSaveArticle(it) },
                                    onDeleteArticle = { noorViewModel.adminDeleteArticle(it) },
                                    onBroadcastNotification = { title, msg ->
                                        noorViewModel.adminBroadcastNotification(context, title, msg)
                                    },
                                    onSubmitReport = { title, reason -> noorViewModel.submitContentReport(title, reason) },
                                    onResolveReport = { rep, st -> noorViewModel.resolveReport(rep, st) },
                                    onDeleteReport = { noorViewModel.deleteReport(it) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        // Persistent On-Screen 20-Minute Dhikr Reminder (stays until user taps "لقد قرأته")
                        SmartDhikrOverlayBanner(
                            message = inAppDhikrMessage,
                            onDismiss = { noorViewModel.dismissInAppBanner(context = context, markAsRead = true) }
                        )

                        // Prayer Time Reminder Alert
                        if (activePrayerAlert != null) {
                            AlertDialog(
                                onDismissRequest = { prayerViewModel.dismissPrayerAlert() },
                                icon = {
                                    Icon(
                                        Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = LuxuryGold
                                    )
                                },
                                title = { Text("تذكير بموعد الصلاة • رواء القرآن") },
                                text = {
                                    Text(
                                        activePrayerAlert.orEmpty(),
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                },
                                confirmButton = {
                                    Button(onClick = { prayerViewModel.dismissPrayerAlert() }) {
                                        Text("حسنًا، سأصلي بإذن الله")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SadaqahJariyahFooter() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sadaqah_jariyah_footer"),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(
                thickness = 0.8.dp,
                color = LuxuryGold.copy(alpha = 0.45f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "صدقة جارية عني وعن أبي • ولا تنسونا من صالح دعواتكم",
                    fontFamily = AmiriFontFamily,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryGold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
