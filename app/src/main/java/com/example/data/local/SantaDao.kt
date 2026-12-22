package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SantaDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearMessages()

    @Query("SELECT * FROM santa_letters ORDER BY timestamp DESC")
    fun observeLetters(): Flow<List<SantaLetterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLetter(letter: SantaLetterEntity): Long

    @Query("UPDATE santa_letters SET santaReply = :reply WHERE id = :letterId")
    suspend fun updateLetterReply(letterId: Long, reply: String)

    @Query("DELETE FROM santa_letters WHERE id = :letterId")
    suspend fun deleteLetter(letterId: Long)

    @Query("SELECT * FROM advent_days ORDER BY day ASC")
    fun observeAdventDays(): Flow<List<AdventDayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markAdventDayOpened(entity: AdventDayEntity)

    @Query("SELECT * FROM game_scores")
    fun observeGameScores(): Flow<List<GameScoreEntity>>

    @Query("SELECT * FROM game_scores WHERE gameId = :gameId LIMIT 1")
    suspend fun getGameScore(gameId: String): GameScoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameScore(score: GameScoreEntity)
}
