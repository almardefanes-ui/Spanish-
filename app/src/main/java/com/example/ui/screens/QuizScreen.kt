package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.QuizMode
import com.example.data.models.QuizQuestion
import com.example.ui.theme.SpanishBlue
import com.example.ui.theme.SpanishGold
import com.example.ui.theme.SpanishGreen
import com.example.ui.theme.SpanishRed

@Composable
fun QuizScreen(
    quizType: String?,
    isQuizActive: Boolean,
    isQuizFinished: Boolean,
    questions: List<QuizQuestion>,
    currentIndex: Int,
    score: Int,
    timerSeconds: Int,
    answerFeedback: Boolean?,
    typedInput: String,
    onStartQuiz: (String) -> Unit,
    onTypedInputChange: (String) -> Unit,
    onSubmitAnswer: (String?) -> Unit,
    onSpeak: (String) -> Unit,
    onNavigateToPoints: () -> Unit
) {
    if (!isQuizActive && !isQuizFinished) {
        // Quiz Type Selector
        QuizTypeSelectionView(onStartQuiz = onStartQuiz)
    } else if (isQuizActive && questions.isNotEmpty()) {
        // Active Question View
        val currentQ = questions[currentIndex]
        QuizActiveQuestionView(
            question = currentQ,
            currentIndex = currentIndex,
            totalQuestions = questions.size,
            timerSeconds = timerSeconds,
            answerFeedback = answerFeedback,
            typedInput = typedInput,
            onTypedInputChange = onTypedInputChange,
            onSubmitAnswer = onSubmitAnswer,
            onSpeak = onSpeak
        )
    } else if (isQuizFinished) {
        // Results View
        QuizResultView(
            score = score,
            total = questions.size,
            onRetry = { onStartQuiz(quizType ?: "es_ar") },
            onViewPoints = onNavigateToPoints
        )
    }
}

@Composable
fun QuizTypeSelectionView(onStartQuiz: (String) -> Unit) {
    val types = listOf(
        Triple("es_ar", "إسباني ← عربي", "🇪🇸"),
        Triple("ar_es", "عربي ← إسباني", "🇸🇦"),
        Triple("listen", "اختبار الاستماع", "🎧"),
        Triple("type", "اكتب الترجمة", "⌨️")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🧠 اختر نوع الاختبار",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "10 أسئلة · 20 ثانية لكل سؤال · اربح نقاط خبرة",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    types.forEach { (typeKey, label, emoji) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStartQuiz(typeKey) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = emoji, fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = label,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizActiveQuestionView(
    question: QuizQuestion,
    currentIndex: Int,
    totalQuestions: Int,
    timerSeconds: Int,
    answerFeedback: Boolean?,
    typedInput: String,
    onTypedInputChange: (String) -> Unit,
    onSubmitAnswer: (String?) -> Unit,
    onSpeak: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header with Question number & Timer ring
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سؤال ${currentIndex + 1} / $totalQuestions",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = CircleShape,
                        color = SpanishGold.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(3.dp, SpanishGold)
                    ) {
                        Text(
                            text = "$timerSeconds",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SpanishGold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { (currentIndex.toFloat() / totalQuestions.toFloat()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = SpanishGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Question Text
                Text(
                    text = question.questionText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                if (question.speakText != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        IconButton(
                            onClick = { onSpeak(question.speakText) },
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(SpanishBlue)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "استمع",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Answer Zone
                if (question.mode == QuizMode.CHOICE) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEach { opt ->
                            val isCorrectOpt = opt == question.answer
                            val isChosen = answerFeedback != null

                            val bgColor = when {
                                answerFeedback != null && isCorrectOpt -> SpanishGreen.copy(alpha = 0.25f)
                                answerFeedback == false && isCorrectOpt -> SpanishGreen.copy(alpha = 0.25f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }

                            val borderColor = when {
                                answerFeedback != null && isCorrectOpt -> SpanishGreen
                                else -> Color.Transparent
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = answerFeedback == null) { onSubmitAnswer(opt) }
                                    .border(2.dp, borderColor, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = bgColor)
                            ) {
                                Text(
                                    text = opt,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Typing Input
                    Column {
                        OutlinedTextField(
                            value = typedInput,
                            onValueChange = onTypedInputChange,
                            placeholder = { Text("اكتب الترجمة هنا...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { onSubmitAnswer(typedInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = SpanishBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(text = "تحقق ✔", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        if (answerFeedback != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (answerFeedback) "✔ إجابة صحيحة!" else "✘ الإجابة الصحيحة: ${question.answer}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (answerFeedback) SpanishGreen else SpanishRed,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizResultView(
    score: Int,
    total: Int,
    onRetry: () -> Unit,
    onViewPoints: () -> Unit
) {
    val pct = if (total > 0) ((score.toFloat() / total.toFloat()) * 100).toInt() else 0
    val emoji = when {
        pct >= 70 -> "🎉"
        pct >= 40 -> "👍"
        else -> "💪"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = emoji, fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$score / $total",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpanishGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "نسبة الإجابات الصحيحة: $pct% · ربحت ${score * 10} نقطة خبرة",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = SpanishBlue),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "🔁 اختبار آخر", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onViewPoints,
                        colors = ButtonDefaults.buttonColors(containerColor = SpanishGold, contentColor = Color(0xFF3A2A00)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "🏆 نقاطي", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
