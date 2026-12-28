package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.SystemClock
import com.example.ui.model.AudioSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * 100% offline, zero-asset-bloat procedural PCM audio engine for Doce Forno.
 * Synthesizes a cozy music-box waltz loop and crisp tactile sound effects on
 * background threads with strict lifecycle management and throttle protection.
 */
class BakeryAudioEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var settings = AudioSettings()

    @Volatile
    private var isForeground = true

    private var musicJob: Job? = null
    private var lastFrostSfxMs = 0L
    private var lastTickSfxMs = 0L

    // Cozy major-7th French patisserie waltz melody (Hz)
    private val musicNotes = floatArrayOf(
        523.25f, 659.25f, 783.99f, 659.25f, // C5 E5 G5 E5
        587.33f, 698.46f, 880.00f, 698.46f, // D5 F5 A5 F5
        523.25f, 659.25f, 987.77f, 783.99f, // C5 E5 B5 G5
        493.88f, 587.33f, 783.99f, 659.25f  // B4 D5 G5 E5
    )

    // Pre-synthesized short PCM buffers reused across plays (zero runtime GC)
    private val bellSfx = synthBell()
    private val mixerSfx = synthMixer()
    private val frostSfx = synthFrost()
    private val toppingSfx = synthPop(740f, 0.08f)
    private val clickSfx = synthPop(540f, 0.045f)
    private val coinSfx = synthArpeggio(floatArrayOf(987.77f, 1318.51f, 1567.98f), 0.07f)
    private val ovenStartSfx = synthWarmChime(440f, 554.37f)
    private val ovenPerfectSfx = synthArpeggio(floatArrayOf(659.25f, 783.99f, 1046.5f), 0.09f)
    private val ovenBadSfx = synthToneSlide(310f, 195f, 0.22f)
    private val celebrationSfx = synthArpeggio(floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f, 1318.51f), 0.09f)
    private val orderLostSfx = synthToneSlide(392f, 220f, 0.34f)
    private val upgradeSfx = synthArpeggio(floatArrayOf(587.33f, 783.99f, 1174.66f), 0.08f)
    private val ovenTickSfx = synthPop(880f, 0.03f)

    fun updateSettings(newSettings: AudioSettings) {
        settings = newSettings
        syncMusicPlayback()
    }

    fun setForeground(foreground: Boolean) {
        isForeground = foreground
        syncMusicPlayback()
    }

    private fun syncMusicPlayback() {
        val shouldPlay = isForeground && settings.musicEnabled && settings.musicVolume > 0.01f
        if (shouldPlay && musicJob?.isActive != true) {
            startMusicLoop()
        } else if (!shouldPlay && musicJob != null) {
            musicJob?.cancel()
            musicJob = null
        }
    }

    private fun startMusicLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            var noteIndex = 0
            while (isActive) {
                val cfg = settings
                if (!isForeground || !cfg.musicEnabled || cfg.musicVolume <= 0.01f) break
                val freq = musicNotes[noteIndex % musicNotes.size]
                noteIndex++
                val pcm = synthMusicBoxNote(freq, 0.42f, cfg.musicVolume * 0.28f)
                playPcmOneShot(pcm, AudioAttributes.USAGE_GAME, AudioAttributes.CONTENT_TYPE_MUSIC)
                delay(430L)
            }
        }
    }

    fun playBell() = triggerSfx(bellSfx)
    fun playMixer() = triggerSfx(mixerSfx)
    fun playToppingPop() = triggerSfx(toppingSfx)
    fun playClick() = triggerSfx(clickSfx)
    fun playOvenStart() = triggerSfx(ovenStartSfx)
    fun playOvenResult(perfect: Boolean) = triggerSfx(if (perfect) ovenPerfectSfx else ovenBadSfx)
    fun playCoinBurst() = triggerSfx(coinSfx)
    fun playCelebration() = triggerSfx(celebrationSfx)
    fun playOrderLost() = triggerSfx(orderLostSfx)
    fun playUpgrade() = triggerSfx(upgradeSfx)

    fun playFrostSpread() {
        val now = SystemClock.elapsedRealtime()
        if (now - lastFrostSfxMs < 140L) return
        lastFrostSfxMs = now
        triggerSfx(frostSfx)
    }

    fun playOvenTick() {
        val now = SystemClock.elapsedRealtime()
        if (now - lastTickSfxMs < 260L) return
        lastTickSfxMs = now
        triggerSfx(ovenTickSfx)
    }

    private fun triggerSfx(baseSamples: ShortArray) {
        val cfg = settings
        if (!isForeground || !cfg.sfxEnabled || cfg.sfxVolume <= 0.01f) return
        val vol = cfg.sfxVolume.coerceIn(0f, 1f)
        scope.launch {
            val scaled = if (vol >= 0.99f) {
                baseSamples
            } else {
                ShortArray(baseSamples.size) { i -> (baseSamples[i] * vol).toInt().toShort() }
            }
            playPcmOneShot(scaled, AudioAttributes.USAGE_GAME, AudioAttributes.CONTENT_TYPE_SONIFICATION)
        }
    }

    private fun playPcmOneShot(samples: ShortArray, usage: Int, contentType: Int) {
        var track: AudioTrack? = null
        try {
            val byteSize = samples.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(byteSize)
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(usage)
                        .setContentType(contentType)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val playDurationMs = (samples.size * 1000L / sampleRate) + 35L
            Thread.sleep(playDurationMs.coerceAtMost(900L))
        } catch (_: Throwable) {
            // Silently ignore on headless/emulator devices without audio hardware
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun synthMusicBoxNote(freq: Float, durationSec: Float, amp: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 6.5f) * (1f - exp(-t * 160f))
            val wave = sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * (freq * 2f) * t) * 0.28
            (wave * env * amp * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun synthBell(): ShortArray {
        val count = (sampleRate * 0.36f).toInt()
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 7.5f)
            val w = sin(2.0 * PI * 1318.5 * t) * 0.65 + sin(2.0 * PI * 2637.0 * t) * 0.35
            (w * env * 0.50 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthMixer(): ShortArray {
        val count = (sampleRate * 0.14f).toInt()
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val wobble = 180.0 + sin(2.0 * PI * 28.0 * t) * 55.0
            val env = sin(PI * (i.toFloat() / count)).toFloat()
            (sin(2.0 * PI * wobble * t) * env * 0.28 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthFrost(): ShortArray {
        val count = (sampleRate * 0.08f).toInt()
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val freq = 380f + (i.toFloat() / count) * 240f
            val env = sin(PI * (i.toFloat() / count)).toFloat()
            (sin(2.0 * PI * freq * t) * env * 0.18 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthPop(freq: Float, durationSec: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val f = freq + (i.toFloat() / count) * 280f
            val env = exp(-t * 28f)
            (sin(2.0 * PI * f * t) * env * 0.40 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthWarmChime(f1: Float, f2: Float): ShortArray {
        val count = (sampleRate * 0.24f).toInt()
        return ShortArray(count) { i ->
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 10f)
            val w = 0.5 * sin(2.0 * PI * f1 * t) + 0.5 * sin(2.0 * PI * f2 * t)
            (w * env * 0.36 * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthToneSlide(startHz: Float, endHz: Float, durationSec: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        var phase = 0.0
        return ShortArray(count) { i ->
            val frac = i.toFloat() / count
            val f = startHz + (endHz - startHz) * frac
            phase += 2.0 * PI * f / sampleRate
            val env = (1f - frac) * 0.38f
            (sin(phase) * env * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthArpeggio(notes: FloatArray, noteDurSec: Float): ShortArray {
        val perNote = (sampleRate * noteDurSec).toInt()
        val total = perNote * notes.size
        val out = ShortArray(total)
        for (n in notes.indices) {
            val f = notes[n]
            val offset = n * perNote
            for (i in 0 until perNote) {
                val t = i.toFloat() / sampleRate
                val env = exp(-t * 11f)
                val v = sin(2.0 * PI * f * t) * env * 0.38 * Short.MAX_VALUE
                out[offset + i] = v.toInt().toShort()
            }
        }
        return out
    }

    fun release() {
        musicJob?.cancel()
        musicJob = null
        scope.cancel()
    }
}
