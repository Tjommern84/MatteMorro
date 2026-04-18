package no.morromatte.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.morromatte.app.model.GameMode
import no.morromatte.app.model.Question
import no.morromatte.app.util.SoundManager
import no.morromatte.app.viewmodel.AnswerFeedback
import no.morromatte.app.viewmodel.GameState
import no.morromatte.app.viewmodel.GameViewModel
import no.morromatte.app.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onGameFinished: () -> Unit,
    onQuit: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    var showQuitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.isGameOver) {
        if (state.isGameOver) onGameFinished()
    }

    // ── Lyder ─────────────────────────────────────────────────────────────────
    LaunchedEffect(state.answerFeedback) {
        when (state.answerFeedback) {
            AnswerFeedback.CORRECT -> SoundManager.playCorrect()
            AnswerFeedback.WRONG   -> SoundManager.playWrong()
            AnswerFeedback.NONE    -> Unit
        }
    }

    if (state.questions.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val modeColor = state.mode.color
    val question  = state.questions[state.currentQuestionIndex]

    // Shake offset on wrong answer
    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(state.answerFeedback) {
        if (state.answerFeedback == AnswerFeedback.WRONG) {
            shakeAnim.animateTo(0f, keyframes {
                durationMillis = 320
                -12f at 40; 12f at 90; -10f at 140; 10f at 190; -6f at 240; 0f at 320
            })
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF9E6), modeColor.copy(alpha = 0.08f))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ── Top bar ──────────────────────────────────────────────────────
            TopBar(
                state    = state,
                modeColor = modeColor,
                onQuit   = { showQuitDialog = true }
            )

            // ── Daily: allerede spilt i dag ───────────────────────────────────
            if (state.mode == GameMode.DAILY && state.dailyAlreadyPlayed) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = CardDefaults.cardColors(containerColor = SunYellow.copy(alpha = 0.2f)),
                    border   = androidx.compose.foundation.BorderStroke(2.dp, SunYellow)
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📅", fontSize = 18.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Du har allerede spilt dagens utfordring! Prøv igjen i morgen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF5D4037)
                        )
                    }
                }
            }

            // ── Progress bar (not countdown ring mode) ───────────────────────
            if (state.mode != GameMode.COUNTDOWN) {
                val progress = (state.currentQuestionIndex + 1).toFloat() / state.questions.size.toFloat()
                LinearProgressIndicator(
                    progress     = { progress },
                    modifier     = Modifier.fillMaxWidth().height(10.dp),
                    color        = modeColor,
                    trackColor   = modeColor.copy(alpha = 0.2f)
                )
            }

            // ── Question card ─────────────────────────────────────────────────
            if (state.mode == GameMode.COUNTDOWN) {
                CountdownQuestionCard(
                    question       = question,
                    timerProgress  = state.questionTimerProgress,
                    feedback       = state.answerFeedback,
                    shakeOffsetDp  = shakeAnim.value,
                    modeColor      = modeColor
                )
            } else {
                QuestionCard(
                    question      = question,
                    feedback      = state.answerFeedback,
                    shakeOffsetDp = shakeAnim.value
                )
            }

            // ── Hint ──────────────────────────────────────────────────────────
            val showHintButton = state.mode in listOf(
                GameMode.CLASSIC, GameMode.TIMES_TABLE,
                GameMode.MISTAKE_TRAINING, GameMode.DAILY
            )
            AnimatedVisibility(
                visible = state.showHint && showHintButton,
                enter   = slideInVertically { it } + fadeIn(),
                exit    = fadeOut()
            ) {
                HintCard(text = question.hint)
            }

            // ── Answer buttons ────────────────────────────────────────────────
            AnswerGrid(
                options       = question.options,
                selectedAnswer = state.selectedAnswer,
                correctAnswer  = question.correctAnswer,
                isRevealed     = state.isAnswerRevealed,
                modeColor      = modeColor,
                onAnswer       = { viewModel.submitAnswer(it) }
            )

            // ── Bottom bar ────────────────────────────────────────────────────
            BottomBar(
                state          = state,
                showHintButton = showHintButton,
                onToggleHint   = { viewModel.toggleHint() }
            )
        }
    }

    // ── Avslutt-dialog ────────────────────────────────────────────────────────
    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            title = { Text("Vil du avslutte spillet?", fontWeight = FontWeight.ExtraBold) },
            text  = { Text("Du mister fremgangen din i denne runden.") },
            confirmButton = {
                TextButton(onClick = { showQuitDialog = false; onQuit() }) {
                    Text("Ja, avslutt", color = CoralRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitDialog = false }) { Text("Fortsett") }
            }
        )
    }
}

