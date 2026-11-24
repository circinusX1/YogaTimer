package com.sportandroid.timer

import android.content.Context
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class IntervalTimerViewModel : ViewModel() {

    // Interval in seconds (10..120)
    var intervalSeconds by mutableIntStateOf(30)
        private set

    var remainingSeconds by mutableIntStateOf(30)
        private set

    var changePositionDelaySeconds by mutableIntStateOf(0)
        private set

    var isRunning by mutableStateOf(false)
        private set

    // Selected sound URI (null = default notification sound)
    var selectedSoundUri by mutableStateOf<Uri?>(null)
        private set

    // Available system sounds
    var availableSounds by mutableStateOf<List<SoundItem>>(emptyList())
        private set

    private var timerJob: Job? = null
    private var currentRingtone: Ringtone? = null
    private var currentMediaPlayer: MediaPlayer? = null
    private var previewRingtone: Ringtone? = null

    data class SoundItem(
        val title: String,
        val uri: Uri
    )

    fun loadSystemSounds(context: Context) {
        val manager = RingtoneManager(context)
        manager.setType(RingtoneManager.TYPE_NOTIFICATION)

        val sounds = mutableListOf<SoundItem>()
        val cursor = manager.cursor
        while (cursor.moveToNext()) {
            val title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX)
            val uri = manager.getRingtoneUri(cursor.position)
            if (uri != null) {
                sounds.add(SoundItem(title ?: "Sound ${sounds.size + 1}", uri))
            }
        }
        cursor.close()

        // Always offer the default notification sound as first option
        val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        availableSounds = listOf(SoundItem("Default notification", defaultUri)) + sounds

        if (selectedSoundUri == null) {
            selectedSoundUri = defaultUri
        }
    }

    fun setInterval(seconds: Int) {
        if (!isRunning) {
            intervalSeconds = seconds.coerceIn(10, 120)
            remainingSeconds = intervalSeconds
        }
    }

    fun setChangePositionDelay(seconds: Int) {
        if (!isRunning) {
            changePositionDelaySeconds = seconds.coerceIn(0, 30)
        }
    }

    fun selectSound(uri: Uri) {
        selectedSoundUri = uri
    }

    fun previewSound(context: Context, uri: Uri) {
        previewRingtone?.stop()
        previewRingtone = RingtoneManager.getRingtone(context, uri)?.also { it.play() }
    }

    fun startTimer(context: Context) {
        if (isRunning) return

        stopTimer() // safety

        isRunning = true
        remainingSeconds = intervalSeconds

        timerJob = viewModelScope.launch {
            while (isActive) {
                while (remainingSeconds > 0) {
                    delay(1000L)
                    remainingSeconds--
                }
                playBeep(context)
                remainingSeconds = changePositionDelaySeconds
                while (remainingSeconds > 0) {
                    delay(1000L)
                    remainingSeconds--
                }
                playQuietBeep(context)
                remainingSeconds = intervalSeconds
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        isRunning = false
        remainingSeconds = intervalSeconds
        currentRingtone?.stop()
        currentRingtone = null
        currentMediaPlayer?.release()
        currentMediaPlayer = null
        previewRingtone?.stop()
        previewRingtone = null
    }

    private fun playBeep(context: Context) {
        try {
            currentMediaPlayer?.release()
            currentMediaPlayer = null
            currentRingtone?.stop()
            val uri = selectedSoundUri
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            currentRingtone = RingtoneManager.getRingtone(context, uri)
            currentRingtone?.play()
        } catch (e: Exception) {
            // Fallback: try system default
            try {
                val fallback = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                RingtoneManager.getRingtone(context, fallback)?.play()
            } catch (_: Exception) {
                // silent fail
            }
        }
    }

    private fun playQuietBeep(context: Context) {
        currentRingtone?.stop()
        currentRingtone = null
        currentMediaPlayer?.release()
        currentMediaPlayer = null

        val uri = selectedSoundUri
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        try {
            playMediaPlayer(context, uri)
        } catch (e: Exception) {
            try {
                playMediaPlayer(
                    context,
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                )
            } catch (_: Exception) {
                // Keep the timer running if a sound cannot be played.
            }
        }
    }

    private fun playMediaPlayer(context: Context, uri: Uri) {
        val player = MediaPlayer.create(context, uri)
            ?: throw IllegalStateException("Unable to create media player for $uri")
        player.setVolume(0.5f, 0.5f)
        player.setOnCompletionListener {
            it.release()
            if (currentMediaPlayer === it) {
                currentMediaPlayer = null
            }
        }
        currentMediaPlayer = player
        player.start()
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
