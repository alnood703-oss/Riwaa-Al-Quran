package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DhikrEntity::class,
        TasbihDhikrEntity::class,
        TasbihLogEntity::class,
        HadithEntity::class,
        DuaEntity::class,
        QuranBookmarkEntity::class,
        CachedAyahEntity::class,
        LibraryArticleEntity::class,
        ContentReportEntity::class,
        DailyProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NoorDatabase : RoomDatabase() {
    abstract fun dhikrDao(): DhikrDao
    abstract fun tasbihDao(): TasbihDao
    abstract fun hadithDao(): HadithDao
    abstract fun duaDao(): DuaDao
    abstract fun quranDao(): QuranDao
    abstract fun libraryDao(): LibraryDao
    abstract fun progressAndAdminDao(): ProgressAndAdminDao

    companion object {
        @Volatile
        private var INSTANCE: NoorDatabase? = null

        fun getInstance(context: Context): NoorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoorDatabase::class.java,
                    "noor_islamic_db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
