package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey
    val id: Int = 1,
    val currentLevel: Int = 1,
    val practiceStreak: Int = 0,
    val totalConversations: Int = 0,
    val lastPracticeDate: Long = 0L,
    val correctionLevel: String = "Beginner", // Beginner, Intermediate, Advanced
    val voiceSpeed: Float = 1.0f,
    val voiceEnabled: Boolean = true
)
