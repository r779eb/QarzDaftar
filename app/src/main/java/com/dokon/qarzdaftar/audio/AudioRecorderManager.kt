package com.dokon.qarzdaftar.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AudioRecorderManager(private val context: Context) {

    private var recorder: MediaRecorder? = null
    var joriyFayl: File? = null
        private set

    private fun yangiRecorder(): MediaRecorder {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
    }

    fun yozishniBoshlash(): File {
        bekorQilish()

        val papka = File(context.filesDir, "audio").apply { if (!exists()) mkdirs() }
        val vaqt = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fayl = File(papka, "ovoz_$vaqt.m4a")

        val mr = yangiRecorder()
        try {
            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioChannels(1)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(22050)
                setOutputFile(fayl.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            joriyFayl = fayl
            return fayl
        } catch (e: Exception) {
            try {
                mr.release()
            } catch (_: Exception) {
            }
            recorder = null
            joriyFayl = null
            throw e
        }
    }

    fun yozishniToxtatish(): File? {
        val mr = recorder ?: return null
        val fayl = joriyFayl
        return try {
            mr.stop()
            mr.release()
            if (fayl != null && fayl.exists() && fayl.length() > 0L) fayl else null
        } catch (e: Exception) {
            try {
                mr.release()
            } catch (_: Exception) {
            }
            fayl?.delete()
            null
        } finally {
            recorder = null
            joriyFayl = null
        }
    }

    fun bekorQilish() {
        val mr = recorder
        recorder = null
        try {
            mr?.stop()
        } catch (_: Exception) {
        }
        try {
            mr?.release()
        } catch (_: Exception) {
        }
        joriyFayl?.delete()
        joriyFayl = null
    }
}
