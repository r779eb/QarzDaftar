package com.dokon.qarzdaftar.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.dokon.qarzdaftar.data.AppDatabase
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupExporter {

    suspend fun zaxiraYaratish(context: Context, db: AppDatabase): File {
        val papka = File(context.filesDir, "backup").apply { if (!exists()) mkdirs() }
        val vaqt = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fayl = File(papka, "zaxira_$vaqt.json")

        val qarzdorlar = db.qarzDao().qarzdorlarFlow().first()
        val yozuvlar = db.qarzDao().hammaYozuvlar().first()
        val kassa = db.kassaDao().hammaYozuvlar().first()
        val foizMijozlar = db.foizDao().hammaMijozlar().first()

        val natija = JSONObject()
        natija.put("yaratilgan_vaqt", System.currentTimeMillis())

        natija.put("qarzdorlar", JSONArray().apply {
            qarzdorlar.forEach {
                put(JSONObject().apply { put("id", it.id); put("ism", it.ism); put("telefon", it.telefon) })
            }
        })

        natija.put("qarz_yozuvlari", JSONArray().apply {
            yozuvlar.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("qarzdorId", it.qarzdorId); put("summa", it.summa)
                    put("mahsulotlar", it.mahsulotlar); put("muddat", it.muddat)
                    put("bolim", it.bolim); put("sana", it.sana)
                })
            }
        })

        natija.put("kassa_yozuvlari", JSONArray().apply {
            kassa.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("turi", it.turi); put("summa", it.summa)
                    put("izoh", it.izoh); put("sana", it.sana)
                })
            }
        })

        natija.put("foiz_mijozlari", JSONArray().apply {
            foizMijozlar.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("ism", it.ism); put("summa", it.summa)
                    put("foizStavka", it.foizStavka); put("turi", it.turi); put("sana", it.sana)
                })
            }
        })

        fayl.writeText(natija.toString(2))
        return fayl
    }

    fun ulashish(context: Context, fayl: File) {
        val uri = FileProvider.getUriForFile(context, "com.dokon.qarzdaftar.fileprovider", fayl)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Zaxirani ulashish").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}
