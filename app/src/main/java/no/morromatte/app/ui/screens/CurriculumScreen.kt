package no.morromatte.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.morromatte.app.data.CurriculumProgress
import no.morromatte.app.model.CurriculumChapter
import no.morromatte.app.model.CurriculumGrade
import no.morromatte.app.model.CurriculumPlan
import no.morromatte.app.viewmodel.AnswerFeedback
import no.morromatte.app.viewmodel.CurriculumPhase
import no.morromatte.app.viewmodel.CurriculumViewModel
import no.morromatte.app.ui.theme.*

@Composable
fun CurriculumScreen(
    viewModel: CurriculumViewModel,
    onBack: () -> Unit
) {
    val state    by viewModel.state.collectAsState()
    val progress by viewModel.progress.collectAsState(initial = no.morromatte.app.data.CurriculumProgress())

    when (state.phase) {
        CurriculumPhase.GRADE_MAP -> GradeMapScreen(
            progress = progress,
            onGradeSelected = { viewModel.selectGrade(it) },
            onBack = onBack
        )
        CurriculumPhase.CHAPTER_LIST -> ChapterListScreen(
            grade    = CurriculumPlan.grades.first { it.grade == state.selectedGrade },
            progress = progress,
            onChapterStart = { viewModel.startChapter(it) },
            onBack   = { viewModel.backToGradeMap() }
        )
        CurriculumPhase.PLAYING -> CurriculumGameScreen(
            viewModel = viewModel,
            onQuit    = { viewModel.backToChapterList() }
        )
        CurriculumPhase.CHAPTER_RESULT -> ChapterResultScreen(
            state    = state,
            chapter  = state.activeChapter!!,
            progress = progress,
            onRetry  = { viewModel.startChapter(state.activeChapter!!) },
            onNext   = { viewModel.backToChapterList() }
        )
    }
}

// ── Trinn-kart ─────────────────────────────────────────────────────────────────

@Composable
private fun GradeMapScreen(
    progress: CurriculumProgress,
    onGradeSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF3E5F5), Color(0xFFE8EAF6))))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Text("📖", fontSize = 48.sp)
            Text(
                "Pensum 1.–7. trinn",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF5C6BC0)
            )
            Text(
                "Gå gjennom mattepensum trinn for trinn",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF666666)
            )
            Spacer(Modifier.height(20.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(CurriculumPlan.grades) { grade ->
                    val isUnlocked = grade.grade <= progress.highestUnlockedGrade
                    val passedCount = grade.chapters.count { it.id in progress.passedChapterIds }
                    val isCompleted = passedCount == grade.chapters.size
                    GradeCard(
                        grade       = grade,
                        isUnlocked  = isUnlocked,
                        isCompleted = isCompleted,
                        passedCount = passedCount,
                        onClick     = { if (isUnlocked) onGradeSelected(grade.grade) }
                    )
                }
                item { Spacer(Modifier.height(8.dp)) }
            }

            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick  = onBack,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(16.dp)
            ) {
                Text("← Hjem", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun GradeCard(
    grade: CurriculumGrade,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    passedCount: Int,
    onClick: () -> Unit
) {
    val bgColor = when {
        isCompleted -> GrassGreen
        isUnlocked  -> Color(0xFF5C6BC0)
        else        -> Color(0xFFBDBDBD)
    }

    Card(
        onClick   = onClick,
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(if (isUnlocked) 6.dp else 0.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (isUnlocked) grade.emoji else "🔒",
                    fontSize = 32.sp
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        grade.displayName,
                        style      = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color      = Color.White
                    )
                    if (isUnlocked) {
                        Text(
                            "$passedCount / ${grade.chapters.size} kapitler bestått",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    } else {
                        Text(
                            "Fullfør forrige trinn for å låse opp",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            if (isCompleted) Text("✅", fontSize = 28.sp)
            else if (isUnlocked) {
                // Fremgangsring
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "$passedCount/${grade.chapters.size}",
                        style      = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color      = Color.White
                    )
                }
            }
        }
    }
}

// ── Kapitteloversikt ───────────────────────────────────────────────────────────

@Composable
private fun ChapterListScreen(
    grade: CurriculumGrade,
    progress: CurriculumProgress,
    onChapterStart: (CurriculumChapter) -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE8EAF6), Color(0xFFFFF9E6))))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Text(grade.emoji, fontSize = 48.sp)
            Text(
                grade.displayName,
                style      = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color      = Color(0xFF5C6BC0)
            )
            Text(
                "Velg et kapittel å øve på",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF666666)
            )
            Spacer(Modifier.height(20.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(grade.chapters) { chapter ->
                    val isPassed = chapter.id in progress.passedChapterIds
                    val bestScore = progress.bestScores[chapter.id] ?: 0
                    ChapterCard(
                        chapter   = chapter,
                        isPassed  = isPassed,
                        bestScore = bestScore,
                        onClick   = { onChapterStart(chapter) }
                    )
                }
                item { Spacer(Modifier.height(8.dp)) }
            }

            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick  = onBack,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(16.dp)
            ) {
                Text("← Trinnoversikt", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun ChapterCard(
    chapter: CurriculumChapter,
    isPassed: Boolean,
    bestScore: Int,
    onClick: () -> Unit
) {
    val borderColor = if (isPassed) GrassGreen else Color(0xFF5C6BC0)
    Card(
        onClick   = onClick,
        shape     = RoundedCornerShape(18.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (isPassed) GrassGreen.copy(alpha = 0.1f) else Color.White
        ),
        border    = androidx.compose.foundation.BorderStroke(2.dp, borderColor),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    chapter.title,
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color      = Color(0xFF1A1A1A)
                )
                Text(
                    "${chapter.requiredCorrect} av ${chapter.questionsPerSession} riktige for å bestå",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF777777)
                )
                if (bestScore > 0) {
                    Text(
                        "Beste: $bestScore poeng",
                        style = MaterialTheme.typography.bodyMedium,
                        color = borderColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                if (isPassed) "✅" else "▶",
                fontSize = 26.sp,
                color    = borderColor
            )
        }
    }
}

