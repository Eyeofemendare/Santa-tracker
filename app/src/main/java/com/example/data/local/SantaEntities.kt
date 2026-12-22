package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isFromSanta: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "santa_letters")
data class SantaLetterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childName: String,
    val age: String,
    val city: String,
    val wishes: String,
    val wasGood: Boolean,
    val santaReply: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "advent_days")
data class AdventDayEntity(
    @PrimaryKey val day: Int,
    val isOpened: Boolean,
    val openedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_scores")
data class GameScoreEntity(
    @PrimaryKey val gameId: String,
    val highScore: Int,
    val timesPlayed: Int
)
