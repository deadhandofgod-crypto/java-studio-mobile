package com.javastudio.mobile.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LessonProgressEntity::class,
        ChallengeAttemptEntity::class,
        RecentFileEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun studioDao(): StudioDao

    companion object {
        @Volatile
        private var instance: StudioDatabase? = null

        fun get(context: Context): StudioDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                StudioDatabase::class.java,
                "java_studio.db",
            ).fallbackToDestructiveMigration().build().also { instance = it }
        }
    }
}
