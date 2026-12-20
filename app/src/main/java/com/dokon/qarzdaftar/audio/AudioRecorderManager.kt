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
        val papka = File(context.filesDir, "audio").apply { if (!exists()) mkdirs() }
        val vaqt = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fayl = File(papka, "ovoz_$vaqt.m4a")

        recorder = yangiRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(96000)
            setAudioSamplingRate(44100)
            setOutputFile(fayl.absolutePath)
            prepare()
            start()
        }
        joriyFayl = fayl
        return fayl
    }

    fun yozishniToxtatish(): File? {
        return try {
            recorder?.apply {
                stop()
                release()
            }
            recorder = null
            joriyFayl
        } catch (e: Exception) {
            recorder?.release()
            recorder = null
            null
        }
    }

    fun bekorQilish() {
        try {
            recorder?.apply {
                stop()
                release()
            }
        } catch (_: Exception) {
        } finally {
            recorder = null
            joriyFayl?.delete()
            joriyFayl = null
        }
    }
}
