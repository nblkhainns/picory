package com.nabilakhairunnisa0028.picory.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MomentEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MomentDatabase : RoomDatabase() {

    abstract fun momentDao(): MomentDao

    companion object {
        @Volatile
        private var INSTANCE: MomentDatabase? = null

        fun getDatabase(context: Context): MomentDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MomentDatabase::class.java,
                    "moment_database"
                ).fallbackToDestructiveMigration(true).build()

                INSTANCE = instance
                instance
            }
        }
    }
}