package com.example.data.repository

import com.example.data.local.ProgressDao
import com.example.data.local.ProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProgressRepository(private val progressDao: ProgressDao) {

    val progressFlow: Flow<ProgressEntity> = progressDao.getProgress().map { 
        it ?: ProgressEntity() 
    }

    suspend fun initialize() {
        progressDao.insertDefaultProgress()
    }

    suspend fun updateProgress(progress: ProgressEntity) {
        progressDao.updateProgress(progress)
    }

    suspend fun completeConversation(currentProgress: ProgressEntity) {
        val newCount = currentProgress.totalConversations + 1
        
        // Handle streak logic (simplified for now to just always increment for demo)
        val newStreak = currentProgress.practiceStreak + 1

        val newLevel = when {
            newCount > 15 -> 4
            newCount > 10 -> 3
            newCount > 5 -> 2
            else -> currentProgress.currentLevel
        }.coerceAtLeast(currentProgress.currentLevel)
        
        progressDao.updateProgress(currentProgress.copy(
            currentLevel = newLevel,
            totalConversations = newCount,
            practiceStreak = newStreak,
            lastPracticeDate = System.currentTimeMillis()
        ))
    }
}
