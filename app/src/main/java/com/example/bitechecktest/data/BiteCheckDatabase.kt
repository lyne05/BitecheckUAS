package com.example.bitechecktest.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FoodLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BiteCheckDatabase : RoomDatabase() {

    abstract fun foodLogDao(): FoodLogDao

    companion object {
        @Volatile
        private var INSTANCE: BiteCheckDatabase? = null

        fun getDatabase(context: Context): BiteCheckDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BiteCheckDatabase::class.java,
                    "bitecheck_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
