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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.morromatte.app.viewmodel.DuelAnswerFeedback
import no.morromatte.app.viewmodel.DuelViewModel
import no.morromatte.app.ui.theme.*
import kotlin.random.Random

@Composable
fun DuelScreen(viewModel: DuelViewModel, onGameFinished: () -> Unit) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isGameOver) {
        if (state.isGameOver) onGameFinished()
    }

    val q = state.currentQuestion ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.horizontalGradient(listOf(Color(0xFFFFE0EC), Color(0xFFFFE0EC))))
    ) {
        Row(modifier = Modifier.fillMaxSize()) {

            // ── Spiller 1 (left) ───────────────────────────────────────────
            PlayerSide(
                playerNumber = 1,
                playerLabel = "Spiller 1",
                wins = state.p1Wins,
                options = q.options,
                correctAnswer = q.correctAnswer,
                isRoundOver = state.isRoundOver,
                myAnswer = state.p1Answer,
                feedback = state.roundFeedback,
                color = SkyBlue,
                modifier = Modifier.weight(1f),
                onAnswer = { viewModel.playerAnswer(1, it) }
            )

            // ── Center divider with question ────────────────────────────────
            Column(
                modifier = Modifier
                    .width(160.dp)
                    .fillMaxHeight()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Scoreboard
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "${state.p1Wins}",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyBlue
                    )
                    Text("–", fontSize = 28.sp, color = Color.Gray)
                    Text(
                        "${state.p2Wins}",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PinkFun
                    )
                }

                // Question bubble
                Card(
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(12.dp),
                    modifier = Modifier.size(140.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        val feedbackText = when (state.roundFeedback) {
                            DuelAnswerFeedback.P1_CORRECT -> "P1 🎉"
                            DuelAnswerFeedback.P2_CORRECT -> "P2 🎉"
                            DuelAnswerFeedback.BOTH_WRONG -> "❌"
                            DuelAnswerFeedback.NONE -> null
                        }
                        if (feedbackText != null) {
                            Text(feedbackText, fontSize = 28.sp, textAlign = TextAlign.Center)
                        } else {
                            Text(
                                q.questionText,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Round info
                Text(
                    "Runde ${state.roundIndex + 1}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )
                Text(
                    "Første til 5 vinner!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }

            // ── Spiller 2 (right) ──────────────────────────────────────────
            PlayerSide(
                playerNumber = 2,
                playerLabel = "Spiller 2",
                wins = state.p2Wins,
                options = q.options,
                correctAnswer = q.correctAnswer,
                isRoundOver = state.isRoundOver,
                myAnswer = state.p2Answer,
                feedback = state.roundFeedback,
                color = PinkFun,
                modifier = Modifier.weight(1f),
                onAnswer = { viewModel.playerAnswer(2, it) }
            )
        }
    }
}

@Composable
private fun PlayerSide(
    playerNumber: Int,
    playerLabel: String,
    wins: Int,
    options: List<Int>,
    correctAnswer: Int,
    isRoundOver: Boolean,
    myAnswer: Int?,
    feedback: DuelAnswerFeedback,
    color: Color,
    modifier: Modifier = Modifier,
    onAnswer: (Int) -> Unit
) {
    val iWon = (playerNumber == 1 && feedback == DuelAnswerFeedback.P1_CORRECT) ||
               (playerNumber == 2 && feedback == DuelAnswerFeedback.P2_CORRECT)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(color.copy(alpha = if (iWon) 0.18f else 0.06f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Player label + wins
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(playerLabel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = color)
            Row {
                repeat(5) { i ->
                    Text(if (i < wins) "⭐" else "☆", fontSize = 20.sp)
                }
            }
        }

        // Answer buttons
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { option ->
                val isSelected = myAnswer == option
                val isCorrect = option == correctAnswer
                val bgColor by animateColorAsState(
                    targetValue = when {
                        isRoundOver && isCorrect -> GrassGreen
                        isRoundOver && isSelected && !isCorrect -> CoralRed
                        isSelected -> color.copy(alpha = 0.5f)
                        else -> Color.White
                    },
                    label = "duelBtn"
                )
                Button(
                    onClick = { if (!isRoundOver) onAnswer(option) },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = bgColor),
                    elevation = ButtonDefaults.buttonElevation(4.dp)
                ) {
                    Text(
                        "$option",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isRoundOver && (isCorrect || isSelected)) Color.White else Color(0xFF1A1A1A)
                    )
                }
            }
        }

        // Winner badge
        AnimatedVisibility(visible = iWon) {
            Text("🏆 Vant runden!", style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.ExtraBold)
        }
    }
}

// ── Duel result screen ─────────────────────────────────────────────────────────

@Composable
fun DuelResultScreen(
    viewModel: DuelViewModel,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val winner = state.winner

    // Confetti particles
    val particles = remember { List(60) { ConfettiParticle() } }
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val tick by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)),
        label = "tick"
    )

    Box(
        Modifier.fillMaxSize().background(Color(0xFFFFF9E6)),
        contentAlignment = Alignment.Center
    ) {
        // Confetti layer
        if (winner != null) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                particles.forEach { p ->
                    val x = ((p.x + tick * p.speedX) % 1f) * size.width
                    val y = ((p.y + tick * p.speedY) % 1f) * size.height
                    drawCircle(color = p.color, radius = p.radius, center = Offset(x, y))
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(if (winner != null) "🏆" else "🤝", fontSize = 80.sp)
            Text(
                when (winner) {
                    1 -> "Spiller 1 vinner!"
                    2 -> "Spiller 2 vinner!"
                    else -> "Uavgjort!"
                },
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (winner == 1) SkyBlue else PinkFun,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Spiller 1", style = MaterialTheme.typography.titleMedium, color = SkyBlue)
                    Text("${state.p1Wins}", fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = SkyBlue)
                    Text("seire", style = MaterialTheme.typography.bodyMedium)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Spiller 2", style = MaterialTheme.typography.titleMedium, color = PinkFun)
                    Text("${state.p2Wins}", fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = PinkFun)
                    Text("seire", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PinkFun)
            ) {
                Text("🔄 Spill igjen!", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
            OutlinedButton(
                onClick = onHome,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("🏠 Hjem", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

private class ConfettiParticle {
    val x = Random.nextFloat()
    val y = Random.nextFloat()
    val speedX = (Random.nextFloat() - 0.5f) * 0.3f
    val speedY = Random.nextFloat() * 0.4f + 0.1f
    val radius = Random.nextFloat() * 8f + 4f
    val color = listOf(
        Color(0xFFFFD600), Color(0xFF29B6F6), Color(0xFF66BB6A),
        Color(0xFFEF5350), Color(0xFFAB47BC), Color(0xFFFF7043)
    ).random()
}
