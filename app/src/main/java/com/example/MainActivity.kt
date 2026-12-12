package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.audio.GameFeedbackPlayer
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutUser
import com.example.data.LeaderboardRepository
import com.example.data.PreferencesRepository
import com.example.ui.icons.AppIcons
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CharadesPlayScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MatchSetupScreen
import com.example.ui.theme.ChezaKenyaTheme
import com.example.viewmodel.ChezaViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object ChezaRoutes {
    const val HOME = "home"
    const val LEADERBOARD = "leaderboard"
    const val HISTORY = "history"
    const val SETUP = "setup"
    const val PLAY = "play"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()
        setContent {
            ChezaKenyaTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val hasFirebase = remember(context) { FirebaseApp.getApps(context).isNotEmpty() }

    var currentUser by remember {
        mutableStateOf<FirebaseUser?>(if (hasFirebase) Firebase.auth.currentUser else null)
    }
    var isGuestMode by remember { mutableStateOf(false) }

    DisposableEffect(hasFirebase) {
        if (!hasFirebase) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
                if (auth.currentUser != null) {
                    isGuestMode = false
                }
            }
            Firebase.auth.addAuthStateListener(listener)
            onDispose { Firebase.auth.removeAuthStateListener(listener) }
        }
    }

    LaunchedEffect(hasFirebase) {
        if (hasFirebase && Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isGuestMode = false
                    currentUser = Firebase.auth.currentUser
                },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null && !isGuestMode) {
        AuthScreen(
            onAuthSuccess = {
                isGuestMode = false
                currentUser = if (hasFirebase) Firebase.auth.currentUser else null
            },
            onPlayAsGuest = { isGuestMode = true }
        )
    } else {
        key(user?.uid ?: "guest") {
            ChezaAuthenticatedRoot(
                user = user,
                onAuthSuccess = {
                    isGuestMode = false
                    currentUser = if (hasFirebase) Firebase.auth.currentUser else null
                },
                onSignOut = {
                    if (user == null) {
                        isGuestMode = false
                    } else {
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = {
                                isGuestMode = false
                                currentUser = null
                            }
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun ChezaAuthenticatedRoot(
    user: FirebaseUser?,
    onAuthSuccess: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val isGuest = user == null
    val leaderboardRepo = remember(user?.uid) {
        if (user == null) {
            null
        } else {
            val databaseId = appContext.getString(R.string.firestore_database_id)
            LeaderboardRepository(FirebaseFirestore.getInstance(databaseId))
        }
    }
    val prefsRepo = remember(appContext) {
        PreferencesRepository(appContext)
    }
    val feedbackPlayer = remember(appContext) {
        GameFeedbackPlayer(appContext)
    }
    DisposableEffect(feedbackPlayer) {
        onDispose { feedbackPlayer.release() }
    }

    val displayName = user?.displayName?.takeIf { it.isNotBlank() } ?: if (isGuest) "Guest" else "Player"

    val viewModel: ChezaViewModel = viewModel(
        key = user?.uid ?: "guest",
        factory = ChezaViewModel.factory(
            leaderboardRepository = leaderboardRepo,
            preferencesRepository = prefsRepo,
            currentUserId = user?.uid ?: "",
            defaultDisplayName = displayName
        )
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val configuredTeams by viewModel.configuredTeams.collectAsStateWithLifecycle()
    val matchState by viewModel.matchState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val userMatchesState by viewModel.userMatchesState.collectAsStateWithLifecycle()
    val nicknameMessage by viewModel.nicknameMessage.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ChezaRoutes.HOME

    val showChrome = currentRoute in setOf(
        ChezaRoutes.HOME,
        ChezaRoutes.LEADERBOARD,
        ChezaRoutes.HISTORY
    )

    val effectiveNickname = settings.customNickname.ifBlank { displayName }

    val launchMatchDirectly: (String) -> Unit = { catId ->
        viewModel.startNewMatch(
            categoryId = catId,
            autoStartCountdown = true,
            onCountdownTick = { feedbackPlayer.playTick(settings.soundEnabled) },
            onRoundEnded = { feedbackPlayer.playRoundEnd(settings.soundEnabled, settings.hapticsEnabled) }
        )
        navController.navigate(ChezaRoutes.PLAY) {
            popUpTo(ChezaRoutes.HOME)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth > maxHeight || maxWidth >= 560.dp

        Scaffold(
            contentWindowInsets = if (showChrome) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NavigationBarItem(
                            selected = currentRoute == ChezaRoutes.HOME,
                            onClick = {
                                navController.navigate(ChezaRoutes.HOME) {
                                    popUpTo(ChezaRoutes.HOME) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == ChezaRoutes.HOME) AppIcons.SportsEsports else AppIcons.SportsEsportsOutlined,
                                    contentDescription = stringResource(R.string.nav_play)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_play)) },
                            modifier = Modifier.testTag("nav_play")
                        )
                        NavigationBarItem(
                            selected = currentRoute == ChezaRoutes.LEADERBOARD,
                            onClick = {
                                navController.navigate(ChezaRoutes.LEADERBOARD) {
                                    popUpTo(ChezaRoutes.HOME)
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == ChezaRoutes.LEADERBOARD) AppIcons.Leaderboard else AppIcons.LeaderboardOutlined,
                                    contentDescription = stringResource(R.string.nav_leaderboard)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_leaderboard)) },
                            modifier = Modifier.testTag("nav_leaderboard")
                        )
                        NavigationBarItem(
                            selected = currentRoute == ChezaRoutes.HISTORY,
                            onClick = {
                                navController.navigate(ChezaRoutes.HISTORY) {
                                    popUpTo(ChezaRoutes.HOME)
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (currentRoute == ChezaRoutes.HISTORY) AppIcons.History else AppIcons.HistoryOutlined,
                                    contentDescription = stringResource(R.string.nav_history)
                                )
                            },
                            label = { Text(stringResource(R.string.nav_history)) },
                            modifier = Modifier.testTag("nav_history")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp, bottom = 6.dp)
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1B1C1E))
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_app_icon_guessup),
                                    contentDescription = "GuessUp! logo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    ) {
                        NavigationRailItem(
                            selected = currentRoute == ChezaRoutes.HOME,
                            onClick = {
                                navController.navigate(ChezaRoutes.HOME) {
                                    popUpTo(ChezaRoutes.HOME) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(AppIcons.SportsEsports, contentDescription = stringResource(R.string.nav_play))
                            },
                            label = { Text(stringResource(R.string.nav_play)) }
                        )
                        NavigationRailItem(
                            selected = currentRoute == ChezaRoutes.LEADERBOARD,
                            onClick = {
                                navController.navigate(ChezaRoutes.LEADERBOARD) {
                                    popUpTo(ChezaRoutes.HOME)
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(AppIcons.Leaderboard, contentDescription = stringResource(R.string.nav_leaderboard))
                            },
                            label = { Text(stringResource(R.string.nav_leaderboard)) }
                        )
                        NavigationRailItem(
                            selected = currentRoute == ChezaRoutes.HISTORY,
                            onClick = {
                                navController.navigate(ChezaRoutes.HISTORY) {
                                    popUpTo(ChezaRoutes.HOME)
                                    launchSingleTop = true
                                }
                            },
                            icon = {
                                Icon(AppIcons.History, contentDescription = stringResource(R.string.nav_history))
                            },
                            label = { Text(stringResource(R.string.nav_history)) }
                        )
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ChezaRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ChezaRoutes.HOME) {
                        HomeScreen(
                            categories = categories,
                            selectedCategoryId = selectedCategoryId,
                            teams = configuredTeams,
                            settings = settings,
                            onSelectCategory = { viewModel.selectCategory(it) },
                            onSelectPlayMode = { viewModel.setPlayMode(it) },
                            onAdjustRoundSeconds = { viewModel.setRoundSeconds(it) },
                            onSetTeamCount = { viewModel.setTeamCount(it) },
                            onOpenSetup = { navController.navigate(ChezaRoutes.SETUP) },
                            onQuickStartMatch = launchMatchDirectly
                        )
                    }

                    composable(ChezaRoutes.SETUP) {
                        val activeCat = categories.firstOrNull { it.id == selectedCategoryId } ?: categories.first()
                        MatchSetupScreen(
                            category = activeCat,
                            teams = configuredTeams,
                            settings = settings,
                            onBack = { navController.popBackStack() },
                            onSetPlayMode = { viewModel.setPlayMode(it) },
                            onSetTeamCount = { viewModel.setTeamCount(it) },
                            onUpdateTeamName = { idx, name -> viewModel.updateTeamName(idx, name) },
                            onSetRoundSeconds = { viewModel.setRoundSeconds(it) },
                            onSetRoundsPerTeam = { viewModel.setRoundsPerTeam(it) },
                            onSetTiltEnabled = { viewModel.setTiltEnabled(it) },
                            onSetTiltSensitivity = { viewModel.setTiltSensitivity(it) },
                            onSetShowCluesByDefault = { viewModel.setShowCluesByDefault(it) },
                            onSetSoundEnabled = { viewModel.setSoundEnabled(it) },
                            onSetHapticsEnabled = { viewModel.setHapticsEnabled(it) },
                            onSetTouchControlsEnabled = { viewModel.setTouchControlsEnabled(it) },
                            onSetPassPenaltyEnabled = { viewModel.setPassPenaltyEnabled(it) },
                            onSetMaxPassesPerTurn = { viewModel.setMaxPassesPerTurn(it) },
                            onStartMatch = { launchMatchDirectly(selectedCategoryId) }
                        )
                    }

                    composable(ChezaRoutes.PLAY) {
                        CharadesPlayScreen(
                            matchState = matchState,
                            settings = settings,
                            onStartCountdown = { onTick, onEnd ->
                                viewModel.beginTurnCountdown(onTick, onEnd)
                            },
                            onRecordOutcome = { isCorrect ->
                                viewModel.recordCardOutcome(isCorrect)
                            },
                            onTogglePause = { viewModel.togglePause() },
                            onToggleClue = { viewModel.toggleCardClue() },
                            onToggleReviewItem = { idx ->
                                viewModel.toggleTurnResultAt(idx)
                            },
                            onEndRoundEarly = { onEnd ->
                                viewModel.endRoundEarly(onEnd)
                            },
                            onConfirmTurn = {
                                viewModel.confirmTurnAndAdvance()
                            },
                            onRetryLeaderboardSync = {
                                viewModel.submitMatchToLeaderboard()
                            },
                            onPlayAgain = {
                                launchMatchDirectly(selectedCategoryId)
                            },
                            onExitToHome = {
                                viewModel.abortActiveMatch()
                                navController.navigate(ChezaRoutes.HOME) {
                                    popUpTo(ChezaRoutes.HOME) { inclusive = true }
                                }
                            },
                            onOpenLeaderboard = {
                                viewModel.abortActiveMatch()
                                navController.navigate(ChezaRoutes.LEADERBOARD) {
                                    popUpTo(ChezaRoutes.HOME)
                                }
                            }
                        )
                    }

                    composable(ChezaRoutes.LEADERBOARD) {
                        LeaderboardScreen(
                            leaderboardState = leaderboardState,
                            currentUserId = user?.uid ?: "",
                            currentNickname = effectiveNickname,
                            nicknameMessage = nicknameMessage,
                            isGuest = isGuest,
                            onAuthSuccess = onAuthSuccess,
                            onUpdateNickname = { viewModel.updatePlayerNickname(it) },
                            onDismissNicknameMessage = { viewModel.clearNicknameMessage() }
                        )
                    }

                    composable(ChezaRoutes.HISTORY) {
                        HistoryScreen(
                            matchesState = userMatchesState,
                            userDisplayName = effectiveNickname,
                            userEmail = user?.email,
                            isGuest = isGuest,
                            onAuthSuccess = onAuthSuccess,
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }
    }
}
