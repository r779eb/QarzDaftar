package com.dokon.qarzdaftar.ai

import com.dokon.qarzdaftar.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

data class AiNatija(
    val muvaffaqiyatli: Boolean,
    val matn: String? = null,
    val ism: String? = null,
    val summa: Double? = null,
    val mahsulotlar: String? = null,
    val muddat: String? = null,
    val bolim: String = "QARZ",
    val xato: String? = null
)

object AiParser {

    private const val WHISPER_URL = "https://api.groq.com/openai/v1/audio/transcriptions"
    private const val CHAT_URL = "https://api.groq.com/openai/v1/chat/completions"

    private const val SYSTEM_PROMPT = """
Sen o'zbek tilidagi qishloq do'koni egasi gaplaridan ma'lumot ajratib oluvchi yordamchisan.
Do'kon egasi un, kepak, yog', shakar, solyarka, benzin, avtol kabi mahsulotlarni qarzga beradi yoki ulardan foiz bilan pul beradi/oladi.
Sheva so'zlarni va qisqartmalarni tushun: "mln" = million, "ming" = ming, "yarimta" = 0.5 birlik, raqamlar so'z bilan aytilgan bo'lishi mumkin ("besh yuz ming" = 500000).
Gapdan faqat quyidagi JSON formatida javob qaytar, boshqa hech narsa yozma:
{
  "ism": "ismi yoki null",
  "summa": raqam yoki null,
  "mahsulotlar": "qisqa tavsif yoki null",
  "muddat": "agar aytilgan bo'lsa matn (masalan '2 oydan keyin'), aks holda null",
  "bolim": "QARZ" yoki "YOQILGI" yoki "FOIZ" (yoqilg'i/solyarka/benzin/avtol bo'lsa YOQILGI, foizga berish bo'lsa FOIZ, aks holda QARZ)
}
"""

    private data class SttNatija(val matn: String?, val xato: String?)

    private suspend fun audioniMatngaOtkazish(audioFile: File): SttNatija = withContext(Dispatchers.IO) {
        if (BuildConfig.GROQ_API_KEY.isBlank()) {
            return@withContext SttNatija(null, "GROQ_API_KEY bo'sh (GitHub Secret to'g'ri o'rnatilmagan)")
        }
        if (!audioFile.exists() || audioFile.length() == 0L) {
            return@withContext SttNatija(null, "Audio fayl topilmadi yoki bo'sh")
        }
        try {
            val boundary = "----QarzDaftar${UUID.randomUUID()}"
            val conn = (URL(WHISPER_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Authorization", "Bearer ${BuildConfig.GROQ_API_KEY}")
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
                connectTimeout = 20000
                readTimeout = 30000
            }

            val out = conn.outputStream
            fun yozish(matn: String) = out.write(matn.toByteArray(Charsets.UTF_8))

            yozish("--$boundary\r\n")
            yozish("Content-Disposition: form-data; name=\"model\"\r\n\r\n")
            yozish("whisper-large-v3\r\n")

            yozish("--$boundary\r\n")
            yozish("Content-Disposition: form-data; name=\"language\"\r\n\r\n")
            yozish("uz\r\n")

            yozish("--$boundary\r\n")
            yozish("Content-Disposition: form-data; name=\"file\"; filename=\"${audioFile.name}\"\r\n")
            yozish("Content-Type: audio/mp4\r\n\r\n")
            out.write(audioFile.readBytes())
            yozish("\r\n--$boundary--\r\n")
            out.flush()
            out.close()

            val kod = conn.responseCode
            val oqiladigan = if (kod in 200..299) conn.inputStream else conn.errorStream
            val javob = oqiladigan.bufferedReader().use { it.readText() }
            conn.disconnect()

            if (kod !in 200..299) {
                return@withContext SttNatija(null, "STT API xatosi ($kod): ${javob.take(200)}")
            }
            val matn = JSONObject(javob).optString("text").takeIf { it.isNotBlank() }
            if (matn == null) SttNatija(null, "STT bo'sh matn qaytardi") else SttNatija(matn, null)
        } catch (e: Exception) {
            SttNatija(null, "Tarmoq xatosi: ${e.javaClass.simpleName} ${e.message}")
        }
    }

    suspend fun matndanAjratish(matn: String): AiNatija = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("model", "llama-3.3-70b-versatile")
                put("temperature", 0.1)
                put("response_format", JSONObject().put("type", "json_object"))
                put("messages", JSONArray().apply {
                    put(JSONObject().apply { put("role", "system"); put("content", SYSTEM_PROMPT) })
                    put(JSONObject().apply { put("role", "user"); put("content", matn) })
                })
            }

            val conn = (URL(CHAT_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Authorization", "Bearer ${BuildConfig.GROQ_API_KEY}")
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 15000
                readTimeout = 25000
            }
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val kod = conn.responseCode
            val oqiladigan = if (kod in 200..299) conn.inputStream else conn.errorStream
            val javob = oqiladigan.bufferedReader().use { it.readText() }
            conn.disconnect()

            if (kod !in 200..299) {
                return@withContext AiNatija(muvaffaqiyatli = false, matn = matn, xato = "AI API xatosi ($kod): ${javob.take(200)}")
            }

            val mazmun = JSONObject(javob)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")

            val ichkiJson = JSONObject(mazmun)

            AiNatija(
                muvaffaqiyatli = true,
                matn = matn,
                ism = ichkiJson.optString("ism").takeIf { it.isNotBlank() && it != "null" },
                summa = if (ichkiJson.isNull("summa")) null else ichkiJson.optDouble("summa").takeIf { !it.isNaN() },
                mahsulotlar = ichkiJson.optString("mahsulotlar").takeIf { it.isNotBlank() && it != "null" },
                muddat = ichkiJson.optString("muddat").takeIf { it.isNotBlank() && it != "null" },
                bolim = ichkiJson.optString("bolim", "QARZ").takeIf { it.isNotBlank() } ?: "QARZ"
            )
        } catch (e: Exception) {
            AiNatija(muvaffaqiyatli = false, matn = matn, xato = "AI tahlil xatosi: ${e.javaClass.simpleName} ${e.message}")
        }
    }

    suspend fun audioniToliqIshlash(audioFile: File): AiNatija {
        val stt = audioniMatngaOtkazish(audioFile)
        if (stt.matn == null) {
            return AiNatija(muvaffaqiyatli = false, xato = stt.xato ?: "Ovozni matnga o'tkazib bo'lmadi")
        }
        return matndanAjratish(stt.matn)
    }
}