// ── Spillskjerm ────────────────────────────────────────────────────────────────

@Composable
private fun CurriculumGameScreen(
    viewModel: CurriculumViewModel,
    onQuit: () -> Unit
) {
    val state   by viewModel.state.collectAsState()
    val chapter = state.activeChapter ?: return
    if (state.questions.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var showQuitDialog by remember { mutableStateOf(false) }
    val question = state.questions[state.currentIndex]
    val accent   = Color(0xFF5C6BC0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF9E6), accent.copy(0.08f))))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Topplinje
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showQuitDialog = true },
                    shape   = RoundedCornerShape(12.dp),
                    colors  = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF888888)),
                    border  = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFCCCCCC)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp)
                ) { Text("✕", fontSize = 16.sp, fontWeight = FontWeight.Bold) }

                Text(
                    chapter.title,
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color      = accent
                )

                // Score-pill
                Card(
                    shape  = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = accent.copy(0.15f)),
                    border = androidx.compose.foundation.BorderStroke(2.dp, accent)
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⭐", fontSize = 14.sp)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "${state.score}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Fremgangsbar: riktige svar
            val passProgress = state.correctAnswers.toFloat() / chapter.requiredCorrect.toFloat()
            Column {
                LinearProgressIndicator(
                    progress   = { passProgress.coerceIn(0f, 1f) },
                    modifier   = Modifier.fillMaxWidth().height(10.dp),
                    color      = GrassGreen,
                    trackColor = GrassGreen.copy(alpha = 0.2f)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "${state.currentIndex + 1} / ${chapter.questionsPerSession} spørsmål",
                        style = MaterialTheme.typography.bodyMedium, color = Color(0xFF888888)
                    )
                    Text(
                        "${state.correctAnswers} / ${chapter.requiredCorrect} riktige",
                        style = MaterialTheme.typography.bodyMedium, color = GrassGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Spørsmålskort
            val bgColor by animateColorAsState(
                targetValue = when (state.feedback) {
                    AnswerFeedback.CORRECT -> GrassGreen.copy(0.08f)
                    AnswerFeedback.WRONG   -> CoralRed.copy(0.08f)
                    else                   -> Color.White
                },
                animationSpec = tween(250), label = "bg"
            )
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(28.dp),
                colors    = CardDefaults.cardColors(containerColor = bgColor),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        question.questionText,
                        fontSize   = 52.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign  = TextAlign.Center
                    )
                    when (state.feedback) {
                        AnswerFeedback.CORRECT -> Text("🎉", fontSize = 36.sp)
                        AnswerFeedback.WRONG -> {
                            Text("❌", fontSize = 36.sp)
                            Text(
                                "Riktig svar: ${question.correctAnswer}",
                                style      = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color      = CoralRed
                            )
                        }
                        else -> Unit
                    }
                }
            }

            // Svarknapper
            val rows = question.options.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { row ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { opt ->
                            val isSelected = state.selectedAnswer == opt
                            val isCorrect  = opt == question.correctAnswer
                            val btnColor by animateColorAsState(
                                targetValue = when {
                                    state.isAnswerRevealed && isCorrect              -> GrassGreen
                                    state.isAnswerRevealed && isSelected && !isCorrect -> CoralRed
                                    isSelected -> accent.copy(0.6f)
                                    else       -> Color.White
                                },
                                animationSpec = tween(250), label = "btn"
                            )
                            Button(
                                onClick  = { viewModel.submitAnswer(opt) },
                                enabled  = !state.isAnswerRevealed,
                                modifier = Modifier.weight(1f).height(68.dp),
                                shape    = RoundedCornerShape(20.dp),
                                colors   = ButtonDefaults.buttonColors(containerColor = btnColor),
                                elevation = ButtonDefaults.buttonElevation(4.dp)
                            ) {
                                Text(
                                    "$opt",
                                    fontSize   = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color      = if (state.isAnswerRevealed && (isCorrect || isSelected))
                                        Color.White else Color(0xFF1A1A1A)
                                )
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }
    }

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            title  = { Text("Vil du avslutte kapittelet?", fontWeight = FontWeight.ExtraBold) },
            text   = { Text("Fremgangen i denne økten blir ikke lagret.") },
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

// ── Kapittelresultat ───────────────────────────────────────────────────────────

@Composable
private fun ChapterResultScreen(
    state: no.morromatte.app.viewmodel.CurriculumSessionState,
    chapter: CurriculumChapter,
    progress: CurriculumProgress,
    onRetry: () -> Unit,
    onNext: () -> Unit
) {
    val passed = state.sessionPassed
    val accent = Color(0xFF5C6BC0)

    val emojiScale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        emojiScale.animateTo(1f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMedium))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (passed) GrassGreen.copy(0.1f) else CoralRed.copy(0.08f),
                        Color(0xFFFFF9E6)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                if (passed) "🎉" else "💪",
                fontSize = 80.sp,
                modifier = Modifier.scale(emojiScale.value)
            )

            Text(
                if (passed) "Kapittel bestått!" else "Prøv igjen!",
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color      = if (passed) GrassGreen else CoralRed,
                textAlign  = TextAlign.Center
            )

            // Ny trinn-opplåsing
            if (state.newGradeUnlocked) {
                Card(
                    shape  = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SunYellow.copy(0.2f)),
                    border = androidx.compose.foundation.BorderStroke(2.dp, SunYellow)
                ) {
                    Column(
                        Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🏅 Nytt trinn låst opp!", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "${state.unlockedGradeNumber}. trinn er nå tilgjengelig!",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            // Statistikk
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(24.dp),
                colors    = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ResultStatRow("✅", "Riktige svar",
                        "${state.correctAnswers} / ${chapter.questionsPerSession}")
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    ResultStatRow("🎯", "Krav for å bestå",
                        "${chapter.requiredCorrect} / ${chapter.questionsPerSession}")
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    ResultStatRow("⭐", "Poeng", "${state.score}")
                    if (passed) {
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        val best = progress.bestScores[chapter.id] ?: state.score
                        ResultStatRow("🏆", "Beste poengsum", "$best")
                    }
                }
            }

            // LK20-tilknytning
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(16.dp),
                colors   = CardDefaults.cardColors(containerColor = accent.copy(0.07f)),
                border   = androidx.compose.foundation.BorderStroke(1.5.dp, accent.copy(0.4f))
            ) {
                Row(Modifier.padding(14.dp)) {
                    Text("📖", fontSize = 18.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        chapter.competencyGoal,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF444444)
                    )
                }
            }

            // Knapper
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!passed) {
                    Button(
                        onClick   = onRetry,
                        modifier  = Modifier.fillMaxWidth().height(60.dp),
                        shape     = RoundedCornerShape(18.dp),
                        colors    = ButtonDefaults.buttonColors(containerColor = accent),
                        elevation = ButtonDefaults.buttonElevation(6.dp)
                    ) {
                        Text("🔄 Prøv igjen",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold)
                    }
                }
                OutlinedButton(
                    onClick  = onNext,
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape    = RoundedCornerShape(18.dp),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                    border   = androidx.compose.foundation.BorderStroke(2.dp, accent)
                ) {
                    Text(
                        if (passed) "📖 Tilbake til kapitler" else "← Kapitteloversikt",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultStatRow(emoji: String, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 20.sp)
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF555555))
        }
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
    }
}
