package com.example.gameshelf.data
import androidx.room.*
@Entity(tableName = "games")
data class GameEntity(@PrimaryKey(autoGenerate = true) val gameId: Long = 0,
    val title: String, val platform: String, val genre: String, val status: String,
    val rating: Float, val memo: String = "")
@Entity(tableName = "play_records", foreignKeys = [ForeignKey(entity = GameEntity::class,
    parentColumns = ["gameId"], childColumns = ["gameId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("gameId")])
data class PlayRecordEntity(@PrimaryKey(autoGenerate = true) val recordId: Long = 0,
    val gameId: Long, val playDate: String, val playMinutes: Int, val note: String = "",
    val createdAt: String = "")
@Entity(tableName = "achievements", foreignKeys = [ForeignKey(entity = GameEntity::class,
    parentColumns = ["gameId"], childColumns = ["gameId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("gameId")])
data class AchievementEntity(@PrimaryKey(autoGenerate = true) val achievementId: Long = 0,
    val gameId: Long, val name: String, val isUnlocked: Boolean = false,
    val unlockedDate: String? = null, val memo: String = "")
