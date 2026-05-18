package com.example.matru_snehhealth.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        KickEntry::class,
        NutritionEntry::class,
        CheckupEntry::class,
        HealthAlertLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MaternalDatabase : RoomDatabase() {

    abstract fun maternalDao(): MaternalDao

    companion object {
        @Volatile
        private var INSTANCE: MaternalDatabase? = null

        fun getDatabase(context: Context): MaternalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MaternalDatabase::class.java,
                    "maternal_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
