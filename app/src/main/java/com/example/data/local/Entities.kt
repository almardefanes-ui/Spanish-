package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val wordId: Int
)

@Entity(tableName = "learned_words")
data class LearnedEntity(
    @PrimaryKey val wordId: Int
)

@Entity(tableName = "user_progress")
data class ProgressEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val streak: Int = 0,
    val lastVisitDate: String? = null,
    val totalQuizzes: Int = 0
)

@Entity(tableName = "quiz_records")
data class QuizRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val quizType: String,
    val score: Int,
    val total: Int
)
