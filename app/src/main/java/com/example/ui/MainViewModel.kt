package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.EspanolitaRepository
import com.example.data.InitialData
import com.example.data.local.AppDatabase
import com.example.data.local.ProgressEntity
import com.example.data.models.QuizMode
import com.example.data.models.QuizQuestion
import com.example.data.models.QuizRecord
import com.example.data.models.Story
import com.example.data.models.UserProgress
import com.example.data.models.Word
import com.example.tts.TtsManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "espanolita_db"
    ).fallbackToDestructiveMigration().build()

    val repository = EspanolitaRepository(db)
    val ttsManager = TtsManager(application)

    // Navigation & Theme State
    private val _currentTab = MutableStateFlow("home")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash.asStateFlow()

    // TTS Playing state
    val isSpeaking: StateFlow<Boolean> = ttsManager.isSpeaking

    // Lock Listening Mode for Stories
    private val _lockModeStory = MutableStateFlow<Story?>(null)
    val lockModeStory: StateFlow<Story?> = _lockModeStory.asStateFlow()

    // Dictionary Filters
    private val _dictSearchQuery = MutableStateFlow("")
    val dictSearchQuery: StateFlow<String> = _dictSearchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("الكل")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedSort = MutableStateFlow("default") // default, az, fav
    val selectedSort: StateFlow<String> = _selectedSort.asStateFlow()

    // Filtered Words Flow
    val filteredWords: StateFlow<List<Word>> = combine(
        repository.wordsFlow,
        dictSearchQuery,
        selectedCategory,
        selectedSort
    ) { words, query, cat, sort ->
        var list = words.filter { w ->
            val matchesCat = cat == "الكل" || w.cat == cat
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() || w.es.lowercase().contains(q) || w.ar.contains(query.trim())
            matchesCat && matchesQuery
        }
        if (sort == "az") {
            list = list.sortedBy { it.es }
        } else if (sort == "fav") {
            list = list.sortedByDescending { it.isFavorite }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Sentences Filter
    private val _selectedSentenceTab = MutableStateFlow("الكل")
    val selectedSentenceTab: StateFlow<String> = _selectedSentenceTab.asStateFlow()

    // User Progress Flow
    val userProgress: StateFlow<UserProgress> = repository.userProgressFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserProgress(xp = 0, streak = 1)
    )

    val quizRecords: StateFlow<List<QuizRecord>> = repository.quizRecordsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // Quiz State
    private val _quizType = MutableStateFlow<String?>(null)
    val quizType: StateFlow<String?> = _quizType.asStateFlow()

    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    private val _quizIndex = MutableStateFlow(0)
    val quizIndex: StateFlow<Int> = _quizIndex.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _quizTimerSeconds = MutableStateFlow(20)
    val quizTimerSeconds: StateFlow<Int> = _quizTimerSeconds.asStateFlow()

    private val _isQuizActive = MutableStateFlow(false)
    val isQuizActive: StateFlow<Boolean> = _isQuizActive.asStateFlow()

    private val _isQuizFinished = MutableStateFlow(false)
    val isQuizFinished: StateFlow<Boolean> = _isQuizFinished.asStateFlow()

    private val _answerFeedback = MutableStateFlow<Boolean?>(null) // null, true, false
    val answerFeedback: StateFlow<Boolean?> = _answerFeedback.asStateFlow()

    private val _typedInput = MutableStateFlow("")
    val typedInput: StateFlow<String> = _typedInput.asStateFlow()

    private var quizTimerJob: Job? = null

    init {
        // Initialize Daily Visit Check
        viewModelScope.launch {
            db.progressDao().getProgress().collect { entity ->
                val today = EspanolitaRepository.getTodayDateString()
                val current = entity ?: ProgressEntity(id = 1, xp = 0, streak = 1, lastVisitDate = today, totalQuizzes = 0)
                if (current.lastVisitDate != today) {
                    repository.updateDailyStreakAndXp(current, 0)
                }
            }
        }
    }

    fun dismissSplash() {
        _showSplash.value = false
    }

    fun setTab(tab: String) {
        ttsManager.stop()
        _currentTab.value = tab
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun speakText(text: String, onDone: (() -> Unit)? = null) {
        ttsManager.speak(text, onDone)
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    fun toggleFavorite(word: Word) {
        viewModelScope.launch {
            repository.toggleFavorite(word.id, word.isFavorite)
        }
    }

    fun setDictSearchQuery(q: String) {
        _dictSearchQuery.value = q
    }

    fun setSelectedCategory(cat: String) {
        _selectedCategory.value = cat
    }

    fun setSelectedSort(sort: String) {
        _selectedSort.value = sort
    }

    fun setSelectedSentenceTab(tab: String) {
        _selectedSentenceTab.value = tab
    }

    fun openLockMode(story: Story) {
        _lockModeStory.value = story
        ttsManager.speak(story.storyEs) {
            // Finished playing story in lock mode
        }
    }

    fun closeLockMode() {
        ttsManager.stop()
        _lockModeStory.value = null
    }

    // --- Quiz Logic ---
    fun startQuiz(type: String) {
        _quizType.value = type
        val allWords = InitialData.WORDS
        val pool = allWords.shuffled().take(10)

        val questions: List<QuizQuestion> = pool.map { w ->
            when (type) {
                "es_ar" -> {
                    val wrong = allWords.filter { it.id != w.id }.shuffled().take(3).map { it.ar }
                    val options = (wrong + w.ar).shuffled()
                    QuizQuestion(
                        questionText = w.es,
                        answer = w.ar,
                        options = options,
                        mode = QuizMode.CHOICE,
                        speakText = w.es
                    )
                }
                "ar_es" -> {
                    val wrong = allWords.filter { it.id != w.id }.shuffled().take(3).map { it.es }
                    val options = (wrong + w.es).shuffled()
                    QuizQuestion(
                        questionText = w.ar,
                        answer = w.es,
                        options = options,
                        mode = QuizMode.CHOICE
                    )
                }
                "listen" -> {
                    val wrong = allWords.filter { it.id != w.id }.shuffled().take(3).map { it.es }
                    val options = (wrong + w.es).shuffled()
                    QuizQuestion(
                        questionText = "استمع واختر الكلمة الصحيحة",
                        answer = w.es,
                        options = options,
                        mode = QuizMode.CHOICE,
                        speakText = w.es,
                        autoSpeak = true
                    )
                }
                else -> { // "type"
                    QuizQuestion(
                        questionText = w.es,
                        answer = w.ar,
                        mode = QuizMode.TYPE
                    )
                }
            }
        }

        _quizQuestions.value = questions
        _quizIndex.value = 0
        _quizScore.value = 0
        _isQuizActive.value = true
        _isQuizFinished.value = false
        _typedInput.value = ""
        _answerFeedback.value = null

        startQuestionTimer()
    }

    private fun startQuestionTimer() {
        quizTimerJob?.cancel()
        _quizTimerSeconds.value = 20
        _answerFeedback.value = null

        val q = _quizQuestions.value.getOrNull(_quizIndex.value)
        if (q?.autoSpeak == true && q.speakText != null) {
            ttsManager.speak(q.speakText)
        }

        quizTimerJob = viewModelScope.launch {
            while (_quizTimerSeconds.value > 0) {
                delay(1000)
                _quizTimerSeconds.value -= 1
            }
            // Time expired
            submitAnswer(null)
        }
    }

    fun setTypedInput(text: String) {
        _typedInput.value = text
    }

    fun submitAnswer(given: String?) {
        quizTimerJob?.cancel()
        val q = _quizQuestions.value.getOrNull(_quizIndex.value) ?: return

        val isCorrect = if (q.mode == QuizMode.TYPE) {
            given != null && given.trim().equals(q.answer.trim(), ignoreCase = true)
        } else {
            given == q.answer
        }

        if (isCorrect) {
            _quizScore.value += 1
        }
        _answerFeedback.value = isCorrect

        viewModelScope.launch {
            delay(1200)
            if (_quizIndex.value + 1 < _quizQuestions.value.size) {
                _quizIndex.value += 1
                _typedInput.value = ""
                startQuestionTimer()
            } else {
                finishQuiz()
            }
        }
    }

    private fun finishQuiz() {
        quizTimerJob?.cancel()
        _isQuizActive.value = false
        _isQuizFinished.value = true

        val type = _quizType.value ?: "es_ar"
        val score = _quizScore.value
        val total = _quizQuestions.value.size

        viewModelScope.launch {
            repository.saveQuizResult(type, score, total)
            val currentEntity = db.progressDao().getProgress().let { entityFlow ->
                // fetch single current value
                ProgressEntity(id = 1, xp = userProgress.value.xp, streak = userProgress.value.streak, lastVisitDate = userProgress.value.lastVisitDate, totalQuizzes = userProgress.value.totalQuizzes)
            }
            repository.updateDailyStreakAndXp(currentEntity, score * 10)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
