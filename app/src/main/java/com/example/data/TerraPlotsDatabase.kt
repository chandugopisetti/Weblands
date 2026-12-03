package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlotEntity::class, LeadEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class TerraPlotsDatabase : RoomDatabase() {
    abstract fun plotDao(): PlotDao
    abstract fun leadDao(): LeadDao

    companion object {
        @Volatile
        private var INSTANCE: TerraPlotsDatabase? = null

        fun getInstance(context: Context): TerraPlotsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TerraPlotsDatabase::class.java,
                    "terraplots.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
