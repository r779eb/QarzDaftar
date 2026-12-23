package com.dokon.qarzdaftar.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QarzDao {
    @Insert
    suspend fun qarzdorQoshish(qarzdor: Qarzdor): Long

    @Query("SELECT * FROM qarzdorlar ORDER BY ism ASC")
    fun qarzdorlarFlow(): Flow<List<Qarzdor>>

    @Query("SELECT * FROM qarzdorlar WHERE ism = :ism LIMIT 1")
    suspend fun ismBoyichaTop(ism: String): Qarzdor?

    @Insert
    suspend fun yozuvQoshish(yozuv: QarzYozuvi): Long

    @Update
    suspend fun yozuvYangilash(yozuv: QarzYozuvi)

    @Query("SELECT * FROM qarz_yozuvlari WHERE qarzdorId = :qarzdorId ORDER BY sana DESC")
    fun qarzdorYozuvlari(qarzdorId: Long): Flow<List<QarzYozuvi>>

    @Query("SELECT * FROM qarz_yozuvlari ORDER BY sana DESC")
    fun hammaYozuvlar(): Flow<List<QarzYozuvi>>

    @Query("SELECT * FROM qarz_yozuvlari WHERE qoldimiTekshirilmagan = 1 ORDER BY sana DESC")
    fun tekshirilmaganlar(): Flow<List<QarzYozuvi>>

    @Insert
    suspend fun tolovQoshish(tolov: Tolov): Long

    @Query("SELECT * FROM tolovlar WHERE qarzdorId = :qarzdorId ORDER BY sana DESC")
    fun qarzdorTolovlari(qarzdorId: Long): Flow<List<Tolov>>

    @Query("SELECT COALESCE(SUM(summa),0) FROM qarz_yozuvlari WHERE qarzdorId = :qarzdorId")
    suspend fun qarzdorJamiQarz(qarzdorId: Long): Double

    @Query("SELECT COALESCE(SUM(summa),0) FROM tolovlar WHERE qarzdorId = :qarzdorId")
    suspend fun qarzdorJamiTolov(qarzdorId: Long): Double

    @Query("SELECT COALESCE(SUM(summa),0) FROM qarz_yozuvlari WHERE sana BETWEEN :boshlanish AND :tugash AND bolim = 'QARZ'")
    suspend fun bugungiYangiQarz(boshlanish: Long, tugash: Long): Double

    @Query("SELECT COALESCE(SUM(summa),0) FROM tolovlar WHERE sana BETWEEN :boshlanish AND :tugash")
    suspend fun bugungiQaytganQarz(boshlanish: Long, tugash: Long): Double

    @Query("SELECT * FROM qarz_yozuvlari WHERE qoldimiTekshirilmagan = 0 AND audioPath IS NOT NULL")
    suspend fun ovozliTasdiqlanganYozuvlar(): List<QarzYozuvi>

    @Query("UPDATE qarz_yozuvlari SET audioPath = NULL WHERE id = :id")
    suspend fun audioniOchirish(id: Long)
}

@Dao
interface KassaDao {
    @Insert
    suspend fun qoshish(yozuv: KassaYozuvi): Long

    @Query("SELECT * FROM kassa_yozuvlari ORDER BY sana DESC")
    fun hammaYozuvlar(): Flow<List<KassaYozuvi>>

    @Query("SELECT * FROM kassa_yozuvlari WHERE sana BETWEEN :boshlanish AND :tugash ORDER BY sana DESC")
    fun bugungiYozuvlar(boshlanish: Long, tugash: Long): Flow<List<KassaYozuvi>>

    @Query("SELECT COALESCE(SUM(summa),0) FROM kassa_yozuvlari WHERE turi = :turi AND sana BETWEEN :boshlanish AND :tugash")
    suspend fun bugungiJami(turi: String, boshlanish: Long, tugash: Long): Double
}

@Dao
interface FoizDao {
    @Insert
    suspend fun mijozQoshish(mijoz: FoizMijoz): Long

    @Update
    suspend fun mijozYangilash(mijoz: FoizMijoz)

    @Query("SELECT * FROM foiz_mijozlari WHERE yopilgan = 0 ORDER BY sana DESC")
    fun ochiqMijozlar(): Flow<List<FoizMijoz>>

    @Query("SELECT * FROM foiz_mijozlari ORDER BY sana DESC")
    fun hammaMijozlar(): Flow<List<FoizMijoz>>

    @Insert
    suspend fun tolovQoshish(tolov: FoizTolov): Long

    @Query("SELECT * FROM foiz_tolovlari WHERE foizMijozId = :mijozId ORDER BY sana DESC")
    fun mijozTolovlari(mijozId: Long): Flow<List<FoizTolov>>
}
