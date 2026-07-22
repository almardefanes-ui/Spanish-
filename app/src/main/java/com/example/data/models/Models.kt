package com.example.data.models

data class Word(
    val id: Int,
    val es: String,
    val ar: String,
    val cat: String,
    val example: String,
    val isFavorite: Boolean = false,
    val isLearned: Boolean = false
)

data class Sentence(
    val id: Int,
    val es: String,
    val ar: String,
    val grammar: String
)

data class Story(
    val id: Int,
    val titleEs: String,
    val titleAr: String,
    val storyEs: String,
    val storyAr: String
)

data class UserProgress(
    val xp: Int = 0,
    val streak: Int = 0,
    val lastVisitDate: String? = null,
    val totalQuizzes: Int = 0
)

data class QuizRecord(
    val id: Int = 0,
    val date: String,
    val quizType: String,
    val score: Int,
    val total: Int
)

enum class QuizMode {
    CHOICE,
    TYPE
}

data class QuizQuestion(
    val questionText: String,
    val answer: String,
    val options: List<String> = emptyList(),
    val mode: QuizMode = QuizMode.CHOICE,
    val speakText: String? = null,
    val autoSpeak: Boolean = false
)
