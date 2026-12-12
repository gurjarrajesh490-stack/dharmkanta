package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CompanyEntity::class, WeighbridgeSlipEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KantaDatabase : RoomDatabase() {
    abstract fun weighbridgeDao(): WeighbridgeDao

    companion object {
        @Volatile
        private var INSTANCE: KantaDatabase? = null

        fun getInstance(context: Context): KantaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KantaDatabase::class.java,
                    "kanta_parchi_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
