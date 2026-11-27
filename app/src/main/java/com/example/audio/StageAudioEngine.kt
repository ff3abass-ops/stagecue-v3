package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.example.model.CueBehavior
import com.example.model.SceneCue
import com.example.model.SynthPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time stage audio engine combining a 29-preset 44.1kHz PCM AudioTrack synthesizer
 * (including tailored Neverland theatrical cues) with MediaPlayer playback for local MP3/WAV files.
 */
class StageAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _activeCueIds = MutableStateFlow<Set<String>>(emptySet())
    val activeCueIds: StateFlow<Set<String>> = _activeCueIds.asStateFlow()

    @Volatile
    private var masterVolume: Float = 0.80f

    private val cueVolumes = ConcurrentHashMap<String, Float>()
    private val synthJobs = ConcurrentHashMap<String, Job>()
    private val mediaPlayers = ConcurrentHashMap<String, MediaPlayer>()
    private val mediaFadeJobs = ConcurrentHashMap<String, Job>()

    fun setMasterVolume(volume: Float) {
        masterVolume = volume.coerceIn(0f, 1f)
        refreshAllMediaVolumes()
    }

    fun setCueVolume(cueId: String, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        cueVolumes[cueId] = clamped
        mediaPlayers[cueId]?.let { player ->
            val effective = (masterVolume * clamped).coerceIn(0f, 1f)
            runCatching { player.setVolume(effective, effective) }
        }
    }

    private fun refreshAllMediaVolumes() {
        mediaPlayers.forEach { (id, player) ->
            val cueGain = cueVolumes[id] ?: 1.0f
            val effective = (masterVolume * cueGain).coerceIn(0f, 1f)
            runCatching { player.setVolume(effective, effective) }
        }
    }

    fun toggleCue(cue: SceneCue) {
        if (isPlaying(cue.id)) {
            stopCue(cue.id)
        } else {
            playCue(cue)
        }
    }

    fun isPlaying(cueId: String): Boolean = _activeCueIds.value.contains(cueId)

    fun playCue(cue: SceneCue) {
        stopCue(cue.id)
        cueVolumes[cue.id] = cue.volume.coerceIn(0f, 1f)
        _activeCueIds.update { it + cue.id }

        if (cue.isCustomFile && !cue.customAudioPath.isNullOrBlank()) {
            playCustomAudioFile(cue.id, cue.customAudioPath, cue.behavior == CueBehavior.LOOP)
        } else {
            val preset = cue.preset ?: SynthPreset.AMBIENT_DRONE
            playSynthPreset(cue.id, preset, cue.behavior)
        }
    }

    fun previewPreset(preset: SynthPreset, behavior: CueBehavior, previewId: String = "__preview__") {
        stopCue(previewId)
        cueVolumes[previewId] = 1.0f
        _activeCueIds.update { it + previewId }
        playSynthPreset(previewId, preset, behavior)
    }

    fun stopCue(cueId: String) {
        synthJobs.remove(cueId)?.cancel()
        mediaFadeJobs.remove(cueId)?.cancel()
        mediaPlayers.remove(cueId)?.let { player ->
            runCatching {
                if (player.isPlaying) player.stop()
                player.release()
            }
        }
        _activeCueIds.update { it - cueId }
    }

    fun stopAll() {
        val ids = _activeCueIds.value.toList()
        ids.forEach { stopCue(it) }
        synthJobs.values.forEach { it.cancel() }
        synthJobs.clear()
        mediaFadeJobs.values.forEach { it.cancel() }
        mediaFadeJobs.clear()
        mediaPlayers.values.forEach { player ->
            runCatching {
                if (player.isPlaying) player.stop()
                player.release()
            }
        }
        mediaPlayers.clear()
        _activeCueIds.value = emptySet()
    }

    fun release() {
        stopAll()
    }

    private fun playCustomAudioFile(cueId: String, filePath: String, isLooping: Boolean) {
        val file = File(filePath)
        if (!file.exists()) {
            _activeCueIds.update { it - cueId }
            return
        }

        runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(file.absolutePath)
                this.isLooping = isLooping
                prepare()
                setVolume(0f, 0f)
                setOnCompletionListener {
                    if (!isLooping) {
                        stopCue(cueId)
                    }
                }
                setOnErrorListener { _, _, _ ->
                    stopCue(cueId)
                    true
                }
                start()
            }
            mediaPlayers[cueId] = player

            val fadeSteps = if (isLooping) 16 else 4
            val stepDelay = if (isLooping) 40L else 20L
            mediaFadeJobs[cueId] = scope.launch {
                for (step in 1..fadeSteps) {
                    if (!isActive) break
                    val factor = step.toFloat() / fadeSteps.toFloat()
                    val cueGain = cueVolumes[cueId] ?: 1.0f
                    val vol = (masterVolume * cueGain * factor).coerceIn(0f, 1f)
                    runCatching { player.setVolume(vol, vol) }
                    delay(stepDelay)
                }
            }
        }.onFailure {
            _activeCueIds.update { it - cueId }
        }
    }

    private fun playSynthPreset(cueId: String, preset: SynthPreset, behavior: CueBehavior) {
        val job = scope.launch {
            val sampleRate = 44100
            val bufferFrames = 2048
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferFrames * 2)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(minBufBytes * 2)
                .build()

            val buffer = ShortArray(bufferFrames)
            val isOneShot = behavior == CueBehavior.SFX
            val sfxDurationSeconds = when (preset) {
                SynthPreset.WOOD_KNOCK -> 1.15
                SynthPreset.STAGE_ALERT -> 1.80
                SynthPreset.LOW_RUMBLE -> 2.40
                SynthPreset.SUDDEN_STING -> 1.65
                SynthPreset.CORRIDOR_FREEZE -> 2.10
                SynthPreset.MONSTER_ROAR_IMPACT -> 3.30
                SynthPreset.GONG_STRIKE -> 3.40
                SynthPreset.SWORD_CLASH -> 1.25
                SynthPreset.APPLAUSE_BURST -> 3.20
                SynthPreset.HEARTBEAT_JOLT -> 1.50
                else -> 2.00
            }
            val maxSamples = if (isOneShot) (sampleRate * sfxDurationSeconds).toLong() else Long.MAX_VALUE
            val fadeInSamples = (sampleRate * (if (isOneShot) 0.015 else 0.70)).toDouble()

            var sampleIndex = 0L
            var lpFilter1 = 0.0
            var lpFilter2 = 0.0
            var pinkB0 = 0.0
            var pinkB1 = 0.0
            var pinkB2 = 0.0
            val rng = Random(cueId.hashCode())

            val celticNotes = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25, 440.00, 392.00)
            val cyberNotes = doubleArrayOf(65.41, 65.41, 77.78, 98.00, 65.41, 73.42, 87.31, 98.00)
            // Eerie-sweet Neverland lullaby motif (A4 - E5 - C5 - B4 - A4 - F5 - E5 - G#4)
            val musicBoxNotes = doubleArrayOf(440.0, 659.25, 523.25, 493.88, 440.0, 698.46, 659.25, 415.30)

            try {
                track.play()
                while (isActive && sampleIndex < maxSamples) {
                    var framesToWrite = 0
                    val cueGain = (cueVolumes[cueId] ?: 1.0f).toDouble()
                    for (i in 0 until bufferFrames) {
                        if (sampleIndex >= maxSamples) break
                        val t = sampleIndex.toDouble() / sampleRate.toDouble()
                        val fadeIn = (sampleIndex.toDouble() / fadeInSamples).coerceIn(0.0, 1.0)

                        val raw = when (preset) {
                            SynthPreset.AMBIENT_DRONE -> {
                                val breath = 0.78 + 0.22 * sin(2.0 * PI * 0.14 * t)
                                val base = sin(2.0 * PI * 110.0 * t) * 0.42
                                val fifth = sin(2.0 * PI * 164.81 * t + 0.3) * 0.26
                                val octave = sin(2.0 * PI * 220.0 * t + 0.7) * 0.16
                                val shimmer = sin(2.0 * PI * 329.63 * t) * (0.07 + 0.05 * sin(2.0 * PI * 0.21 * t))
                                (base + fifth + octave + shimmer) * breath * 0.55
                            }

                            SynthPreset.NIGHT_WIND -> {
                                val white = rng.nextDouble() * 2.0 - 1.0
                                pinkB0 = 0.997 * pinkB0 + white * 0.029
                                pinkB1 = 0.985 * pinkB1 + white * 0.032
                                val pink = (pinkB0 + pinkB1) * 1.4
                                val gust = 0.35 + 0.65 * (0.5 + 0.5 * sin(2.0 * PI * 0.16 * t))
                                val cutoff = 0.02 + 0.05 * gust
                                lpFilter1 += cutoff * (pink - lpFilter1)
                                lpFilter2 += (cutoff * 0.85) * (lpFilter1 - lpFilter2)
                                val whistle = sin(2.0 * PI * (310.0 + 45.0 * sin(2.0 * PI * 0.11 * t)) * t) * 0.04 * gust
                                (lpFilter2 * 1.6 + whistle) * (0.45 + 0.55 * gust)
                            }

                            SynthPreset.STEADY_RAIN -> {
                                val white = rng.nextDouble() * 2.0 - 1.0
                                pinkB0 = 0.992 * pinkB0 + white * 0.04
                                pinkB1 = 0.96 * pinkB1 + white * 0.07
                                pinkB2 = 0.82 * pinkB2 + white * 0.16
                                val rainBed = (pinkB0 * 0.35 + pinkB1 * 0.45 + pinkB2 * 0.35)
                                lpFilter1 += 0.22 * (rainBed - lpFilter1)
                                val droplet = if (rng.nextDouble() < 0.0025) (rng.nextDouble() * 0.22) else 0.0
                                (lpFilter1 * 0.65 + droplet) * 0.75
                            }

                            SynthPreset.OCEAN_WAVES -> {
                                val white = rng.nextDouble() * 2.0 - 1.0
                                pinkB0 = 0.995 * pinkB0 + white * 0.035
                                val swell = 0.25 + 0.75 * (0.5 + 0.5 * sin(2.0 * PI * 0.12 * t - PI / 2.0))
                                val cutoff = 0.03 + 0.14 * swell
                                lpFilter1 += cutoff * (pinkB0 * 1.8 - lpFilter1)
                                val deep = sin(2.0 * PI * 52.0 * t) * 0.12 * swell
                                (lpFilter1 * swell * 1.35 + deep) * 0.70
                            }

                            SynthPreset.FOREST_NIGHT -> {
                                val white = rng.nextDouble() * 2.0 - 1.0
                                lpFilter1 += 0.04 * (white - lpFilter1)
                                val breeze = lpFilter1 * 0.35
                                val cycle = t % 1.4
                                val cricketEnv = if (cycle < 0.45) {
                                    val pulse = sin(2.0 * PI * 18.0 * cycle).coerceAtLeast(0.0)
                                    pulse * 0.16
                                } else 0.0
                                val cricket = sin(2.0 * PI * 4120.0 * t) * cricketEnv
                                breeze + cricket
                            }

                            SynthPreset.CRACKLING_FIRE -> {
                                val white = rng.nextDouble() * 2.0 - 1.0
                                lpFilter1 += 0.06 * (white - lpFilter1)
                                val ember = lpFilter1 * 0.45 + sin(2.0 * PI * 68.0 * t) * 0.06
                                val pop = if (rng.nextDouble() < 0.0018) (rng.nextDouble() * 2.0 - 1.0) * 0.65 else 0.0
                                lpFilter2 += 0.45 * (pop - lpFilter2)
                                (ember + lpFilter2) * 0.80
                            }

                            SynthPreset.ORPHANAGE_MUSIC_BOX -> {
                                val stepDur = 60.0 / 72.0 / 1.5
                                val stepIdx = (t / stepDur).toInt()
                                val dt = t % stepDur
                                val noteFreq = musicBoxNotes[stepIdx % musicBoxNotes.size]
                                val bellEnv = exp(-dt * 4.2)
                                val bell = sin(2.0 * PI * noteFreq * dt) * 0.42 +
                                    sin(2.0 * PI * noteFreq * 2.0 * dt) * 0.14 * exp(-dt * 9.0) +
                                    sin(2.0 * PI * noteFreq * 3.0 * dt) * 0.05 * exp(-dt * 14.0)
                                val warmSub = sin(2.0 * PI * 110.0 * t) * 0.11
                                (bell * bellEnv + warmSub) * 0.72
                            }

                            SynthPreset.SUSPENSE_PULSE -> {
                                val beatPeriod = 60.0 / 82.0
                                val beatPhase = (t % beatPeriod) / beatPeriod
                                val pulseEnv = exp(-beatPhase * 4.8)
                                val sub = sin(2.0 * PI * 55.0 * t) * (0.35 + 0.65 * pulseEnv)
                                val sub2 = sin(2.0 * PI * 58.5 * t) * 0.25
                                val eerie = sin(2.0 * PI * 466.16 * t) * (0.04 + 0.04 * sin(2.0 * PI * 0.3 * t))
                                (sub * 0.65 + sub2 + eerie) * 0.65
                            }

                            SynthPreset.HOPEFUL_PAD -> {
                                val swell = 0.75 + 0.25 * sin(2.0 * PI * 0.18 * t)
                                val c3 = sin(2.0 * PI * 130.81 * t) * 0.32
                                val g3 = sin(2.0 * PI * 196.00 * t) * 0.24
                                val d4 = sin(2.0 * PI * 293.66 * t) * 0.18
                                val e4 = sin(2.0 * PI * 329.63 * t) * 0.14
                                val b4 = sin(2.0 * PI * 493.88 * t) * 0.07
                                (c3 + g3 + d4 + e4 + b4) * swell * 0.58
                            }

                            SynthPreset.SORROW_STRINGS -> {
                                val vibrato = 1.0 + 0.004 * sin(2.0 * PI * 4.8 * t)
                                val swell = 0.7 + 0.3 * sin(2.0 * PI * 0.13 * t)
                                val a2 = sin(2.0 * PI * 110.0 * vibrato * t) * 0.36
                                val c3 = sin(2.0 * PI * 130.81 * vibrato * t) * 0.24
                                val e3 = sin(2.0 * PI * 164.81 * vibrato * t) * 0.22
                                val b3 = sin(2.0 * PI * 246.94 * vibrato * t) * 0.12
                                (a2 + c3 + e3 + b3) * swell * 0.60
                            }

                            SynthPreset.TICKING_CLOCK -> {
                                val step = (t % 1.0)
                                val isTick = (t.toInt() % 2 == 0)
                                val dt = step
                                val env = if (dt < 0.09) exp(-dt * 55.0) else 0.0
                                val freq = if (isTick) 1280.0 else 960.0
                                val click = sin(2.0 * PI * freq * dt) * 0.65 + (rng.nextDouble() * 2.0 - 1.0) * 0.25
                                val bed = sin(2.0 * PI * 73.42 * t) * 0.08
                                click * env * 0.85 + bed
                            }

                            SynthPreset.ROYAL_FANFARE_BED -> {
                                val swell = 0.8 + 0.2 * sin(2.0 * PI * 0.25 * t)
                                val d3 = sin(2.0 * PI * 146.83 * t) * 0.30 + sin(2.0 * PI * 293.66 * t) * 0.18
                                val a3 = sin(2.0 * PI * 220.00 * t) * 0.26 + sin(2.0 * PI * 440.00 * t) * 0.12
                                val fSharp = sin(2.0 * PI * 369.99 * t) * 0.14
                                (d3 + a3 + fSharp) * swell * 0.55
                            }

                            SynthPreset.MYSTIC_CHOIR -> {
                                val vib1 = 1.0 + 0.005 * sin(2.0 * PI * 4.2 * t)
                                val vib2 = 1.0 + 0.005 * sin(2.0 * PI * 3.7 * t + 1.0)
                                val voice1 = sin(2.0 * PI * 220.0 * vib1 * t) * 0.26 + sin(2.0 * PI * 440.0 * vib1 * t) * 0.14
                                val voice2 = sin(2.0 * PI * 261.63 * vib2 * t) * 0.24 + sin(2.0 * PI * 523.25 * vib2 * t) * 0.10
                                val voice3 = sin(2.0 * PI * 329.63 * vib1 * t) * 0.20
                                val air = 0.72 + 0.28 * sin(2.0 * PI * 0.15 * t)
                                (voice1 + voice2 + voice3) * air * 0.58
                            }

                            SynthPreset.SAHARA_OUD_DRONE -> {
                                val d2 = sin(2.0 * PI * 73.42 * t) * 0.34
                                val a2 = sin(2.0 * PI * 110.0 * t) * 0.25
                                val eb3 = sin(2.0 * PI * 155.56 * t) * (0.14 + 0.08 * sin(2.0 * PI * 0.22 * t))
                                val fs3 = sin(2.0 * PI * 185.00 * t) * (0.10 + 0.06 * sin(2.0 * PI * 0.17 * t))
                                val beatPeriod = 60.0 / 74.0
                                val dt = t % beatPeriod
                                val drumEnv = exp(-dt * 12.0)
                                val drum = sin(2.0 * PI * (82.0 + 35.0 * exp(-dt * 24.0)) * dt) * drumEnv * 0.26
                                (d2 + a2 + eb3 + fs3) * 0.55 + drum
                            }

                            SynthPreset.TAIKO_WAR_BEAT -> {
                                val beatPeriod = 60.0 / 108.0
                                val dt = t % beatPeriod
                                val beatIndex = (t / beatPeriod).toInt() % 4
                                val accent = if (beatIndex == 0 || beatIndex == 2) 1.0 else 0.65
                                val env = exp(-dt * 8.5)
                                val pitch = 52.0 + 65.0 * exp(-dt * 30.0)
                                val drum = sin(2.0 * PI * pitch * dt) * env * accent * 0.72
                                val snap = (rng.nextDouble() * 2.0 - 1.0) * exp(-dt * 40.0) * 0.22 * accent
                                val drone = sin(2.0 * PI * 55.0 * t) * 0.12
                                (drum + snap + drone) * 0.80
                            }

                            SynthPreset.TEMPLE_BOWLS -> {
                                val cycle = t % 4.0
                                val env = exp(-cycle * 0.65)
                                val f1 = sin(2.0 * PI * 256.0 * t) * 0.38
                                val f2 = sin(2.0 * PI * 518.0 * t) * 0.20
                                val f3 = sin(2.0 * PI * 762.0 * t) * 0.10
                                val shimmer = 0.8 + 0.2 * sin(2.0 * PI * 2.2 * t)
                                (f1 + f2 + f3) * (0.35 + 0.65 * env) * shimmer * 0.60
                            }

                            SynthPreset.CELTIC_HARP_ARPEGGIO -> {
                                val stepDur = 60.0 / 86.0 / 2.0
                                val stepIdx = (t / stepDur).toInt()
                                val dt = t % stepDur
                                val noteFreq = celticNotes[stepIdx % celticNotes.size]
                                val env = exp(-dt * 5.2)
                                val pluck = sin(2.0 * PI * noteFreq * dt) * 0.55 +
                                    sin(2.0 * PI * noteFreq * 2.0 * dt) * 0.20 * exp(-dt * 12.0)
                                val pad = sin(2.0 * PI * 130.81 * t) * 0.14
                                pluck * env * 0.72 + pad
                            }

                            SynthPreset.STARSHIP_HUM -> {
                                val f1 = sin(2.0 * PI * 60.0 * t) * 0.38
                                val f2 = sin(2.0 * PI * 120.0 * t) * 0.22
                                val f3 = sin(2.0 * PI * 180.0 * t) * 0.10
                                val sweep = sin(2.0 * PI * 240.0 * t) * (0.08 + 0.06 * sin(2.0 * PI * 0.35 * t))
                                val white = rng.nextDouble() * 2.0 - 1.0
                                lpFilter1 += 0.03 * (white - lpFilter1)
                                (f1 + f2 + f3 + sweep + lpFilter1 * 0.25) * 0.65
                            }

                            SynthPreset.CYBER_PULSE -> {
                                val stepDur = 60.0 / 116.0 / 2.0
                                val stepIdx = (t / stepDur).toInt()
                                val dt = t % stepDur
                                val freq = cyberNotes[stepIdx % cyberNotes.size]
                                val env = exp(-dt * 9.0)
                                val sawApprox = (sin(2.0 * PI * freq * dt) * 0.6 +
                                    sin(2.0 * PI * freq * 2.0 * dt) * 0.3 +
                                    sin(2.0 * PI * freq * 3.0 * dt) * 0.18)
                                sawApprox * env * 0.68
                            }

                            SynthPreset.WOOD_KNOCK -> {
                                var hit = 0.0
                                val tapTimes = doubleArrayOf(0.0, 0.26, 0.54)
                                for (tapStart in tapTimes) {
                                    val dt = t - tapStart
                                    if (dt in 0.0..0.22) {
                                        val env = exp(-dt * 28.0)
                                        val bodyFreq = 165.0 + 180.0 * exp(-dt * 45.0)
                                        val body = sin(2.0 * PI * bodyFreq * dt) * 0.75
                                        val snap = (rng.nextDouble() * 2.0 - 1.0) * exp(-dt * 95.0) * 0.45
                                        hit += (body + snap) * env
                                    }
                                }
                                hit * 0.85
                            }

                            SynthPreset.STAGE_ALERT -> {
                                val env = exp(-t * 2.7)
                                val f1 = sin(2.0 * PI * 587.33 * t) * 0.45
                                val f2 = sin(2.0 * PI * 880.00 * t) * 0.25
                                val f3 = sin(2.0 * PI * 1479.98 * t) * 0.18 * exp(-t * 4.5)
                                val f4 = sin(2.0 * PI * 2349.32 * t) * 0.08 * exp(-t * 7.0)
                                (f1 + f2 + f3 + f4) * env * 0.80
                            }

                            SynthPreset.LOW_RUMBLE -> {
                                val env = exp(-t * 1.45)
                                val white = rng.nextDouble() * 2.0 - 1.0
                                lpFilter1 += 0.035 * (white - lpFilter1)
                                val dropFreq = 38.0 + 58.0 * exp(-t * 5.0)
                                val boom = sin(2.0 * PI * dropFreq * t) * 0.75 * exp(-t * 2.2)
                                val sub = sin(2.0 * PI * 42.0 * t) * 0.35
                                (boom + sub + lpFilter1 * 0.9) * env * 0.88
                            }

                            SynthPreset.SUDDEN_STING -> {
                                val env = exp(-t * 2.4)
                                val attack = (1.0 - exp(-t * 120.0))
                                val brass1 = sin(2.0 * PI * 220.0 * t) * 0.35
                                val brass2 = sin(2.0 * PI * 233.08 * t) * 0.30
                                val tritone = sin(2.0 * PI * 311.13 * t) * 0.25
                                val high = sin(2.0 * PI * 622.25 * t) * 0.16
                                val noise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 20.0) * 0.25
                                (brass1 + brass2 + tritone + high + noise) * env * attack * 0.85
                            }

                            SynthPreset.CORRIDOR_FREEZE -> {
                                val env = exp(-t * 1.75)
                                val icy = sin(2.0 * PI * 880.0 * t) * 0.25 +
                                    sin(2.0 * PI * 932.33 * t) * 0.22 +
                                    sin(2.0 * PI * 1244.51 * t) * 0.14
                                val drop = sin(2.0 * PI * (46.0 + 65.0 * exp(-t * 6.0)) * t) * 0.65 * exp(-t * 2.5)
                                (icy + drop) * env * 0.85
                            }

                            SynthPreset.MONSTER_ROAR_IMPACT -> {
                                val tremorEnv = exp(-t * 0.95)
                                val white = rng.nextDouble() * 2.0 - 1.0
                                lpFilter1 += 0.045 * (white - lpFilter1)
                                // Guttural monster growl modulated around 62-95 Hz
                                val growlFreq = 64.0 + 28.0 * sin(2.0 * PI * 3.2 * t)
                                val growl = sin(2.0 * PI * growlFreq * t) * 0.45 +
                                    sin(2.0 * PI * growlFreq * 1.5 * t) * 0.25
                                // Heavy gate slam at 1.95s
                                val slamDt = t - 1.95
                                val slam = if (slamDt in 0.0..0.45) {
                                    (sin(2.0 * PI * (45.0 + 75.0 * exp(-slamDt * 25.0)) * slamDt) * 0.8 +
                                        (rng.nextDouble() * 2.0 - 1.0) * 0.35 * exp(-slamDt * 18.0)) * exp(-slamDt * 6.5)
                                } else 0.0
                                (lpFilter1 * 1.1 + growl * 0.75) * tremorEnv * 0.75 + slam * 0.85
                            }

                            SynthPreset.GONG_STRIKE -> {
                                val env = exp(-t * 0.95)
                                val attack = (1.0 - exp(-t * 60.0))
                                val g1 = sin(2.0 * PI * 112.0 * t) * 0.38
                                val g2 = sin(2.0 * PI * 168.5 * t) * 0.25
                                val g3 = sin(2.0 * PI * 274.2 * t) * 0.18
                                val g4 = sin(2.0 * PI * 432.0 * t) * 0.12 * exp(-t * 1.5)
                                val wash = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 4.5) * 0.25
                                (g1 + g2 + g3 + g4 + wash) * env * attack * 0.85
                            }

                            SynthPreset.SWORD_CLASH -> {
                                val env = exp(-t * 3.8)
                                val m1 = sin(2.0 * PI * 1480.0 * t) * 0.32
                                val m2 = sin(2.0 * PI * 2130.0 * t) * 0.26
                                val m3 = sin(2.0 * PI * 3410.0 * t) * 0.20
                                val spark = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 28.0) * 0.55
                                (m1 + m2 + m3 + spark) * env * 0.85
                            }

                            SynthPreset.APPLAUSE_BURST -> {
                                val swell = (1.0 - exp(-t * 2.2)) * exp(-((t - 1.2).coerceAtLeast(0.0)) * 0.9)
                                val white = rng.nextDouble() * 2.0 - 1.0
                                lpFilter1 += 0.32 * (white - lpFilter1)
                                val clap = if (rng.nextDouble() < 0.04) (rng.nextDouble() * 2.0 - 1.0) * 0.55 else 0.0
                                (lpFilter1 * 0.65 + clap * 0.45) * swell * 0.85
                            }

                            SynthPreset.HEARTBEAT_JOLT -> {
                                var beat = 0.0
                                val thumps = doubleArrayOf(0.0, 0.28, 0.78, 1.06)
                                for ((idx, start) in thumps.withIndex()) {
                                    val dt = t - start
                                    if (dt in 0.0..0.24) {
                                        val isLub = idx % 2 == 0
                                        val env = exp(-dt * (if (isLub) 16.0 else 20.0))
                                        val freq = (if (isLub) 54.0 else 48.0) + 28.0 * exp(-dt * 28.0)
                                        beat += sin(2.0 * PI * freq * dt) * env * (if (isLub) 0.90 else 0.68)
                                    }
                                }
                                beat * 0.85
                            }
                        }

                        val tailFade = if (isOneShot && maxSamples - sampleIndex < 1000) {
                            (maxSamples - sampleIndex).toDouble() / 1000.0
                        } else {
                            1.0
                        }

                        val scaled = (raw * fadeIn * tailFade * masterVolume.toDouble() * cueGain)
                            .coerceIn(-0.98, 0.98)
                        buffer[i] = (scaled * Short.MAX_VALUE).toInt().toShort()
                        sampleIndex++
                        framesToWrite++
                    }

                    if (framesToWrite > 0 && isActive) {
                        track.write(buffer, 0, framesToWrite)
                    }
                }
            } finally {
                runCatching {
                    track.pause()
                    track.flush()
                    track.release()
                }
                if (isOneShot || !isActive) {
                    synthJobs.remove(cueId)
                    _activeCueIds.update { it - cueId }
                }
            }
        }
        synthJobs[cueId] = job
    }
}
