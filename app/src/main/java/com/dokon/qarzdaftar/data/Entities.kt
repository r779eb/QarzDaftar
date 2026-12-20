package com.dokon.qarzdaftar.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object Bolim {
    const val QARZ = "QARZ"
    const val YOQILGI = "YOQILGI"
    const val FOIZ = "FOIZ"
}

object KassaTuri {
    const val NAQD = "NAQD"
    const val KARTA = "KARTA"
    const val YOQILGI = "YOQILGI"
}

object FoizTuri {
    const val OYLIK = "OYLIK"
    const val MUDDATLI = "MUDDATLI"
}

@Entity(tableName = "qarzdorlar")
data class Qarzdor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ism: String,
    val telefon: String? = null,
    val yaratilganVaqt: Long = System.currentTimeMillis()
)

@Entity(tableName = "qarz_yozuvlari")
data class QarzYozuvi(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val qarzdorId: Long,
    val summa: Double,
    val mahsulotlar: String? = null,
    val muddat: String? = null,
    val bolim: String = Bolim.QARZ,
    val audioPath: String? = null,
    val matn: String? = null,
    val sana: Long = System.currentTimeMillis(),
    val qoldimiTekshirilmagan: Boolean = false
)

@Entity(tableName = "tolovlar")
data class Tolov(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val qarzdorId: Long,
    val summa: Double,
    val sana: Long = System.currentTimeMillis()
)

@Entity(tableName = "kassa_yozuvlari")
data class KassaYozuvi(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val turi: String,
    val summa: Double,
    val izoh: String? = null,
    val sana: Long = System.currentTimeMillis()
)

@Entity(tableName = "foiz_mijozlari")
data class FoizMijoz(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ism: String,
    val summa: Double,
    val foizStavka: Double,
    val turi: String = FoizTuri.MUDDATLI,
    val sana: Long = System.currentTimeMillis(),
    val yopilgan: Boolean = false
)

@Entity(tableName = "foiz_tolovlari")
data class FoizTolov(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foizMijozId: Long,
    val summa: Double,
    val sana: Long = System.currentTimeMillis()
)
