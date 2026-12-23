package com.dokon.qarzdaftar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dokon.qarzdaftar.ai.AiNatija
import com.dokon.qarzdaftar.ai.AiParser
import com.dokon.qarzdaftar.audio.AudioRecorderManager
import com.dokon.qarzdaftar.data.AppDatabase
import com.dokon.qarzdaftar.data.KassaYozuvi
import com.dokon.qarzdaftar.data.FoizMijoz
import com.dokon.qarzdaftar.data.FoizTolov
import com.dokon.qarzdaftar.data.Qarzdor
import com.dokon.qarzdaftar.data.QarzYozuvi
import com.dokon.qarzdaftar.data.Tolov
import com.dokon.qarzdaftar.export.BackupExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

sealed class YozishHolati {
    object Tayyor : YozishHolati()
    object Yozilmoqda : YozishHolati()
    object Ishlanmoqda : YozishHolati()
    data class Tasdiqlash(val natija: AiNatija, val audioFile: File) : YozishHolati()
    data class Xato(val sabab: String, val audioFile: File?) : YozishHolati()
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.olish(application)
    private val audioManager = AudioRecorderManager(application)

    val qarzDao = db.qarzDao()
    val kassaDao = db.kassaDao()
    val foizDao = db.foizDao()

    private val _yozishHolati = MutableStateFlow<YozishHolati>(YozishHolati.Tayyor)
    val yozishHolati: StateFlow<YozishHolati> = _yozishHolati

    val qarzdorlar: StateFlow<List<Qarzdor>> = qarzDao.qarzdorlarFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tekshirilmaganlar: StateFlow<List<QarzYozuvi>> = qarzDao.tekshirilmaganlar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun yozishniBoshlash() {
        try {
            audioManager.yozishniBoshlash()
            _yozishHolati.value = YozishHolati.Yozilmoqda
        } catch (e: Exception) {
            _yozishHolati.value = YozishHolati.Xato("Mikrofonni ishga tushirib bo'lmadi: ${e.message}", null)
        }
    }

    fun yozishniToxtatish() {
        val fayl = audioManager.yozishniToxtatish() ?: run {
            _yozishHolati.value = YozishHolati.Xato("Ovoz yozilmadi", null)
            return
        }
        _yozishHolati.value = YozishHolati.Ishlanmoqda
        viewModelScope.launch {
            try {
                val natija = AiParser.audioniToliqIshlash(fayl)
                if (natija.muvaffaqiyatli && !natija.ism.isNullOrBlank() && natija.summa != null && natija.summa > 0) {
                    _yozishHolati.value = YozishHolati.Tasdiqlash(natija, fayl)
                } else {
                    ovozniBelgisizSaqlash(fayl, natija.matn)
                    _yozishHolati.value = YozishHolati.Xato(
                        natija.xato ?: "Ism yoki summani aniqlab bo'lmadi, qo'lda kiriting",
                        fayl
                    )
                }
            } catch (e: Exception) {
                ovozniBelgisizSaqlash(fayl, null)
                _yozishHolati.value = YozishHolati.Xato(
                    "Audioni tahlil qilishda xato: ${e.message ?: "noma'lum"}",
                    fayl
                )
            }
        }
    }

    fun yozishniBekorQilish() {
        audioManager.bekorQilish()
        _yozishHolati.value = YozishHolati.Tayyor
    }

    private suspend fun ovozniBelgisizSaqlash(audioFile: File, matn: String?) {
        val mavjud = qarzDao.ismBoyichaTop("Noma'lum")
        val qarzdorId = mavjud?.id ?: qarzDao.qarzdorQoshish(Qarzdor(ism = "Noma'lum"))
        qarzDao.yozuvQoshish(
            QarzYozuvi(
                qarzdorId = qarzdorId,
                summa = 0.0,
                audioPath = audioFile.absolutePath,
                matn = matn,
                qoldimiTekshirilmagan = true
            )
        )
    }

