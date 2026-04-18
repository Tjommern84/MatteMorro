package no.morromatte.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import kotlinx.coroutines.launch
import no.morromatte.app.data.DifficultyRepository
import no.morromatte.app.model.GameMode
import no.morromatte.app.util.SoundManager
import no.morromatte.app.viewmodel.GameViewModel
import no.morromatte.app.ui.theme.*

@Composable
fun ResultScreen(
    viewModel: GameViewModel,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit,
    difficultyRepository: DifficultyRepository? = null
) {
    val state    = viewModel.state.collectAsState().value
    val mode     = state.mode
    val total    = state.questions.size
    val correct  = state.correctAnswers
    val score    = state.score
    val seconds  = state.totalElapsedSeconds
    val bonus    = state.bonusPoints
    val modeColor = mode.color
    val delta    = state.difficultyDelta
    val newLevel = (state.difficultyLevel + delta).coerceIn(1f, 10f)
    val scope2   = rememberCoroutineScope()

    // Fix #1: bruk state.stars fra GameEngine – ikke beregn lokalt
    val stars = state.stars

    val (emoji, message) = when (stars) {
        3 -> if (state.isTableMaster) "🏅" to "Tabellmester! Alle riktige!" else "🏆" to "Perfekt! Du er en mattemester!"
        2 -> "😄" to "Godt jobbet! Nesten perfekt!"
        1 -> "🙂" to "Godt forsøk! Øv litt mer!"
        else -> "😅" to "Ikke gi opp – du klarer det!"
    }

    // Feiringslyd ved 3 stjerner
    LaunchedEffect(Unit) {
        if (stars == 3) SoundManager.playCelebration()
    }

    // Entry animations
    val emojiScale  = remember { Animatable(0f) }
    val starsScale  = remember { Animatable(0f) }
    val scope       = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        scope.launch { emojiScale.animateTo(1f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMedium)) }
        scope.launch {
            kotlinx.coroutines.delay(250)
            starsScale.animateTo(1f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF9E6), modeColor.copy(alpha = 0.1f)))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Emoji
            Text(emoji, fontSize = 80.sp, modifier = Modifier.scale(emojiScale.value))

            // Stjerner
            Row(modifier = Modifier.scale(starsScale.value)) {
                repeat(3) { i -> Text(if (i < stars) "⭐" else "☆", fontSize = 44.sp) }
            }

            // Melding
            Text(
                message,
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign  = TextAlign.Center
            )

            // Statistikk-kort
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(24.dp),
                colors    = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    StatRow("✅", "Riktige svar", "$correct / $total")
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    StatRow("⭐", "Poeng", "$score")
                    if (bonus > 0) {
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        StatRow("🎁", "Bonuspoeng", "+$bonus")
                    }
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    val m = seconds / 60; val s = seconds % 60
                    StatRow("⏱", "Tid brukt", if (m > 0) "${m}m ${s}s" else "${s}s")
                    if (mode == GameMode.LIGHTNING) {
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        StatRow("⚡", "Tid til overs", "${state.lightningSecondsLeft}s × 2 = $bonus p")
                    }
                    if (mode == GameMode.SURVIVAL) {
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        StatRow("❤️", "Liv igjen", "${state.lives} / 3")
                    }
                    if (mode == GameMode.TIMES_TABLE && state.isTableMaster) {
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        StatRow("🏅", "Tabellmester!", "${state.selectedTable}× tabellen!")
                    }
                }
            }

            // Vanskelighetsgrad-tilbakemelding
            if (mode !in listOf(GameMode.MISTAKE_TRAINING, GameMode.DAILY, GameMode.DUEL)) {
                val lvlColor = DifficultyRepository.levelColor(newLevel)
                Card(
                    modifier  = Modifier.fillMaxWidth(),
                    shape     = RoundedCornerShape(20.dp),
                    colors    = CardDefaults.cardColors(containerColor = lvlColor.copy(alpha = 0.1f)),
                    border    = androidx.compose.foundation.BorderStroke(2.dp, lvlColor)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val deltaText = when {
                            delta > 0.1f  -> "Nivå opp! ↑"
                            delta < -0.1f -> "Nivå ned ↓"
                            else          -> "Nivå uendret"
                        }
                        Text(
                            deltaText,
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color      = lvlColor
                        )
                        Text(
                            DifficultyRepository.levelLabel(newLevel),
                            style = MaterialTheme.typography.bodyLarge,
                            color = lvlColor
                        )
                        if (difficultyRepository != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick  = { scope2.launch { difficultyRepository.decreaseLevel() } },
                                    modifier = Modifier.weight(1f),
                                    shape    = RoundedCornerShape(12.dp),
                                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = CoralRed),
                                    border   = androidx.compose.foundation.BorderStroke(2.dp, CoralRed)
                                ) { Text("👇 For vanskelig", style = MaterialTheme.typography.bodyMedium) }

                                OutlinedButton(
                                    onClick  = { scope2.launch { difficultyRepository.increaseLevel() } },
                                    modifier = Modifier.weight(1f),
                                    shape    = RoundedCornerShape(12.dp),
                                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = GrassGreen),
                                    border   = androidx.compose.foundation.BorderStroke(2.dp, GrassGreen)
                                ) { Text("💪 For lett", style = MaterialTheme.typography.bodyMedium) }
                            }
                        }
                    }
                }
            }

            // Knapper
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick   = onPlayAgain,
                    modifier  = Modifier.fillMaxWidth().height(60.dp),
                    shape     = RoundedCornerShape(18.dp),
                    colors    = ButtonDefaults.buttonColors(containerColor = modeColor),
                    elevation = ButtonDefaults.buttonElevation(6.dp)
                ) {
                    Text("🔄 Spill igjen!", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
                    onClick  = onHome,
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape    = RoundedCornerShape(18.dp),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = SkyBlue),
                    border   = androidx.compose.foundation.BorderStroke(2.dp, SkyBlue)
                ) {
                    Text("🏠 Hjem", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun StatRow(emoji: String, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, color = Color(0xFF555555))
        }
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
    }
}