// ── Top bar ────────────────────────────────────────────────────────────────────

@Composable
private fun TopBar(state: GameState, modeColor: Color, onQuit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avslutt-knapp
        OutlinedButton(
            onClick = onQuit,
            shape  = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF888888)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFCCCCCC)),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.height(36.dp)
        ) {
            Text("✕", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        // Center: LIGHTNING countdown or mode icon
        when (state.mode) {
            GameMode.LIGHTNING -> LightningTimer(seconds = state.lightningSecondsLeft)
            else -> Text(
                text = "${state.currentQuestionIndex + 1} / ${state.questions.size}",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF555555)
            )
        }

        // Right: score + lives
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.mode in listOf(GameMode.SURVIVAL, GameMode.COUNTDOWN)) {
                LivesRow(lives = state.lives)
            }
            ScorePill(score = state.score, multiplier = state.streakMultiplier, modeColor = modeColor)
        }
    }
}

@Composable
private fun LightningTimer(seconds: Int) {
    val color = when {
        seconds <= 10 -> CoralRed
        seconds <= 20 -> OrangeFun
        else          -> GrassGreen
    }
    Card(
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
        border = androidx.compose.foundation.BorderStroke(2.dp, color)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⏱", fontSize = 18.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                "$seconds s",
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color      = color
            )
        }
    }
}

@Composable
private fun LivesRow(lives: Int) {
    Row {
        repeat(3) { i -> Text(if (i < lives) "❤️" else "🖤", fontSize = 22.sp) }
    }
}

