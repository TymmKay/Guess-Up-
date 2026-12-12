package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.GameFeedbackPlayer
import com.example.data.PlayMode
import com.example.data.UserGameSettings
import com.example.sensor.TiltGesture
import com.example.sensor.rememberTiltGestureMonitor
import com.example.ui.icons.AppIcons
import com.example.ui.theme.PitaAmber
import com.example.ui.theme.PitaAmberDeep
import com.example.ui.theme.SawaGreen
import com.example.ui.theme.SawaGreenDeep
import com.example.ui.theme.TeamColors
import com.example.viewmodel.ActiveMatchState
import com.example.viewmodel.GamePhase
import com.example.viewmodel.GestureFlash

@Composable
fun CharadesPlayScreen(
    matchState: ActiveMatchState,
    settings: UserGameSettings,
    onStartCountdown: (onTick: () -> Unit, onEnd: () -> Unit) -> Unit,
    onRecordOutcome: (Boolean) -> Unit,
    onTogglePause: () -> Unit,
    onToggleClue: () -> Unit,
    onToggleReviewItem: (Int) -> Unit,
    onEndRoundEarly: (onEnd: () -> Unit) -> Unit,
    onConfirmTurn: () -> Unit,
    onRetryLeaderboardSync: () -> Unit,
    onPlayAgain: () -> Unit,
    onExitToHome: () -> Unit,
    onOpenLeaderboard: () -> Unit
) {
    val context = LocalContext.current
    val feedbackPlayer = remember(context) { GameFeedbackPlayer(context) }
    DisposableEffect(feedbackPlayer) {
        onDispose { feedbackPlayer.release() }
    }

    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (matchState.phase == GamePhase.MATCH_FINALE) {
            onExitToHome()
        } else {
            showExitDialog = true
        }
    }

    val handleOutcome: (Boolean) -> Unit = { isCorrect ->
        if (!matchState.isPaused && (isCorrect || matchState.canPass)) {
            if (isCorrect) {
                feedbackPlayer.playCorrect(settings.soundEnabled, settings.hapticsEnabled)
            } else {
                feedbackPlayer.playPass(settings.soundEnabled, settings.hapticsEnabled)
            }
            onRecordOutcome(isCorrect)
        }
    }

    val startTurnNow: () -> Unit = {
        onStartCountdown(
            { feedbackPlayer.playTick(settings.soundEnabled) },
            { feedbackPlayer.playRoundEnd(settings.soundEnabled, settings.hapticsEnabled) }
        )
    }

    // Quiet forehead tilt gesture listener only during active play when enabled in settings or Tilt mode
    rememberTiltGestureMonitor(
        enabled = (settings.tiltEnabled || matchState.playMode == PlayMode.FOREHEAD_TILT) &&
            !showExitDialog &&
            matchState.phase == GamePhase.PLAYING &&
            !matchState.isPaused,
        sensitivity = settings.tiltSensitivity,
        onGestureTriggered = { gesture ->
            handleOutcome(gesture == TiltGesture.CORRECT)
        }
    )

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Leave Match?") },
            text = { Text("Current match progress will be lost.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onExitToHome()
                    },
                    modifier = Modifier.testTag("confirm_exit_match")
                ) {
                    Text("Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Keep Playing")
                }
            }
        )
    }

    when (matchState.phase) {
        GamePhase.IDLE,
        GamePhase.READY_HANDOFF -> ReadyHandoffView(
            matchState = matchState,
            onRequestExit = { showExitDialog = true },
            onBeginRound = startTurnNow
        )
        GamePhase.COUNTDOWN -> CountdownView(
            matchState = matchState
        )
        GamePhase.PLAYING -> ActivePlayingView(
            matchState = matchState,
            touchControlsEnabled = settings.touchControlsEnabled,
            onOutcome = handleOutcome,
            onTogglePause = onTogglePause,
            onToggleClue = onToggleClue,
            onEndRoundEarly = {
                onEndRoundEarly {
                    feedbackPlayer.playRoundEnd(settings.soundEnabled, settings.hapticsEnabled)
                }
            },
            onRequestExit = { showExitDialog = true }
        )
        GamePhase.ROUND_REVIEW -> RoundReviewView(
            matchState = matchState,
            onToggleItem = onToggleReviewItem,
            onConfirmTurn = onConfirmTurn
        )
        GamePhase.MATCH_FINALE -> MatchFinaleView(
            matchState = matchState,
            onRetrySync = onRetryLeaderboardSync,
            onPlayAgain = onPlayAgain,
            onOpenLeaderboard = onOpenLeaderboard,
            onExitToHome = onExitToHome
        )
    }
}

