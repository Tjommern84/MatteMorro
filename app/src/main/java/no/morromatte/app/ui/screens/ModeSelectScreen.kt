package no.morromatte.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.morromatte.app.data.ScoreRepository
import no.morromatte.app.model.GameMode
import no.morromatte.app.model.MathTopic
import no.morromatte.app.viewmodel.GameConfig

@Composable
fun ModeSelectScreen(
    mode: GameMode,
    scoreRepository: ScoreRepository,
    onStart: (GameConfig) -> Unit,
    onBack: () -> Unit
) {
    val scoreData by scoreRepository.scoreData.collectAsState(initial = no.morromatte.app.data.ScoreData())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(mode.color.copy(alpha = 0.15f), Color(0xFFFFF9E6))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(mode.emoji, fontSize = 60.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    mode.displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = mode.color
                )
                Text(
                    mode.shortDesc,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF555555),
                    textAlign = TextAlign.Center
                )
            }

            // Mode-specific config
            when (mode) {
                GameMode.CLASSIC -> ClassicConfig(onStart)
                GameMode.TIMES_TABLE -> TimesTableConfig(
                    unlockedTables = scoreData.unlockedTables,
                    onStart = onStart
                )
                GameMode.LIGHTNING -> LightningConfig(onStart)
                GameMode.SURVIVAL -> SurvivalConfig(onStart)
                GameMode.COUNTDOWN -> CountdownConfig(onStart)
                GameMode.MISTAKE_TRAINING -> MistakeTrainingConfig(onStart)
                GameMode.DUEL -> DuelConfig(onStart)
                GameMode.DAILY -> DailyConfig(onStart)
                GameMode.CURRICULUM -> CurriculumConfig(onStart)
            }

            // Back button
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("← Tilbake", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

// ── Per-mode config composables ───────────────────────────────────────────────

@Composable
private fun ClassicConfig(onStart: (GameConfig) -> Unit) {
    var topic by remember { mutableStateOf(MathTopic.MIXED) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Velg tema:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        TopicSelector(selected = topic, onSelect = { topic = it })
        InfoBox("📚 10 spørsmål • Ingen tidspress • Hint tilgjengelig")
        StartButton(color = GameMode.CLASSIC.color) {
            onStart(GameConfig(GameMode.CLASSIC, topic))
        }
    }
}

@Composable
private fun TimesTableConfig(unlockedTables: Set<Int>, onStart: (GameConfig) -> Unit) {
    var selectedTable by remember { mutableStateOf(2) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Velg tabell:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        // 3-column grid of table buttons 2-10
        val rows = (2..10).chunked(3)
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { table ->
                    val unlocked = unlockedTables.contains(table)
                    val selected = selectedTable == table
                    Button(
                        onClick = { if (unlocked) selectedTable = table },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                selected -> GameMode.TIMES_TABLE.color
                                unlocked -> Color(0xFFE1BEE7)
                                else -> Color(0xFFDDDDDD)
                            },
                            contentColor = if (selected || unlocked) Color.White else Color(0xFF999999)
                        )
                    ) {
                        Text(
                            if (unlocked) "${table}×" else "🔒",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }
                // fill remaining cols
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        InfoBox("✖️ 12 spørsmål • Dekker hele tabellen • Lås opp neste med alle riktige")
        StartButton(color = GameMode.TIMES_TABLE.color) {
            onStart(GameConfig(GameMode.TIMES_TABLE, selectedTable = selectedTable))
        }
    }
}

@Composable
private fun LightningConfig(onStart: (GameConfig) -> Unit) {
    var topic by remember { mutableStateOf(MathTopic.MIXED) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Velg tema:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        TopicSelector(selected = topic, onSelect = { topic = it })
        InfoBox("⚡ 20 spørsmål • 60 sekunder • Bonuspoeng for ubrukt tid")
        StartButton(color = GameMode.LIGHTNING.color) {
            onStart(GameConfig(GameMode.LIGHTNING, topic))
        }
    }
}

@Composable
private fun SurvivalConfig(onStart: (GameConfig) -> Unit) {
    var topic by remember { mutableStateOf(MathTopic.MIXED) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Velg tema:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        TopicSelector(selected = topic, onSelect = { topic = it })
        InfoBox("❤️ 3 liv • Vanskelighetsgrad øker • Kom så langt du kan!")
        StartButton(color = GameMode.SURVIVAL.color) {
            onStart(GameConfig(GameMode.SURVIVAL, topic))
        }
    }
}

@Composable
private fun CountdownConfig(onStart: (GameConfig) -> Unit) {
    var topic by remember { mutableStateOf(MathTopic.MIXED) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Velg tema:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        TopicSelector(selected = topic, onSelect = { topic = it })
        InfoBox("⏱️ 10 sek per spørsmål • 3 liv • +5 bonus for svar under 3 sek")
        StartButton(color = GameMode.COUNTDOWN.color) {
            onStart(GameConfig(GameMode.COUNTDOWN, topic))
        }
    }
}

@Composable
private fun MistakeTrainingConfig(onStart: (GameConfig) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoBox("🎯 Øv på oppgaver du har svart feil på\nDe fjernes etter 3 riktige på rad")
        StartButton(color = GameMode.MISTAKE_TRAINING.color) {
            onStart(GameConfig(GameMode.MISTAKE_TRAINING))
        }
    }
}

@Composable
private fun DuelConfig(onStart: (GameConfig) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoBox("⚔️ To spillere på samme nettbrett\nFørste til 5 vunne runder vinner!")
        StartButton(color = GameMode.DUEL.color) {
            onStart(GameConfig(GameMode.DUEL))
        }
    }
}

@Composable
private fun DailyConfig(onStart: (GameConfig) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoBox("🌟 Ny utfordring hver dag\nSamme utfordring for alle spillere")
        StartButton(color = GameMode.DAILY.color) {
            onStart(GameConfig(GameMode.DAILY))
        }
    }
}

@Composable
private fun CurriculumConfig(onStart: (GameConfig) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoBox("📖 Gå gjennom mattepensum trinn for trinn\nBasert på LK20")
        StartButton(color = GameMode.CURRICULUM.color) {
            onStart(GameConfig(GameMode.CURRICULUM))
        }
    }
}

// ── Shared helpers ────────────────────────────────────────────────────────────

@Composable
private fun TopicSelector(selected: MathTopic, onSelect: (MathTopic) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MathTopic.values().forEach { topic ->
            FilterChip(
                selected = selected == topic,
                onClick = { onSelect(topic) },
                label = {
                    Text("${topic.emoji} ${topic.displayName}", fontWeight = FontWeight.Bold)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun InfoBox(text: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF444444),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StartButton(color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(64.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        elevation = ButtonDefaults.buttonElevation(6.dp)
    ) {
        Text(
            "▶ Start!",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
