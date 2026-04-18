package no.morromatte.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import no.morromatte.app.data.CurriculumRepository
import no.morromatte.app.data.DailyChallengeRepository
import no.morromatte.app.data.DifficultyRepository
import no.morromatte.app.data.MistakeRepository
import no.morromatte.app.data.ScoreRepository
import no.morromatte.app.data.UserRepository
import no.morromatte.app.model.GameMode
import no.morromatte.app.model.UserProfile
import no.morromatte.app.notification.DailyReminderWorker
import no.morromatte.app.notification.NotificationHelper
import no.morromatte.app.ui.screens.*
import no.morromatte.app.ui.theme.MatteMorroTheme
import no.morromatte.app.viewmodel.*

sealed class Screen {
    object UserSelect  : Screen()
    object Home        : Screen()
    data class ModeSelect(val mode: GameMode) : Screen()
    object Game        : Screen()
    object DuelGame    : Screen()
    object Result      : Screen()
    object DuelResult  : Screen()
    object Curriculum     : Screen()
    object PrivacyPolicy  : Screen()
}

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) DailyReminderWorker.schedule(applicationContext)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Notification channel (trygt å kalle alltid)
        NotificationHelper.createChannel(this)

        // Be om tillatelse til varsler på Android 13+ (POST_NOTIFICATIONS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED
            ) {
                DailyReminderWorker.schedule(this)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            // Android 8–12: ingen runtime-tillatelse nødvendig
            DailyReminderWorker.schedule(this)
        }

        val scoreRepo      = ScoreRepository(applicationContext)
        val mistakeRepo    = MistakeRepository(applicationContext)
        val dailyRepo      = DailyChallengeRepository(applicationContext)
        val difficultyRepo = DifficultyRepository(applicationContext)
        val userRepo       = UserRepository(applicationContext)
        val curriculumRepo = CurriculumRepository(applicationContext)

        setContent {
            MatteMorroTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MatteMorroApp(
                        scoreRepo, mistakeRepo, dailyRepo,
                        difficultyRepo, userRepo, curriculumRepo
                    )
                }
            }
        }
    }
}

@Composable
fun MatteMorroApp(
    scoreRepo: ScoreRepository,
    mistakeRepo: MistakeRepository,
    dailyRepo: DailyChallengeRepository,
    difficultyRepo: DifficultyRepository,
    userRepo: UserRepository,
    curriculumRepo: CurriculumRepository
) {
    var screen     by remember { mutableStateOf<Screen>(Screen.UserSelect) }
    var activeUser by remember { mutableStateOf<UserProfile?>(null) }
    val appScope   = androidx.compose.runtime.rememberCoroutineScope()

    val gameViewModel: GameViewModel = viewModel(
        factory = GameViewModelFactory(scoreRepo, mistakeRepo, dailyRepo, difficultyRepo)
    )
    val duelViewModel: DuelViewModel = viewModel(factory = DuelViewModelFactory())
    val curriculumViewModel: CurriculumViewModel = viewModel(
        factory = CurriculumViewModelFactory(curriculumRepo, scoreRepo)
    )

    when (val s = screen) {

        is Screen.UserSelect -> UserSelectScreen(
            userRepository = userRepo,
            onUserSelected = { user ->
                activeUser = user
                scoreRepo.setActiveUser(user.id)
                mistakeRepo.setActiveUser(user.id)
                dailyRepo.setActiveUser(user.id)
                difficultyRepo.setActiveUser(user.id)
                curriculumRepo.setActiveUser(user.id)
                // Lås opp pensum-trinn opp til brukerens klassetrinn
                appScope.launch { curriculumRepo.initForGrade(user.grade) }
                screen = Screen.Home
            }
        )

        is Screen.Home -> HomeScreen(
            scoreRepository      = scoreRepo,
            activeUser           = activeUser,
            onPrivacyPolicy      = { screen = Screen.PrivacyPolicy },
            onModeSelected       = { mode ->
                if (mode == GameMode.CURRICULUM) screen = Screen.Curriculum
                else screen = Screen.ModeSelect(mode)
            },
            onSwitchUser         = { screen = Screen.UserSelect },
            difficultyRepository = difficultyRepo
        )

        is Screen.ModeSelect -> ModeSelectScreen(
            mode            = s.mode,
            scoreRepository = scoreRepo,
            onStart         = { config ->
                if (config.mode == GameMode.DUEL) {
                    duelViewModel.startDuel()
                    screen = Screen.DuelGame
                } else {
                    gameViewModel.startGame(config)
                    screen = Screen.Game
                }
            },
            onBack = { screen = Screen.Home }
        )

        is Screen.Game -> GameScreen(
            viewModel      = gameViewModel,
            onGameFinished = { screen = Screen.Result },
            onQuit         = { screen = Screen.Home }
        )

        is Screen.DuelGame -> DuelScreen(
            viewModel      = duelViewModel,
            onGameFinished = { screen = Screen.DuelResult }
        )

        is Screen.Result -> ResultScreen(
            viewModel            = gameViewModel,
            difficultyRepository = difficultyRepo,
            onPlayAgain          = {
                val st = gameViewModel.state.value
                gameViewModel.startGame(GameConfig(st.mode, st.topic, st.selectedTable))
                screen = Screen.Game
            },
            onHome = { screen = Screen.Home }
        )

        is Screen.DuelResult -> DuelResultScreen(
            viewModel   = duelViewModel,
            onPlayAgain = { duelViewModel.startDuel(); screen = Screen.DuelGame },
            onHome      = { screen = Screen.Home }
        )

        is Screen.Curriculum -> CurriculumScreen(
            viewModel = curriculumViewModel,
            onBack    = { screen = Screen.Home }
        )

        is Screen.PrivacyPolicy -> PrivacyPolicyScreen(
            onBack = { screen = Screen.Home }
        )
    }
}
