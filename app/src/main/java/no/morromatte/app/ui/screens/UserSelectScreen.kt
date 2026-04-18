package no.morromatte.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import no.morromatte.app.data.UserRepository
import no.morromatte.app.model.UserProfile
import no.morromatte.app.ui.theme.*

private val AVATAR_EMOJIS = listOf(
    "🦁", "🐯", "🐻", "🦊", "🐶", "🐱", "🐸", "🐵",
    "🦄", "🐼", "🐨", "🦋", "🦖", "🦕", "🚀", "⭐",
    "🌈", "🎮", "🏆", "🎯", "🐙", "🦈", "🦓", "🐘"
)

private val CARD_COLORS = listOf(
    SkyBlue, GrassGreen, PurpleFun, CoralRed,
    OrangeFun, PinkFun, MintGreen, SunYellow
)

@Composable
fun UserSelectScreen(
    userRepository: UserRepository,
    onUserSelected: (UserProfile) -> Unit
) {
    val users by userRepository.users.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var userToDelete by remember { mutableStateOf<UserProfile?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF9E6), Color(0xFFE3F2FD))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Text("🧮", fontSize = 52.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "Hvem spiller?",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = SkyBlue
            )
            Text(
                "Trykk på navnet ditt for å starte",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF666666)
            )
            Spacer(Modifier.height(24.dp))

            if (users.isEmpty()) {
                // Tom tilstand
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("👋", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Ingen spillere ennå!\nLegg til den første spilleren.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = Color(0xFF555555)
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(users) { user ->
                        val colorIndex = users.indexOf(user) % CARD_COLORS.size
                        UserCard(
                            user = user,
                            cardColor = CARD_COLORS[colorIndex],
                            onClick = {
                                scope.launch {
                                    userRepository.setActiveUser(user.id)
                                    onUserSelected(user)
                                }
                            },
                            onLongPress = { userToDelete = user }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "Hold inne et navn for å slette det",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF999999),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GrassGreen),
                elevation = ButtonDefaults.buttonElevation(6.dp)
            ) {
                Text(
                    "➕ Ny spiller",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }

    // ── Legg til bruker-dialog ────────────────────────────────────────────────
    if (showAddDialog) {
        AddUserDialog(
            onConfirm = { name, emoji, grade ->
                scope.launch {
                    val newUser = userRepository.addUser(name, emoji, grade)
                    userRepository.setActiveUser(newUser.id)
                    showAddDialog = false
                    onUserSelected(newUser)
                }
            },
            onDismiss = { showAddDialog = false }
        )
    }

    // ── Slett-bekreftelse ─────────────────────────────────────────────────────
    userToDelete?.let { u ->
        AlertDialog(
            onDismissRequest = { userToDelete = null },
            title = { Text("Slett ${u.name}?") },
            text = { Text("All poenghistorikk for ${u.name} vil bli borte.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { userRepository.deleteUser(u.id) }
                    userToDelete = null
                }) { Text("Slett", color = CoralRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { userToDelete = null }) { Text("Avbryt") }
            }
        )
    }
}

// ── Bruker-kort ────────────────────────────────────────────────────────────────

@Composable
private fun UserCard(
    user: UserProfile,
    cardColor: Color,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(),
        label = "scale"
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() },
                    onLongPress = { onLongPress() }
                )
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.White.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(user.emoji, fontSize = 30.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                user.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                "${user.grade}. trinn",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── Legg til bruker-dialog ─────────────────────────────────────────────────────

@Composable
private fun AddUserDialog(
    onConfirm: (name: String, emoji: String, grade: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var name          by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf(AVATAR_EMOJIS.first()) }
    var selectedGrade by remember { mutableStateOf(1) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Ny spiller",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )

                // Valgt avatar
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(SkyBlue.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(selectedEmoji, fontSize = 40.sp)
                }

                // Emoji-velger
                Text("Velg avatar:", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
                androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                    columns = GridCells.Fixed(6),
                    modifier = Modifier.height(130.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(AVATAR_EMOJIS.size) { i ->
                        val emoji = AVATAR_EMOJIS[i]
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    if (emoji == selectedEmoji) SkyBlue.copy(0.2f) else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .pointerInput(Unit) {
                                    detectTapGestures(onTap = { selectedEmoji = emoji })
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 24.sp)
                        }
                    }
                }

                // Navn
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 12) name = it },
                    label = { Text("Navn (maks 12 tegn)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Klassetrinn-velger
                Text(
                    "Hvilket trinn går du i?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..7).forEach { grade ->
                        val isSelected = selectedGrade == grade
                        Button(
                            onClick  = { selectedGrade = grade },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape    = RoundedCornerShape(12.dp),
                            colors   = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) SkyBlue else Color(0xFFE3F2FD),
                                contentColor   = if (isSelected) Color.White else Color(0xFF1565C0)
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                "$grade.",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize   = 15.sp
                            )
                        }
                    }
                }
                Text(
                    "Trinn ${selectedGrade}–7 låses opp i pensum-modus",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SkyBlue,
                    fontWeight = FontWeight.Bold
                )

                // Knapper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Avbryt") }

                    Button(
                        onClick  = { if (name.isNotBlank()) onConfirm(name, selectedEmoji, selectedGrade) },
                        enabled  = name.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(14.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = GrassGreen)
                    ) {
                        Text("Start!", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