@Composable
private fun ScorePill(score: Int, multiplier: Int, modeColor: Color) {
    Card(
        shape  = CircleShape,
        colors = CardDefaults.cardColors(containerColor = modeColor.copy(alpha = 0.15f)),
        border = androidx.compose.foundation.BorderStroke(2.dp, modeColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⭐", fontSize = 16.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                "$score",
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color      = Color(0xFF1A1A1A)
            )
            if (multiplier > 1) {
                Spacer(Modifier.width(2.dp))
                Text(
                    "×$multiplier",
                    style      = MaterialTheme.typography.bodyMedium,
                    color      = modeColor,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

// ── Question cards ─────────────────────────────────────────────────────────────

@Composable
private fun QuestionCard(
    question: Question,
    feedback: AnswerFeedback,
    shakeOffsetDp: Float
) {
    val bgColor by animateColorAsState(
        targetValue = when (feedback) {
            AnswerFeedback.CORRECT -> GrassGreen.copy(alpha = 0.08f)
            AnswerFeedback.WRONG   -> CoralRed.copy(alpha = 0.08f)
            AnswerFeedback.NONE    -> Color.White
        },
        animationSpec = tween(250),
        label = "cardBg"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = shakeOffsetDp.dp),
        shape  = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Spørsmålsteksten er alltid synlig
            Text(
                question.questionText,
                fontSize   = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign  = TextAlign.Center,
                color      = Color(0xFF1A1A1A)
            )

            // Feedback-lag vises under spørsmålet
            when (feedback) {
                AnswerFeedback.CORRECT -> {
                    Text("🎉", fontSize = 40.sp)
                }
                AnswerFeedback.WRONG -> {
                    Text("❌", fontSize = 40.sp)
                    Text(
                        "Riktig svar: ${question.correctAnswer}",
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color      = CoralRed
                    )
                }
                AnswerFeedback.NONE -> Unit
            }
        }
    }
}

@Composable
private fun CountdownQuestionCard(
    question: Question,
    timerProgress: Float,
    feedback: AnswerFeedback,
    shakeOffsetDp: Float,
    modeColor: Color
) {
    val animatedProgress by animateFloatAsState(
        targetValue    = timerProgress,
        animationSpec  = tween(50),
        label          = "timer"
    )
    val ringColor = when {
        timerProgress > 0.5f  -> GrassGreen
        timerProgress > 0.25f -> OrangeFun
        else                  -> CoralRed
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = shakeOffsetDp.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .drawBehind {
                    val strokeWidth = 14.dp.toPx()
                    drawArc(
                        color      = ringColor.copy(alpha = 0.2f),
                        startAngle = -90f, sweepAngle = 360f,
                        useCenter  = false,
                        style      = Stroke(strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color      = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter  = false,
                        style      = Stroke(strokeWidth, cap = StrokeCap.Round)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    question.questionText,
                    fontSize   = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign  = TextAlign.Center
                )
                when (feedback) {
                    AnswerFeedback.CORRECT -> Text("🎉", fontSize = 32.sp)
                    AnswerFeedback.WRONG -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("❌", fontSize = 32.sp)
                        Text(
                            "Riktig: ${question.correctAnswer}",
                            fontSize   = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color      = CoralRed
                        )
                    }
                    AnswerFeedback.NONE -> Text(
                        // Fix: viser 10→0, ikke 11→1
                        "${(timerProgress * 10).roundToInt()}s",
                        fontSize   = 20.sp,
                        color      = ringColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ── Answer grid ────────────────────────────────────────────────────────────────

@Composable
private fun AnswerGrid(
    options: List<Int>,
    selectedAnswer: Int?,
    correctAnswer: Int,
    isRevealed: Boolean,
    modeColor: Color,
    onAnswer: (Int) -> Unit
) {
    val rows = options.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { option ->
                    AnswerButton(
                        option    = option,
                        isSelected = selectedAnswer == option,
                        isCorrect  = option == correctAnswer,
                        isRevealed = isRevealed,
                        modeColor  = modeColor,
                        modifier   = Modifier.weight(1f),
                        onClick    = { onAnswer(option) }
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AnswerButton(
    option: Int,
    isSelected: Boolean,
    isCorrect: Boolean,
    isRevealed: Boolean,
    modeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isRevealed && isCorrect              -> GrassGreen
            isRevealed && isSelected && !isCorrect -> CoralRed
            isSelected                           -> modeColor.copy(alpha = 0.6f)
            else                                 -> Color.White
        },
        animationSpec = tween(250),
        label = "bg"
    )
    val scale by animateFloatAsState(
        targetValue   = if (isRevealed && isCorrect) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "scale"
    )
    val textColor = when {
        isRevealed && (isCorrect || isSelected) -> Color.White
        else -> Color(0xFF1A1A1A)
    }

    Button(
        onClick  = { if (!isRevealed) onClick() },
        modifier = modifier.height(68.dp).scale(scale),
        shape    = RoundedCornerShape(20.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = bgColor),
        elevation = ButtonDefaults.buttonElevation(4.dp)
    ) {
        Text("$option", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = textColor)
    }
}

// ── Hint card ──────────────────────────────────────────────────────────────────

@Composable
private fun HintCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
        border   = androidx.compose.foundation.BorderStroke(2.dp, SunYellow)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("💡", fontSize = 22.sp)
            Spacer(Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF5D4037))
        }
    }
}

// ── Bottom bar ─────────────────────────────────────────────────────────────────

@Composable
private fun BottomBar(
    state: GameState,
    showHintButton: Boolean,
    onToggleHint: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Hint-knapp – deaktiveres når svar er avslørt
        if (showHintButton) {
            OutlinedButton(
                onClick  = onToggleHint,
                enabled  = !state.isAnswerRevealed,
                shape    = RoundedCornerShape(14.dp),
                colors   = ButtonDefaults.outlinedButtonColors(contentColor = OrangeFun),
                border   = androidx.compose.foundation.BorderStroke(2.dp, OrangeFun)
            ) {
                Text("💡 Hint", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            Spacer(Modifier.width(1.dp))
        }

        // Elapsed timer (not shown for lightning or countdown)
        if (state.mode !in listOf(GameMode.LIGHTNING, GameMode.COUNTDOWN)) {
            val m     = state.totalElapsedSeconds / 60
            val s     = state.totalElapsedSeconds % 60
            val label = if (m > 0) "${m}m ${s}s" else "${s}s"
            Card(
                shape  = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⏱", fontSize = 16.sp)
                    Spacer(Modifier.width(4.dp))
                    Text(label, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF1565C0), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Streak badge
        if (state.consecutiveCorrect >= 2) {
            Card(
                shape  = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SunYellow.copy(alpha = 0.3f)),
                border = androidx.compose.foundation.BorderStroke(2.dp, SunYellow)
            ) {
                Text(
                    "🔥 ×${state.streakMultiplier}",
                    modifier   = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
