package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT wordId FROM favorites")
    fun getFavoriteIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE wordId = :wordId")
    suspend fun removeFavorite(wordId: Int)

    @Query("SELECT wordId FROM learned_words")
    fun getLearnedIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markLearned(learned: LearnedEntity)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun getProgress(): Flow<ProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateProgress(progress: ProgressEntity)
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quiz_records ORDER BY id DESC")
    fun getAllRecords(): Flow<List<QuizRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: QuizRecordEntity)

    @Query("DELETE FROM quiz_records")
    suspend fun clearRecords()
}

@Database(
    entities = [
        FavoriteEntity::class,
        LearnedEntity::class,
        ProgressEntity::class,
        QuizRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun progressDao(): ProgressDao
    abstract fun quizDao(): QuizDao
}
