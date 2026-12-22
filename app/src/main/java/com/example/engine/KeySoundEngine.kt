package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.data.SoundProfile
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Ultra-low-latency synthesized key sound engine backed by SoundPool.
 * Generates tiny mono 16-bit PCM WAV buffers once (~3-5 KB each) so there are zero
 * bloated audio assets and zero GC allocations during fast typing.
 */
class KeySoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private var soundPool: SoundPool? = null
    private val loadedIds = mutableMapOf<SoundProfile, Int>()

    @Volatile
    private var initialized = false

    fun warmUp() {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build()
            soundPool = pool

            val dir = File(appContext.cacheDir, "gloss_snd").apply { mkdirs() }
            listOf(
                SoundProfile.CRYSTAL,
                SoundProfile.THOCK,
                SoundProfile.DROP,
                SoundProfile.TYPEWRITER
            ).forEach { profile ->
                val file = File(dir, "${profile.id}.wav")
                if (!file.exists() || file.length() < 64L) {
                    writeWav(file, synthesize(profile))
                }
                val id = pool.load(file.absolutePath, 1)
                if (id > 0) loadedIds[profile] = id
            }
            initialized = true
        }
    }

    fun play(profile: SoundProfile, volume: Float, pitchVariant: Float = 1.0f) {
        if (profile == SoundProfile.SILENT || volume <= 0.01f) return
        if (!initialized) warmUp()
        val id = loadedIds[profile] ?: return
        val v = volume.coerceIn(0f, 1f)
        val rate = pitchVariant.coerceIn(0.88f, 1.15f)
        soundPool?.play(id, v, v, 1, 0, rate)
    }

    fun release() {
        synchronized(this) {
            soundPool?.release()
            soundPool = null
            loadedIds.clear()
            initialized = false
        }
    }

    private fun synthesize(profile: SoundProfile): ShortArray {
        val sampleRate = 22050
        val durationSec = when (profile) {
            SoundProfile.CRYSTAL -> 0.032
            SoundProfile.THOCK -> 0.052
            SoundProfile.DROP -> 0.068
            SoundProfile.TYPEWRITER -> 0.042
            SoundProfile.SILENT -> 0.01
        }
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        val rng = Random(42)

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env: Double
            val sample: Double
            when (profile) {
                SoundProfile.CRYSTAL -> {
                    env = exp(-t * 145.0)
                    val tone = sin(2.0 * PI * 1980.0 * t) * 0.55 +
                        sin(2.0 * PI * 3140.0 * t) * 0.30
                    val click = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 600.0) * 0.25
                    sample = (tone + click) * env
                }
                SoundProfile.THOCK -> {
                    env = exp(-t * 88.0)
                    val pitch = 240.0 * exp(-t * 28.0) + 95.0
                    val body = sin(2.0 * PI * pitch * t) * 0.85
                    val knock = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 280.0) * 0.32
                    sample = (body + knock) * env
                }
                SoundProfile.DROP -> {
                    env = exp(-t * 58.0) * (1.0 - exp(-t * 900.0))
                    val sweep = 520.0 + (1250.0 * t / durationSec)
                    sample = sin(2.0 * PI * sweep * t) * env * 0.85
                }
                SoundProfile.TYPEWRITER -> {
                    env = exp(-t * 120.0)
                    val noise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 260.0) * 0.65
                    val ping = sin(2.0 * PI * 1240.0 * t) * 0.40
                    sample = (noise + ping) * env
                }
                SoundProfile.SILENT -> sample = 0.0
            }
            val clamped = (sample * 24000.0).coerceIn(-32767.0, 32767.0)
            out[i] = clamped.toInt().toShort()
        }
        return out
    }

    private fun writeWav(target: File, pcm: ShortArray) {
        val sampleRate = 22050
        val byteRate = sampleRate * 2
        val dataSize = pcm.size * 2
        val bos = ByteArrayOutputStream(44 + dataSize)

        fun writeStr(s: String) = bos.write(s.toByteArray(Charsets.US_ASCII))
        fun writeIntLE(v: Int) {
            bos.write(v and 0xFF)
            bos.write((v ushr 8) and 0xFF)
            bos.write((v ushr 16) and 0xFF)
            bos.write((v ushr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            bos.write(v and 0xFF)
            bos.write((v ushr 8) and 0xFF)
        }

        writeStr("RIFF")
        writeIntLE(36 + dataSize)
        writeStr("WAVE")
        writeStr("fmt ")
        writeIntLE(16)
        writeShortLE(1) // PCM
        writeShortLE(1) // mono
        writeIntLE(sampleRate)
        writeIntLE(byteRate)
        writeShortLE(2) // block align
        writeShortLE(16) // bits per sample
        writeStr("data")
        writeIntLE(dataSize)
        for (s in pcm) {
            writeShortLE(s.toInt())
        }
        FileOutputStream(target).use { it.write(bos.toByteArray()) }
    }
}