@Composable
private fun ReadyHandoffView(
    matchState: ActiveMatchState,
    onRequestExit: () -> Unit,
    onBeginRound: () -> Unit
) {
    val team = matchState.currentTeam
    val teamColor = TeamColors[team.colorIndex % TeamColors.size]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Round ${matchState.currentRoundNumber}/${matchState.roundsPerTeam} • ${matchState.category.title}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                IconButton(
                    onClick = onRequestExit,
                    modifier = Modifier.testTag("exit_handoff_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Exit match")
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${team.name} Is Up",
                    style = MaterialTheme.typography.displayMedium,
                    color = teamColor,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(0.75f)
                ) {
                    matchState.teams.forEachIndexed { idx, t ->
                        val color = TeamColors[t.colorIndex % TeamColors.size]
                        val isActive = idx == matchState.currentTeamIndex
                        Surface(
                            color = if (isActive) color else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = t.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isActive) Color(0xFF141517) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${t.score}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (isActive) Color(0xFF141517) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onBeginRound,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = teamColor,
                    contentColor = Color(0xFF141517)
                ),
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(60.dp)
                    .testTag("begin_round_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Go",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CountdownView(matchState: ActiveMatchState) {
    val teamColor = TeamColors[matchState.currentTeam.colorIndex % TeamColors.size]
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "countdownScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121315))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = matchState.currentTeam.name.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = teamColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${matchState.countdownValue}",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 118.sp, lineHeight = 124.sp),
                color = Color.White,
                modifier = Modifier.scale(scale)
            )
        }
    }
}

