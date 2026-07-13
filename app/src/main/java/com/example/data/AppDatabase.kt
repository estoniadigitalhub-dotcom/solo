package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AppSettings::class,
        EmailSequence::class,
        SocialPost::class,
        LandingPage::class,
        CustomerProfile::class,
        PersonalizedContent::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun emailSequenceDao(): EmailSequenceDao
    abstract fun socialPostDao(): SocialPostDao
    abstract fun landingPageDao(): LandingPageDao
    abstract fun customerProfileDao(): CustomerProfileDao
    abstract fun personalizedContentDao(): PersonalizedContentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "solomarketer_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
