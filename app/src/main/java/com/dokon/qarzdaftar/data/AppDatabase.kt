package com.dokon.qarzdaftar.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Qarzdor::class, QarzYozuvi::class, Tolov::class, KassaYozuvi::class, FoizMijoz::class, FoizTolov::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun qarzDao(): QarzDao
    abstract fun kassaDao(): KassaDao
    abstract fun foizDao(): FoizDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun olish(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "qarz_daftari.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
