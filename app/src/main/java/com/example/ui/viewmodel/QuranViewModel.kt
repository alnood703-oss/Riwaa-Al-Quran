package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.QuranAudioPlayer
import com.example.audio.QuranAudioState
import com.example.data.local.NoorUserSettings
import com.example.data.local.QuranBookmarkEntity
import com.example.data.model.AyahItem
import com.example.data.model.QuranSearchHit
import com.example.data.model.SurahInfo
import com.example.data.repository.NoorRepository
import com.example.data.seed.SurahCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SurahContentState {
    data object Idle : SurahContentState
    data object Loading : SurahContentState
    data class Loaded(val surah: SurahInfo, val ayahs: List<AyahItem>) : SurahContentState
    data class Error(val message: String, val surah: SurahInfo) : SurahContentState
}

class QuranViewModel(
    private val repository: NoorRepository,
    private val audioPlayer: QuranAudioPlayer
) : ViewModel() {

    val settings: StateFlow<NoorUserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NoorUserSettings())

    val bookmarks: StateFlow<List<QuranBookmarkEntity>> = repository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cachedSurahsCount: StateFlow<Int> = repository.cachedSurahsCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val audioState: StateFlow<QuranAudioState> = audioPlayer.state

    private val _surahContentState = MutableStateFlow<SurahContentState>(SurahContentState.Idle)
    val surahContentState: StateFlow<SurahContentState> = _surahContentState.asStateFlow()

    private val _searchResults = MutableStateFlow<List<QuranSearchHit>>(emptyList())
    val searchResults: StateFlow<List<QuranSearchHit>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()

    fun openSurah(surahNumber: Int) {
        val surah = SurahCatalog.all114Surahs.find { it.number == surahNumber } ?: SurahCatalog.all114Surahs.first()
        _surahContentState.value = SurahContentState.Loading
        viewModelScope.launch {
            val result = repository.fetchAndCacheSurah(surahNumber)
            result.onSuccess { ayahs ->
                _surahContentState.value = SurahContentState.Loaded(surah, ayahs)
            }.onFailure {
                _surahContentState.value = SurahContentState.Error(
                    "تعذر تحميل السورة الآن. يرجى التحقق من اتصال الإنترنت ثم المحاولة مجددًا.",
                    surah
                )
            }
        }
    }

    fun closeSurahReader() {
        _surahContentState.value = SurahContentState.Idle
    }

    fun searchAyahs(query: String) {
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            _searchError.value = null
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            _searchError.value = null
            repository.searchQuran(query).onSuccess { hits ->
                _searchResults.value = hits
            }.onFailure {
                _searchError.value = "تعذر البحث في المصحف الآن. تحقق من اتصالك بالإنترنت."
            }
            _isSearching.value = false
        }
    }

    fun saveLastRead(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            repository.prefs.setLastRead(surahNumber, ayahNumber)
        }
    }

    fun logPagesRead(pages: Int) {
        viewModelScope.launch {
            repository.logQuranPagesRead(pages)
        }
    }

    fun updateCompletedSurahs(count: Int) {
        viewModelScope.launch {
            repository.prefs.setCompletedSurahsCount(count)
        }
    }

    fun toggleBookmarkOrFavorite(surah: SurahInfo, ayah: AyahItem, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.saveBookmark(
                surahNumber = surah.number,
                surahName = surah.nameArabic,
                ayahNumber = ayah.numberInSurah,
                ayahText = ayah.textUthmani,
                isFavorite = isFavorite
            )
        }
    }

    fun deleteBookmark(bookmark: QuranBookmarkEntity) {
        viewModelScope.launch { repository.deleteBookmark(bookmark) }
    }

    fun toggleEyeComfort() {
        viewModelScope.launch {
            repository.prefs.setEyeComfort(!settings.value.eyeComfortReading)
        }
    }

    fun changeFontSize(delta: Int) {
        viewModelScope.launch {
            val next = (settings.value.quranFontSizeSp + delta).coerceIn(18, 36)
            repository.prefs.setQuranFontSize(next)
        }
    }

    fun selectReciter(reciterId: String) {
        viewModelScope.launch { repository.prefs.setReciter(reciterId) }
    }

    fun playFromAyah(surah: SurahInfo, ayahs: List<AyahItem>, startAyahNumber: Int) {
        audioPlayer.playSurahFromAyah(
            surahNumber = surah.number,
            ayahs = ayahs,
            startAyahNumberInSurah = startAyahNumber,
            reciterEdition = settings.value.selectedReciterId
        )
    }

    fun togglePlayPause() = audioPlayer.togglePlayPause()
    fun nextAyah() = audioPlayer.nextAyah()
    fun previousAyah() = audioPlayer.previousAyah()
    fun setAudioSpeed(speed: Float) = audioPlayer.setSpeed(speed)
    fun toggleAudioRepeat() = audioPlayer.toggleRepeat()
    fun stopAudio() = audioPlayer.stop()

    class Factory(
        private val repository: NoorRepository,
        private val audioPlayer: QuranAudioPlayer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return QuranViewModel(repository, audioPlayer) as T
        }
    }
}
