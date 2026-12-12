package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.KenyanCategory
import com.example.data.PlayMode
import com.example.data.TiltSensitivity
import com.example.data.UserGameSettings
import com.example.ui.icons.AppIcons
import com.example.ui.theme.TeamColors
import com.example.viewmodel.TeamState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchSetupScreen(
    category: KenyanCategory,
    teams: List<TeamState>,
    settings: UserGameSettings,
    onBack: () -> Unit,
    onSetPlayMode: (PlayMode) -> Unit,
    onSetTeamCount: (Int) -> Unit,
    onUpdateTeamName: (Int, String) -> Unit,
    onSetRoundSeconds: (Int) -> Unit,
    onSetRoundsPerTeam: (Int) -> Unit,
    onSetTiltEnabled: (Boolean) -> Unit,
    onSetTiltSensitivity: (TiltSensitivity) -> Unit,
    onSetShowCluesByDefault: (Boolean) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetTouchControlsEnabled: (Boolean) -> Unit,
    onSetPassPenaltyEnabled: (Boolean) -> Unit,
    onSetMaxPassesPerTurn: (Int) -> Unit,
    onStartMatch: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Game Setup", style = MaterialTheme.typography.titleLarge)
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = category.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("setup_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            val isLandscape = maxWidth > maxHeight || maxWidth >= 560.dp

            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Left Column: Style + Timer + Controls
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PlayStyleCard(settings = settings, onSetPlayMode = onSetPlayMode)
                        TimerConfigCard(settings = settings, onSetRoundSeconds = onSetRoundSeconds)
                        ControlsCard(
                            settings = settings,
                            onSetTiltEnabled = onSetTiltEnabled,
                            onSetTiltSensitivity = onSetTiltSensitivity,
                            onSetTouchControlsEnabled = onSetTouchControlsEnabled,
                            onSetShowCluesByDefault = onSetShowCluesByDefault,
                            onSetSoundEnabled = onSetSoundEnabled,
                            onSetHapticsEnabled = onSetHapticsEnabled,
                            onSetPassPenaltyEnabled = onSetPassPenaltyEnabled,
                            onSetMaxPassesPerTurn = onSetMaxPassesPerTurn
                        )
                    }

                    // Right Column: Teams + Rounds + Start CTA
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TeamsConfigCard(
                                teams = teams,
                                roundsPerTeam = settings.roundsPerTeam,
                                onSetTeamCount = onSetTeamCount,
                                onSetRoundsPerTeam = onSetRoundsPerTeam,
                                onUpdateTeamName = onUpdateTeamName
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = onStartMatch,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("launch_match_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Play Now (${settings.roundSeconds}s)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PlayStyleCard(settings = settings, onSetPlayMode = onSetPlayMode)
                    TimerConfigCard(settings = settings, onSetRoundSeconds = onSetRoundSeconds)
                    TeamsConfigCard(
                        teams = teams,
                        roundsPerTeam = settings.roundsPerTeam,
                        onSetTeamCount = onSetTeamCount,
                        onSetRoundsPerTeam = onSetRoundsPerTeam,
                        onUpdateTeamName = onUpdateTeamName
                    )
                    ControlsCard(
                        settings = settings,
                        onSetTiltEnabled = onSetTiltEnabled,
                        onSetTiltSensitivity = onSetTiltSensitivity,
                        onSetTouchControlsEnabled = onSetTouchControlsEnabled,
                        onSetShowCluesByDefault = onSetShowCluesByDefault,
                        onSetSoundEnabled = onSetSoundEnabled,
                        onSetHapticsEnabled = onSetHapticsEnabled,
                        onSetPassPenaltyEnabled = onSetPassPenaltyEnabled,
                        onSetMaxPassesPerTurn = onSetMaxPassesPerTurn
                    )
                    Button(
                        onClick = onStartMatch,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("launch_match_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Now (${settings.roundSeconds}s)")
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayStyleCard(
    settings: UserGameSettings,
    onSetPlayMode: (PlayMode) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Mode", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PlayMode.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.playMode == mode,
                        onClick = { onSetPlayMode(mode) },
                        label = { Text(mode.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setup_mode_${mode.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
private fun TimerConfigCard(
    settings: UserGameSettings,
    onSetRoundSeconds: (Int) -> Unit
) {
    val timerPresets = listOf(30, 60, 90, 120, 180)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Round Time", style = MaterialTheme.typography.titleMedium)
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${settings.roundSeconds}s",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Slider(
                value = settings.roundSeconds.toFloat(),
                onValueChange = { raw ->
                    val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(10, 300)
                    onSetRoundSeconds(snapped)
                },
                valueRange = 10f..300f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("round_timer_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                timerPresets.forEach { preset ->
                    FilterChip(
                        selected = settings.roundSeconds == preset,
                        onClick = { onSetRoundSeconds(preset) },
                        label = { Text("${preset}s", maxLines = 1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("timer_preset_$preset")
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamsConfigCard(
    teams: List<TeamState>,
    roundsPerTeam: Int,
    onSetTeamCount: (Int) -> Unit,
    onSetRoundsPerTeam: (Int) -> Unit,
    onUpdateTeamName: (Int, String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Teams & Rounds", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onSetTeamCount((teams.size - 1).coerceAtLeast(1)) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(AppIcons.Remove, contentDescription = "Fewer teams", modifier = Modifier.size(18.dp))
                    }
                    Text("${teams.size} Teams", style = MaterialTheme.typography.labelLarge)
                    IconButton(
                        onClick = { onSetTeamCount((teams.size + 1).coerceAtMost(6)) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "More teams", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..5).forEach { rounds ->
                    FilterChip(
                        selected = roundsPerTeam == rounds,
                        onClick = { onSetRoundsPerTeam(rounds) },
                        label = { Text("${rounds}R", maxLines = 1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("rounds_per_team_$rounds")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                teams.forEachIndexed { index, team ->
                    val badgeColor = TeamColors[team.colorIndex % TeamColors.size]
                    OutlinedTextField(
                        value = team.name,
                        onValueChange = { onUpdateTeamName(index, it) },
                        singleLine = true,
                        label = { Text("Team ${index + 1}") },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("team_name_input_$index")
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlsCard(
    settings: UserGameSettings,
    onSetTiltEnabled: (Boolean) -> Unit,
    onSetTiltSensitivity: (TiltSensitivity) -> Unit,
    onSetTouchControlsEnabled: (Boolean) -> Unit,
    onSetShowCluesByDefault: (Boolean) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetPassPenaltyEnabled: (Boolean) -> Unit,
    onSetMaxPassesPerTurn: (Int) -> Unit
) {
    val passLimits = listOf(0 to "Unlimited", 3 to "3 Max", 5 to "5 Max")
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Controls & Rules", style = MaterialTheme.typography.titleMedium)
            ToggleSettingRow(
                icon = AppIcons.ScreenRotation,
                title = "Forehead Tilt",
                checked = settings.tiltEnabled,
                onCheckedChange = onSetTiltEnabled,
                tag = "toggle_tilt"
            )
            if (settings.tiltEnabled || settings.playMode == PlayMode.FOREHEAD_TILT) {
                Text(
                    text = "Tilt Sensitivity",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TiltSensitivity.entries.forEach { level ->
                        FilterChip(
                            selected = settings.tiltSensitivity == level,
                            onClick = { onSetTiltSensitivity(level) },
                            label = { Text(level.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tilt_sensitivity_${level.name.lowercase()}")
                        )
                    }
                }
            }
            ToggleSettingRow(
                icon = AppIcons.TouchApp,
                title = "Side Tap Buttons",
                checked = settings.touchControlsEnabled,
                onCheckedChange = onSetTouchControlsEnabled,
                tag = "toggle_touch_assist"
            )
            ToggleSettingRow(
                icon = AppIcons.Lightbulb,
                title = "Show Word Clues",
                checked = settings.showCluesByDefault,
                onCheckedChange = onSetShowCluesByDefault,
                tag = "toggle_clues"
            )
            ToggleSettingRow(
                icon = AppIcons.Remove,
                title = "Pass Penalty (-1 pt)",
                checked = settings.passPenaltyEnabled,
                onCheckedChange = onSetPassPenaltyEnabled,
                tag = "toggle_pass_penalty"
            )
            Text(
                text = "Passes Per Turn",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                passLimits.forEach { (limit, label) ->
                    FilterChip(
                        selected = settings.maxPassesPerTurn == limit,
                        onClick = { onSetMaxPassesPerTurn(limit) },
                        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("max_passes_$limit")
                    )
                }
            }
            ToggleSettingRow(
                icon = AppIcons.VolumeUp,
                title = "Sound",
                checked = settings.soundEnabled,
                onCheckedChange = onSetSoundEnabled,
                tag = "toggle_sound"
            )
            ToggleSettingRow(
                icon = AppIcons.Vibration,
                title = "Vibration",
                checked = settings.hapticsEnabled,
                onCheckedChange = onSetHapticsEnabled,
                tag = "toggle_haptics"
            )
        }
    }
}

@Composable
private fun ToggleSettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
