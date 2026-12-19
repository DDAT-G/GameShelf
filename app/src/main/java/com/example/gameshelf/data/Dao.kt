package com.example.gameshelf.data
import androidx.room.*
@Dao interface GameDao {
    @Query("SELECT * FROM games ORDER BY title COLLATE NOCASE, gameId") suspend fun all(): List<GameEntity>
    @Query("SELECT * FROM games WHERE gameId = :id") suspend fun find(id: Long): GameEntity?
    @Insert suspend fun insert(game: GameEntity): Long
    @Update suspend fun update(game: GameEntity)
    @Delete suspend fun delete(game: GameEntity)
}
@Dao interface PlayRecordDao {
    @Query("SELECT * FROM play_records WHERE gameId = :id ORDER BY playDate DESC, recordId DESC") suspend fun list(id: Long): List<PlayRecordEntity>
    @Query("SELECT COALESCE(SUM(playMinutes),0) FROM play_records WHERE gameId = :id") suspend fun total(id: Long): Long
    @Insert suspend fun insert(record: PlayRecordEntity)
    @Update suspend fun update(record: PlayRecordEntity)
    @Delete suspend fun delete(record: PlayRecordEntity)
}
@Dao interface AchievementDao {
    @Query("SELECT * FROM achievements WHERE gameId = :id ORDER BY achievementId") suspend fun list(id: Long): List<AchievementEntity>
    @Insert suspend fun insert(achievement: AchievementEntity)
    @Update suspend fun update(achievement: AchievementEntity)
    @Delete suspend fun delete(achievement: AchievementEntity)
}