    fun tasdiqlashniSaqlash(
        ism: String,
        summa: Double,
        mahsulotlar: String?,
        muddat: String?,
        bolim: String,
        audioFile: File
    ) {
        viewModelScope.launch {
            val mavjudQarzdor = qarzDao.ismBoyichaTop(ism)
            val qarzdorId = mavjudQarzdor?.id ?: qarzDao.qarzdorQoshish(Qarzdor(ism = ism))
            qarzDao.yozuvQoshish(
                QarzYozuvi(
                    qarzdorId = qarzdorId,
                    summa = summa,
                    mahsulotlar = mahsulotlar,
                    muddat = muddat,
                    bolim = bolim,
                    audioPath = audioFile.absolutePath,
                    qoldimiTekshirilmagan = false
                )
            )
            _yozishHolati.value = YozishHolati.Tayyor
        }
    }

    fun tasdiqlashniBekorQilish(audioFile: File) {
        viewModelScope.launch {
            ovozniBelgisizSaqlash(audioFile, null)
            _yozishHolati.value = YozishHolati.Tayyor
        }
    }

    fun tekshirilmaganniYangilash(yozuv: QarzYozuvi, ism: String, summa: Double, bolim: String) {
        viewModelScope.launch {
            val mavjudQarzdor = qarzDao.ismBoyichaTop(ism)
            val qarzdorId = mavjudQarzdor?.id ?: qarzDao.qarzdorQoshish(Qarzdor(ism = ism))
            qarzDao.yozuvYangilash(
                yozuv.copy(
                    qarzdorId = qarzdorId,
                    summa = summa,
                    bolim = bolim,
                    qoldimiTekshirilmagan = false
                )
            )
        }
    }

    fun qoldaQarzQoshish(ism: String, summa: Double, izoh: String? = null) {
        val tozaIsm = ism.trim()
        if (tozaIsm.isEmpty() || summa <= 0.0) return
        viewModelScope.launch {
            val mavjud = qarzDao.ismBoyichaTop(tozaIsm)
            val qarzdorId = mavjud?.id ?: qarzDao.qarzdorQoshish(Qarzdor(ism = tozaIsm))
            qarzDao.yozuvQoshish(
                QarzYozuvi(
                    qarzdorId = qarzdorId,
                    summa = summa,
                    izoh = izoh
                )
            )
        }
    }

    fun holatniTozalash() {
        _yozishHolati.value = YozishHolati.Tayyor
    }

    fun tolovQoshish(qarzdorId: Long, summa: Double) {
        viewModelScope.launch {
            qarzDao.tolovQoshish(Tolov(qarzdorId = qarzdorId, summa = summa))
        }
    }

    fun kassaYozuvQoshish(turi: String, summa: Double, izoh: String?) {
        viewModelScope.launch {
            kassaDao.qoshish(KassaYozuvi(turi = turi, summa = summa, izoh = izoh))
        }
    }

    fun foizMijozQoshish(ism: String, summa: Double, stavka: Double, turi: String) {
        viewModelScope.launch {
            foizDao.mijozQoshish(FoizMijoz(ism = ism, summa = summa, foizStavka = stavka, turi = turi))
        }
    }

    fun foizTolovQoshish(mijozId: Long, summa: Double) {
        viewModelScope.launch {
            foizDao.tolovQoshish(FoizTolov(foizMijozId = mijozId, summa = summa))
        }
    }

    suspend fun qarzdorQoldiq(qarzdorId: Long): Double {
        val qarz = qarzDao.qarzdorJamiQarz(qarzdorId)
        val tolov = qarzDao.qarzdorJamiTolov(qarzdorId)
        return qarz - tolov
    }

    fun bugunChegaralari(): Pair<Long, Long> {
        val kal = Calendar.getInstance()
        kal.set(Calendar.HOUR_OF_DAY, 0); kal.set(Calendar.MINUTE, 0)
        kal.set(Calendar.SECOND, 0); kal.set(Calendar.MILLISECOND, 0)
        val boshlanish = kal.timeInMillis
        kal.add(Calendar.DAY_OF_YEAR, 1)
        val tugash = kal.timeInMillis - 1
        return boshlanish to tugash
    }

    suspend fun zaxiraYaratish(): File = BackupExporter.zaxiraYaratish(getApplication(), db)

    fun zaxiraniUlashish(fayl: File) = BackupExporter.ulashish(getApplication(), fayl)
}
