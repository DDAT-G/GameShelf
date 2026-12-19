package com.example.gameshelf.data
import android.content.Context
import androidx.room.*
@Database(entities = [GameEntity::class, PlayRecordEntity::class, AchievementEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun games(): GameDao
    abstract fun plays(): PlayRecordDao
    abstract fun achievements(): AchievementDao
    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "gameshelf_database").build().also { instance = it }
        }
    }
}