@Composable
private fun ActivePlayingView(
    matchState: ActiveMatchState,
    touchControlsEnabled: Boolean,
    onOutcome: (Boolean) -> Unit,
    onTogglePause: () -> Unit,
    onToggleClue: () -> Unit,
    onEndRoundEarly: () -> Unit,
    onRequestExit: () -> Unit
) {
    val teamColor = TeamColors[matchState.currentTeam.colorIndex % TeamColors.size]
    val targetBg = when (matchState.gestureFlash) {
        GestureFlash.CORRECT -> SawaGreen
        GestureFlash.PASS -> PitaAmber
        GestureFlash.NONE -> teamColor
    }
    val bgColor by animateColorAsState(targetValue = targetBg, label = "flashBg")
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    val formattedTime = remember(matchState.remainingSeconds) {
        val mins = matchState.remainingSeconds / 60
        val secs = matchState.remainingSeconds % 60
        if (mins > 0) String.format("%d:%02d", mins, secs) else "${secs}s"
    }
    val pulseTransition = rememberInfiniteTransition(label = "timerPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360),
            repeatMode = RepeatMode.Reverse
        ),
        label = "timerPulseScale"
    )
    val timerScale = if (matchState.remainingSeconds in 1..5 && !matchState.isPaused) pulseScale else 1f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .pointerInput(matchState.deckCursor, matchState.isPaused, matchState.canPass) {
                if (!matchState.isPaused) {
                    detectVerticalDragGestures(
                        onDragStart = { dragAccumulated = 0f },
                        onDragEnd = { dragAccumulated = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragAccumulated += dragAmount
                            if (dragAccumulated > 95f) {
                                dragAccumulated = 0f
                                onOutcome(true)
                            } else if (dragAccumulated < -95f && matchState.canPass) {
                                dragAccumulated = 0f
                                onOutcome(false)
                            }
                        }
                    )
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Clean Top Landscape HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF1B1C1E),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${matchState.currentTeam.name} • ${matchState.turnScore}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    color = if (matchState.remainingSeconds <= 10) Color(0xFFB91C1C) else Color(0xFF1B1C1E),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.scale(timerScale)
                ) {
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }

                Row {
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier.testTag("pause_round_button")
                    ) {
                        Icon(
                            imageVector = if (matchState.isPaused) Icons.Rounded.PlayArrow else AppIcons.Pause,
                            contentDescription = if (matchState.isPaused) "Resume" else "Pause",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onEndRoundEarly,
                        modifier = Modifier.testTag("finish_round_early_button")
                    ) {
                        Icon(
                            imageVector = AppIcons.SkipNext,
                            contentDescription = "Finish round",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onRequestExit,
                        modifier = Modifier.testTag("exit_playing_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Quit",
                            tint = Color.White
                        )
                    }
                }
            }

            // Landscape Stage: Pass Button + Huge Word Card + Correct Button
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (touchControlsEnabled) {
                    val passButtonLabel = when (val left = matchState.passesRemaining) {
                        null -> stringResource(R.string.gesture_pass)
                        0 -> "NO PASSES"
                        else -> "${stringResource(R.string.gesture_pass)}\n($left left)"
                    }
                    Button(
                        onClick = { onOutcome(false) },
                        enabled = !matchState.isPaused && matchState.canPass,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PitaAmberDeep,
                            disabledContainerColor = PitaAmberDeep.copy(alpha = 0.35f)
                        ),
                        contentPadding = PaddingValues(8.dp),
                        modifier = Modifier
                            .width(114.dp)
                            .fillMaxHeight()
                            .testTag("pita_pass_button")
                    ) {
                        Text(
                            text = passButtonLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1C1E)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (matchState.isPaused) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Paused",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = onTogglePause,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = teamColor,
                                        contentColor = Color(0xFF141517)
                                    )
                                ) {
                                    Text("Resume", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            when (matchState.gestureFlash) {
                                GestureFlash.CORRECT -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SawaGreen,
                                            modifier = Modifier.size(56.dp)
                                        )
                                        Text(
                                            text = "+1",
                                            style = MaterialTheme.typography.displayLarge,
                                            color = SawaGreen
                                        )
                                    }
                                }
                                GestureFlash.PASS -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.FastForward,
                                            contentDescription = null,
                                            tint = PitaAmber,
                                            modifier = Modifier.size(56.dp)
                                        )
                                        Text(
                                            text = "PASS",
                                            style = MaterialTheme.typography.displayMedium,
                                            color = PitaAmber
                                        )
                                    }
                                }
                                GestureFlash.NONE -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Surface(
                                            color = Color(0xFF282A2F),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = matchState.playMode.cardBanner,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PitaAmber,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = matchState.currentCard?.word ?: "Ready",
                                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 50.sp, lineHeight = 56.sp),
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.testTag("active_charades_word")
                                        )

                                        if (matchState.showCardClue && !matchState.currentCard?.quickClue.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Surface(
                                                color = Color(0xFF292B30),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(
                                                    text = matchState.currentCard?.quickClue ?: "",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = Color(0xFFE5E7EB),
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                                )
                                            }
                                        }

                                        if (!matchState.currentCard?.quickClue.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            TextButton(onClick = onToggleClue) {
                                                Icon(
                                                    imageVector = AppIcons.Lightbulb,
                                                    contentDescription = null,
                                                    tint = PitaAmber,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (matchState.showCardClue) "Hide Clue" else "Clue",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = PitaAmber
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (touchControlsEnabled) {
                    Button(
                        onClick = { onOutcome(true) },
                        enabled = !matchState.isPaused,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SawaGreenDeep),
                        contentPadding = PaddingValues(8.dp),
                        modifier = Modifier
                            .width(114.dp)
                            .fillMaxHeight()
                            .testTag("sawa_correct_button")
                    ) {
                        Text(
                            text = "GOT IT!",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundReviewView(
    matchState: ActiveMatchState,
    onToggleItem: (Int) -> Unit,
    onConfirmTurn: () -> Unit
) {
    val team = matchState.currentTeam
    val teamColor = TeamColors[team.colorIndex % TeamColors.size]
    val isLastTurn = (matchState.currentTeamIndex + 1 >= matchState.teams.size) &&
        (matchState.currentRoundNumber >= matchState.roundsPerTeam)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        val isLandscape = maxWidth > maxHeight || maxWidth >= 560.dp

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.85f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = teamColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(team.name, style = MaterialTheme.typography.titleLarge, color = Color(0xFF141517), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("+${matchState.turnScore}", style = MaterialTheme.typography.displayLarge, color = Color(0xFF141517))
                            Text(
                                text = if (matchState.passPenaltyEnabled) {
                                    "${matchState.turnCorrectCount} Correct • ${matchState.turnPassCount} Passed (-1 each)"
                                } else {
                                    "${matchState.turnCorrectCount} Correct • ${matchState.turnPassCount} Passed"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF141517).copy(alpha = 0.85f)
                            )
                        }
                    }

                    Text(
                        text = "Tap any word to flip its score.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = onConfirmTurn,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("confirm_round_button")
                    ) {
                        Text(
                            text = if (isLastTurn) "Match Results" else "Next Team",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Box(modifier = Modifier.weight(1.15f).fillMaxHeight()) {
                    if (matchState.currentTurnResults.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No words scored.", style = MaterialTheme.typography.bodyLarge)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(matchState.currentTurnResults) { index, item ->
                                ReviewCardItem(
                                    index = index,
                                    item = item,
                                    passPenaltyEnabled = matchState.passPenaltyEnabled,
                                    onToggle = { onToggleItem(index) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Text("${team.name}: +${matchState.turnScore}", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(matchState.currentTurnResults) { index, item ->
                        ReviewCardItem(
                            index = index,
                            item = item,
                            passPenaltyEnabled = matchState.passPenaltyEnabled,
                            onToggle = { onToggleItem(index) }
                        )
                    }
                }
                Button(
                    onClick = onConfirmTurn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("confirm_round_button")
                ) {
                    Text(if (isLastTurn) "Match Results" else "Next Team")
                }
            }
        }
    }
}

@Composable
private fun ReviewCardItem(
    index: Int,
    item: com.example.viewmodel.PlayedCardResult,
    passPenaltyEnabled: Boolean,
    onToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isCorrect) SawaGreen.copy(alpha = 0.12f) else PitaAmber.copy(alpha = 0.10f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .testTag("review_item_$index")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (item.isCorrect) Icons.Rounded.CheckCircle else AppIcons.FastForward,
                contentDescription = if (item.isCorrect) "Correct" else "Pass",
                tint = if (item.isCorrect) SawaGreen else PitaAmber
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(item.card.word, style = MaterialTheme.typography.titleMedium)
                if (item.card.quickClue.isNotBlank()) {
                    Text(item.card.quickClue, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                text = when {
                    item.isCorrect -> "+1"
                    passPenaltyEnabled -> "-1"
                    else -> "0"
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (item.isCorrect) SawaGreen else PitaAmber
            )
        }
    }
}

@Composable
private fun MatchFinaleView(
    matchState: ActiveMatchState,
    onRetrySync: () -> Unit,
    onPlayAgain: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onExitToHome: () -> Unit
) {
    val context = LocalContext.current
    val rankedTeams = remember(matchState.teams) {
        matchState.teams.sortedByDescending { it.score }
    }
    val winner = rankedTeams.first()
    val winnerColor = TeamColors[winner.colorIndex % TeamColors.size]

    val shareResults: () -> Unit = {
        val standingsText = rankedTeams.mapIndexed { idx, team ->
            "${idx + 1}. ${team.name}: ${team.score} pts (${team.correctTotal} correct)"
        }.joinToString("\n")
        val shareBody = "GuessUp! Party Game — ${matchState.category.title}\n" +
            "Winner: ${winner.name} (${winner.score} pts)\n\n$standingsText"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "GuessUp! Match Results")
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Match Results"))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = winnerColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = AppIcons.EmojiEvents,
                            contentDescription = "Winner",
                            tint = Color(0xFF141517),
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Winner: ${winner.name}", style = MaterialTheme.typography.headlineLarge, color = Color(0xFF141517), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                        Text("${winner.score} Points", style = MaterialTheme.typography.titleLarge, color = Color(0xFF141517).copy(alpha = 0.85f))
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when {
                            matchState.isGuestMatch -> {
                                Text(
                                    text = "Guest match — sign in on Leaderboard to sync global scores.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            matchState.isSubmittingMatch -> {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("Saving score...", style = MaterialTheme.typography.bodyMedium)
                            }
                            matchState.matchSavedToLeaderboard -> {
                                Icon(AppIcons.CloudDone, contentDescription = null, tint = SawaGreen)
                                Text("Saved to Global Leaderboard!", style = MaterialTheme.typography.bodyMedium, color = SawaGreen)
                            }
                            else -> {
                                Text(matchState.submitErrorMessage ?: "Score not synced", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                TextButton(onClick = onRetrySync) { Text("Retry") }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = shareResults,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("share_results_button")
                        ) {
                            Icon(AppIcons.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share")
                        }
                        Button(
                            onClick = onPlayAgain,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play Again")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        TextButton(
                            onClick = onOpenLeaderboard,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Leaderboard")
                        }
                        TextButton(
                            onClick = onExitToHome,
                            modifier = Modifier.weight(1f).testTag("finale_home_button")
                        ) {
                            Text("Switch Deck")
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1B1C1E))
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_app_icon_guessup),
                                contentDescription = "GuessUp!",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text("Final Standings", style = MaterialTheme.typography.titleLarge)
                            Text(matchState.category.title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(rankedTeams) { idx, team ->
                            val color = TeamColors[team.colorIndex % TeamColors.size]
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("#${idx + 1}", style = MaterialTheme.typography.titleMedium, color = color)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(team.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    Text("${team.score} pts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
