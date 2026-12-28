package com.northfield.yieldhawk.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DealEntity::class, RehabItemEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class YieldHawkDatabase : RoomDatabase() {
    abstract fun dealDao(): DealDao

    companion object {
        @Volatile
        private var instance: YieldHawkDatabase? = null

        fun getInstance(context: Context): YieldHawkDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    YieldHawkDatabase::class.java,
                    "yieldhawk.db",
                ).build().also { instance = it }
            }
    }
}
