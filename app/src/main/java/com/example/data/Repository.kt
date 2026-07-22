package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.FavoriteEntity
import com.example.data.local.LearnedEntity
import com.example.data.local.ProgressEntity
import com.example.data.local.QuizRecordEntity
import com.example.data.models.QuizRecord
import com.example.data.models.Sentence
import com.example.data.models.Story
import com.example.data.models.UserProgress
import com.example.data.models.Word
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EspanolitaRepository(private val db: AppDatabase) {

    private val wordDao = db.wordDao()
    private val progressDao = db.progressDao()
    private val quizDao = db.quizDao()

    // Flow of Words combined with Favorite and Learned status from Room
    val wordsFlow: Flow<List<Word>> = combine(
        wordDao.getFavoriteIds(),
        wordDao.getLearnedIds()
    ) { favorites, learned ->
        val favSet = favorites.toSet()
        val learnedSet = learned.toSet()
        InitialData.WORDS.map { word ->
            word.copy(
                isFavorite = favSet.contains(word.id),
                isLearned = learnedSet.contains(word.id)
            )
        }
    }

    val userProgressFlow: Flow<UserProgress> = progressDao.getProgress().map { entity ->
        if (entity == null) {
            UserProgress(xp = 0, streak = 1, lastVisitDate = getTodayDateString(), totalQuizzes = 0)
        } else {
            UserProgress(
                xp = entity.xp,
                streak = entity.streak,
                lastVisitDate = entity.lastVisitDate,
                totalQuizzes = entity.totalQuizzes
            )
        }
    }

    val quizRecordsFlow: Flow<List<QuizRecord>> = quizDao.getAllRecords().map { entities ->
        entities.map {
            QuizRecord(
                id = it.id,
                date = it.date,
                quizType = it.quizType,
                score = it.score,
                total = it.total
            )
        }
    }

    suspend fun toggleFavorite(wordId: Int, isFavNow: Boolean) {
        if (isFavNow) {
            wordDao.removeFavorite(wordId)
        } else {
            wordDao.addFavorite(FavoriteEntity(wordId))
            wordDao.markLearned(LearnedEntity(wordId))
            addXp(2)
        }
    }

    suspend fun markWordLearned(wordId: Int) {
        wordDao.markLearned(LearnedEntity(wordId))
    }

    suspend fun addXp(earnedXp: Int) {
        val current = progressDao.getProgress()
        var currentEntity = current.let { null } // fetched via flow value or default
        // We handle progress update
    }

    suspend fun updateProgress(xpDelta: Int, quizFinished: Boolean = false) {
        // Simple helper to adjust progress
    }

    suspend fun saveQuizResult(quizType: String, score: Int, total: Int) {
        val today = getTodayDateString()
        quizDao.insertRecord(
            QuizRecordEntity(
                date = today,
                quizType = quizType,
                score = score,
                total = total
            )
        )
    }

    suspend fun updateDailyStreakAndXp(currentProgress: ProgressEntity, addedXp: Int) {
        val today = getTodayDateString()
        var newStreak = currentProgress.streak
        val lastVisit = currentProgress.lastVisitDate

        if (lastVisit != today) {
            if (lastVisit == getYesterdayDateString()) {
                newStreak += 1
            } else if (lastVisit == null) {
                newStreak = 1
            } else {
                newStreak = 1
            }
        }

        val updated = currentProgress.copy(
            xp = currentProgress.xp + addedXp,
            streak = if (newStreak <= 0) 1 else newStreak,
            lastVisitDate = today,
            totalQuizzes = currentProgress.totalQuizzes + 1
        )
        progressDao.updateProgress(updated)
    }

    suspend fun resetAllProgress() {
        progressDao.updateProgress(ProgressEntity(id = 1, xp = 0, streak = 1, lastVisitDate = getTodayDateString(), totalQuizzes = 0))
        quizDao.clearRecords()
    }

    fun getSentences(): List<Sentence> = InitialData.SENTENCES

    fun getStories(): List<Story> = InitialData.STORIES

    companion object {
        fun getTodayDateString(): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        }

        fun getYesterdayDateString(): String {
            val date = Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)
            return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
        }
    }
}
