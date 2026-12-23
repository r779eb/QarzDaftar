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

    suspend fun audioniMatngaOtkazish(audioFile: File): Pair<String?, String?> = withContext(Dispatchers.IO) {
        if (BuildConfig.GROQ_API_KEY.isBlank()) {
            return@withContext null to "GROQ_API_KEY bo'sh (APK kalitsiz yig'ilgan)"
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
            yozish("Content-Type: audio/m4a\r\n\r\n")
            out.write(audioFile.readBytes())
            yozish("\r\n--$boundary--\r\n")
            out.flush()
            out.close()

            val kod = conn.responseCode
            val oqiladigan = if (kod in 200..299) conn.inputStream else conn.errorStream
            val javob = oqiladigan?.bufferedReader()?.use { it.readText() } ?: ""
            conn.disconnect()

            if (kod in 200..299) {
                val matn = JSONObject(javob).optString("text").takeIf { it.isNotBlank() }
                if (matn != null) matn to null else null to "Ovoz bo'sh qaytdi"
            } else {
                null to "STT xatosi ($kod): ${javob.take(80)}"
            }
        } catch (e: Exception) {
            null to "Tarmoq xatosi: ${e.message ?: e.javaClass.simpleName}"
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
                return@withContext AiNatija(muvaffaqiyatli = false, matn = matn, xato = "API xatosi: $kod")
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
            AiNatija(muvaffaqiyatli = false, matn = matn, xato = e.message)
        }
    }

    suspend fun audioniToliqIshlash(audioFile: File): AiNatija {
        val (matn, _) = audioniMatngaOtkazish(audioFile)
        if (matn.isNullOrBlank()) {
            return AiNatija(
                muvaffaqiyatli = false,
                matn = null,
                bolim = "QARZ",
                xato = null
            )
        }
        val natija = matndanAjratish(matn)
        return if (natija.muvaffaqiyatli) {
            natija
        } else {
            AiNatija(
                muvaffaqiyatli = false,
                matn = matn,
                bolim = natija.bolim,
                xato = null
            )
        }
    }
}