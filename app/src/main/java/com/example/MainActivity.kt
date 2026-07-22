package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.Story
import com.example.ui.MainViewModel
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PointsScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SentencesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.theme.EspanolitaTheme
import com.example.ui.theme.SpanishBlue
import com.example.ui.theme.SpanishGold
import com.example.ui.theme.SpanishRed

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            val showSplash by viewModel.showSplash.collectAsStateWithLifecycle()

            EspanolitaTheme(darkTheme = isDarkTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    MainAppContent(viewModel = viewModel)

                    AnimatedVisibility(
                        visible = showSplash,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        SplashScreen(
                            onStartLearning = { viewModel.dismissSplash() }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: MainViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val progress by viewModel.userProgress.collectAsStateWithLifecycle()
    val words by viewModel.filteredWords.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val lockStory by viewModel.lockModeStory.collectAsStateWithLifecycle()

    val searchQuery by viewModel.dictSearchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedSort by viewModel.selectedSort.collectAsStateWithLifecycle()
    val selectedSentenceTab by viewModel.selectedSentenceTab.collectAsStateWithLifecycle()

    val quizType by viewModel.quizType.collectAsStateWithLifecycle()
    val isQuizActive by viewModel.isQuizActive.collectAsStateWithLifecycle()
    val isQuizFinished by viewModel.isQuizFinished.collectAsStateWithLifecycle()
    val quizQuestions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val quizIndex by viewModel.quizIndex.collectAsStateWithLifecycle()
    val quizScore by viewModel.quizScore.collectAsStateWithLifecycle()
    val quizTimerSeconds by viewModel.quizTimerSeconds.collectAsStateWithLifecycle()
    val answerFeedback by viewModel.answerFeedback.collectAsStateWithLifecycle()
    val typedInput by viewModel.typedInput.collectAsStateWithLifecycle()

    val quizRecords by viewModel.quizRecords.collectAsStateWithLifecycle()

    val sentences = viewModel.repository.getSentences()
    val stories = viewModel.repository.getStories()
    val learnedCount = words.count { it.isLearned }
    val favoriteCount = words.count { it.isFavorite }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Spanish Flag Badge
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to SpanishRed,
                                            0.25f to SpanishRed,
                                            0.25f to SpanishGold,
                                            0.75f to SpanishGold,
                                            0.75f to SpanishRed,
                                            1.0f to SpanishRed
                                        )
                                    )
                                )
                        )

                        Column {
                            Text(
                                text = "إسبانيتي",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Español para todos",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Streak Badge
                    Surface(
                        color = SpanishGold,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = "🔥 ${progress.streak} يوم",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3A2A00),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    // Theme Toggle Button
                    IconButton(onClick = { viewModel.toggleTheme() }) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "تبديل الوضع"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            EspanolitaBottomNavigation(
                currentTab = currentTab,
                onSelectTab = { viewModel.setTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                "home" -> HomeScreen(
                    progress = progress,
                    learnedCount = learnedCount,
                    favoriteCount = favoriteCount,
                    onSpeak = { viewModel.speakText(it) },
                    onNavigate = { viewModel.setTab(it) }
                )
                "dictionary" -> DictionaryScreen(
                    words = words,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    selectedSort = selectedSort,
                    onSearchQueryChange = { viewModel.setDictSearchQuery(it) },
                    onCategorySelect = { viewModel.setSelectedCategory(it) },
                    onSortSelect = { viewModel.setSelectedSort(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onSpeak = { viewModel.speakText(it) }
                )
                "sentences" -> SentencesScreen(
                    sentences = sentences,
                    selectedTab = selectedSentenceTab,
                    onTabSelect = { viewModel.setSelectedSentenceTab(it) },
                    onSpeak = { viewModel.speakText(it) }
                )
                "stories" -> StoriesScreen(
                    stories = stories,
                    isSpeaking = isSpeaking,
                    lockStory = lockStory,
                    onPlayStory = { viewModel.speakText(it.storyEs) },
                    onOpenLockMode = { viewModel.openLockMode(it) },
                    onCloseLockMode = { viewModel.closeLockMode() }
                )
                "quiz" -> QuizScreen(
                    quizType = quizType,
                    isQuizActive = isQuizActive,
                    isQuizFinished = isQuizFinished,
                    questions = quizQuestions,
                    currentIndex = quizIndex,
                    score = quizScore,
                    timerSeconds = quizTimerSeconds,
                    answerFeedback = answerFeedback,
                    typedInput = typedInput,
                    onStartQuiz = { viewModel.startQuiz(it) },
                    onTypedInputChange = { viewModel.setTypedInput(it) },
                    onSubmitAnswer = { viewModel.submitAnswer(it) },
                    onSpeak = { viewModel.speakText(it) },
                    onNavigateToPoints = { viewModel.setTab("points") }
                )
                "points" -> PointsScreen(
                    progress = progress,
                    learnedCount = learnedCount,
                    favoriteCount = favoriteCount,
                    quizRecords = quizRecords,
                    onResetProgress = { viewModel.resetProgress() }
                )
            }
        }
    }
}

@Composable
fun EspanolitaBottomNavigation(
    currentTab: String,
    onSelectTab: (String) -> Unit
) {
    val items = listOf(
        Triple("home", "الرئيسية", Icons.Filled.Home to Icons.Outlined.Home),
        Triple("dictionary", "القاموس", Icons.Filled.Book to Icons.Outlined.Book),
        Triple("sentences", "الجمل", Icons.Filled.ChatBubble to Icons.Outlined.ChatBubbleOutline),
        Triple("stories", "القصص", Icons.Filled.MenuBook to Icons.Outlined.MenuBook),
        Triple("quiz", "الاختبار", Icons.Filled.Psychology to Icons.Outlined.Psychology),
        Triple("points", "النقاط", Icons.Filled.Star to Icons.Outlined.StarBorder)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        items.forEach { (route, label, icons) ->
            val isSelected = currentTab == route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelectTab(route) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) icons.first else icons.second,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SpanishBlue,
                    selectedTextColor = SpanishBlue,
                    indicatorColor = SpanishBlue.copy(alpha = 0.15f)
                )
            )
        }
    }
}
