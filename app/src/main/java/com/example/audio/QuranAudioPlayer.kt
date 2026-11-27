package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import com.example.data.model.AyahItem
import com.example.data.model.ReciterOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class QuranAudioState(
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val currentSurahNumber: Int = 1,
    val currentAyahNumberInSurah: Int = 0,
    val currentGlobalAyah: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val repeatAyah: Boolean = false,
    val errorMessage: String? = null
)

class QuranAudioPlayer {

    companion object {
        val reciters = listOf(
            ReciterOption("ar.alafasy", "مشاري راشد العفاسي", "ar.alafasy"),
            ReciterOption("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "ar.abdulbasitmurattal"),
            ReciterOption("ar.husary", "محمود خليل الحصري", "ar.husary"),
            ReciterOption("ar.minshawi", "محمد صديق المنشاوي", "ar.minshawi"),
            ReciterOption("ar.mahermuaiqly", "ماهر المعيقلي", "ar.mahermuaiqly")
        )
    }

    private var mediaPlayer: MediaPlayer? = null
    private var playlist: List<AyahItem> = emptyList()
    private var currentIndex: Int = -1
    private var currentReciterEdition: String = "ar.alafasy"

    private val _state = MutableStateFlow(QuranAudioState())
    val state: StateFlow<QuranAudioState> = _state.asStateFlow()

    fun playSurahFromAyah(
        surahNumber: Int,
        ayahs: List<AyahItem>,
        startAyahNumberInSurah: Int,
        reciterEdition: String
    ) {
        if (ayahs.isEmpty()) return
        playlist = ayahs
        currentReciterEdition = reciterEdition
        currentIndex = ayahs.indexOfFirst { it.numberInSurah == startAyahNumberInSurah }.let {
            if (it >= 0) it else 0
        }
        _state.update { it.copy(currentSurahNumber = surahNumber, errorMessage = null) }
        playCurrentIndex()
    }

    private fun playCurrentIndex() {
        val ayah = playlist.getOrNull(currentIndex) ?: run {
            stop()
            return
        }
        releasePlayer()
        _state.update {
            it.copy(
                isPreparing = true,
                isPlaying = false,
                currentAyahNumberInSurah = ayah.numberInSurah,
                currentGlobalAyah = ayah.numberGlobal,
                errorMessage = null
            )
        }
        val url = "https://cdn.islamic.network/quran/audio/128/$currentReciterEdition/${ayah.numberGlobal}.mp3"
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    applySpeed(player, _state.value.playbackSpeed)
                    player.start()
                    _state.update { it.copy(isPreparing = false, isPlaying = true) }
                }
                setOnCompletionListener {
                    if (_state.value.repeatAyah) {
                        playCurrentIndex()
                    } else if (currentIndex + 1 < playlist.size) {
                        currentIndex++
                        playCurrentIndex()
                    } else {
                        _state.update { it.copy(isPlaying = false, isPreparing = false) }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isPreparing = false,
                            errorMessage = "تعذر تشغيل التلاوة حاليًا، تحقق من الاتصال بالإنترنت."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isPreparing = false,
                    errorMessage = "تعذر بدء مشغل الصوت."
                )
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                applySpeed(mp, _state.value.playbackSpeed)
                mp.start()
                _state.update { it.copy(isPlaying = true) }
            }
        } catch (_: Exception) {
        }
    }

    fun nextAyah() {
        if (currentIndex + 1 < playlist.size) {
            currentIndex++
            playCurrentIndex()
        }
    }

    fun previousAyah() {
        if (currentIndex - 1 >= 0) {
            currentIndex--
            playCurrentIndex()
        }
    }

    fun setSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        mediaPlayer?.let { applySpeed(it, speed) }
    }

    fun toggleRepeat() {
        _state.update { it.copy(repeatAyah = !it.repeatAyah) }
    }

    private fun applySpeed(player: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                player.playbackParams = PlaybackParams().setSpeed(speed)
            } catch (_: Exception) {
            }
        }
    }

    fun stop() {
        releasePlayer()
        _state.update {
            it.copy(isPlaying = false, isPreparing = false, currentAyahNumberInSurah = 0)
        }
    }

    private fun releasePlayer() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) it.stop()
                it.reset()
                it.release()
            } catch (_: Exception) {
            }
        }
        mediaPlayer = null
    }
}
