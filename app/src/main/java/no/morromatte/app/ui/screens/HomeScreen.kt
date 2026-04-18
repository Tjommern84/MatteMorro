package no.morromatte.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import no.morromatte.app.data.DifficultyRepository
import no.morromatte.app.data.ScoreRepository
import no.morromatte.app.model.GameMode
import no.morromatte.app.model.UserProfile
import no.morromatte.app.ui.theme.*

@Composable
fun HomeScreen(
    scoreRepository: ScoreRepository,
    activeUser: UserProfile?,
    onModeSelected: (GameMode) -> Unit,
    onSwitchUser: () -> Unit,
    difficultyRepository: DifficultyRepository? = null,
    onPrivacyPolicy: () -> Unit = {}
) {
    val scoreData by scoreRepository.scoreData.collectAsState(initial = no.morromatte.app.data.ScoreData())
    val diffData by difficultyRepository?.difficultyData?.collectAsState(
        initial = no.morromatte.app.data.DifficultyData()
    ) ?: remember { mutableStateOf(no.morromatte.app.data.DifficultyData()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF9E6), Color(0xFFE3F2FD))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Aktiv bruker + bytt bruker-knapp
            if (activeUser != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(activeUser.emoji, fontSize = 28.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            activeUser.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF333333)
                        )
                    }
                    TextButton(onClick = onSwitchUser) {
                        Text("Bytt spiller 🔄", style = MaterialTheme.typography.bodyMedium, color = SkyBlue)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Title
            Text("🧮", fontSize = 52.sp, textAlign = TextAlign.Center)
            Text(
                "MatteMorro!",
                style = MaterialTheme.typography.headlineLarge,
                color = SkyBlue,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Velg spillmodus",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF555555)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Nivå-badge
            val lvlColor = DifficultyRepository.levelColor(diffData.level)
            Card(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = lvlColor.copy(alpha = 0.15f)),
                border = androidx.compose.foundation.BorderStroke(2.dp, lvlColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        DifficultyRepository.levelLabel(diffData.level),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = lvlColor
                    )
                    Text(
                        "Nivå ${diffData.level.toInt()}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = lvlColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Stats bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatBubble("⭐", "Totalt", "${scoreData.totalScore}")
                StatBubble("🏆", "Lynrunde", "${scoreData.lightningHighscore}")
                StatBubble("🔥", "Streak", "${scoreData.streak}")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mode grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(GameMode.values()) { mode ->
                    ModeCard(mode = mode, onClick = { onModeSelected(mode) })
                }
            }

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = onPrivacyPolicy,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    "🔒 Personvern",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF999999)
                )
            }
        }
    }
}

@Composable
private fun ModeCard(mode: GameMode, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = mode.color),
        elevation = CardDefaults.cardElevation(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(mode.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                mode.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                mode.shortDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun StatBubble(emoji: String, label: String, value: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 22.sp)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
    }
}
