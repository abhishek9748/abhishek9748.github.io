package com.earscroll.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import android.view.KeyEvent

class EarScrollService : Service() {
    private var session: MediaSession? = null
    private var silence: AudioTrack? = null
    @Volatile private var audioRunning = false
    private var audioThread: Thread? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(41, notification())
        session = MediaSession(this, "EarScroll").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onSkipToNext() { ScrollAccessibilityService.instance?.scroll(1) }
                override fun onSkipToPrevious() { ScrollAccessibilityService.instance?.scroll(-1) }
                override fun onPlay() { ScrollAccessibilityService.instance?.toggleAuto(); setPlayingState() }
                override fun onPause() { ScrollAccessibilityService.instance?.toggleAuto(); setPlayingState() }
                override fun onMediaButtonEvent(mediaButtonIntent: Intent): Boolean {
                    val event = mediaButtonIntent.getParcelableExtra<KeyEvent>(Intent.EXTRA_KEY_EVENT)
                    if (event?.action == KeyEvent.ACTION_DOWN) {
                        when (event.keyCode) {
                            KeyEvent.KEYCODE_MEDIA_NEXT -> { ScrollAccessibilityService.instance?.scroll(1); return true }
                            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> { ScrollAccessibilityService.instance?.scroll(-1); return true }
                            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PLAY, KeyEvent.KEYCODE_MEDIA_PAUSE -> { ScrollAccessibilityService.instance?.toggleAuto(); setPlayingState(); return true }
                        }
                    }
                    return true
                }
            })
            setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS)
            setSessionActivity(PendingIntent.getActivity(this@EarScrollService, 0, Intent(this@EarScrollService, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            setPlaybackState(PlaybackState.Builder().setActions(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS).setState(PlaybackState.STATE_PLAYING, 0, 1f).build())
            isActive = true
        }
        startSilentAudio()
    }

    private fun setPlayingState() {
        session?.setPlaybackState(PlaybackState.Builder().setActions(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS).setState(PlaybackState.STATE_PLAYING, 0, 1f).build())
    }

    private fun startSilentAudio() {
        val sampleRate = 8000
        val min = AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT).coerceAtLeast(1024)
        silence = AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).setAudioFormat(AudioFormat.Builder().setSampleRate(sampleRate).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setBufferSizeInBytes(min).setTransferMode(AudioTrack.MODE_STREAM).build()
        val zeros = ByteArray(min)
        silence?.play()
        audioRunning = true
        audioThread = Thread {
            while (audioRunning && !Thread.currentThread().isInterrupted) {
                try { silence?.write(zeros, 0, zeros.size) } catch (_: Exception) { break }
            }
        }.apply { name = "EarScrollSilentAudio"; start() }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("earscroll", "EarScroll", NotificationManager.IMPORTANCE_LOW))
    }
    private fun notification(): Notification {
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "earscroll").setContentTitle("EarScroll is active").setContentText("Earbud media buttons control scrolling").setSmallIcon(android.R.drawable.ic_media_play).setContentIntent(open).setOngoing(true).build() else @Suppress("DEPRECATION") Notification.Builder(this).setContentTitle("EarScroll is active").setContentText("Earbud media buttons control scrolling").setSmallIcon(android.R.drawable.ic_media_play).setContentIntent(open).setOngoing(true).build()
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY
    override fun onDestroy() {
        audioRunning = false
        audioThread?.interrupt()
        session?.isActive = false
        session?.release()
        try { silence?.pause(); silence?.flush(); silence?.release() } catch (_: Exception) {}
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
