package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KenyanCategory
import com.example.data.KenyanDecks
import com.example.data.PlayMode
import com.example.data.UserGameSettings
import com.example.ui.icons.AppIcons
import com.example.viewmodel.TeamState

@Composable
fun HomeScreen(
    categories: List<KenyanCategory>,
    selectedCategoryId: String,
    teams: List<TeamState>,
    settings: UserGameSettings,
    onSelectCategory: (String) -> Unit,
    onSelectPlayMode: (PlayMode) -> Unit,
    onAdjustRoundSeconds: (Int) -> Unit,
    onSetTeamCount: (Int) -> Unit,
    onOpenSetup: () -> Unit,
    onQuickStartMatch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId } ?: categories.first()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        val isLandscape = maxWidth > maxHeight || maxWidth >= 560.dp

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // LEFT PANE: Mode Chips + Read-Only Decks Grid
                Column(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Decks",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${KenyanDecks.totalUniqueWords} Words",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlayMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.playMode == mode,
                                onClick = { onSelectPlayMode(mode) },
                                label = {
                                    Text(
                                        text = mode.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_mode_${mode.name.lowercase()}")
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(
                            items = categories,
                            key = { it.id },
                            span = { category ->
                                if (category.id == KenyanDecks.partyMixCategory.id) GridItemSpan(2) else GridItemSpan(1)
                            }
                        ) { category ->
                            DeckCardItem(
                                category = category,
                                isSelected = category.id == selectedCategory.id,
                                onSelect = { onSelectCategory(category.id) },
                                onQuickPlay = {
                                    onSelectCategory(category.id)
                                    onQuickStartMatch(category.id)
                                }
                            )
                        }
                    }
                }

                // RIGHT PANE: Clean Direct-to-Game Card
                QuickLaunchCard(
                    selectedCategory = selectedCategory,
                    teamsCount = teams.size,
                    settings = settings,
                    onAdjustRoundSeconds = onAdjustRoundSeconds,
                    onSetTeamCount = onSetTeamCount,
                    onOpenSetup = onOpenSetup,
                    onPlayNow = { onQuickStartMatch(selectedCategory.id) },
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    QuickLaunchCard(
                        selectedCategory = selectedCategory,
                        teamsCount = teams.size,
                        settings = settings,
                        onAdjustRoundSeconds = onAdjustRoundSeconds,
                        onSetTeamCount = onSetTeamCount,
                        onOpenSetup = onOpenSetup,
                        onPlayNow = { onQuickStartMatch(selectedCategory.id) }
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Decks",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${KenyanDecks.totalUniqueWords} Words",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlayMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.playMode == mode,
                                onClick = { onSelectPlayMode(mode) },
                                label = {
                                    Text(
                                        text = mode.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_mode_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
                items(categories, key = { it.id }) { category ->
                    DeckCardItem(
                        category = category,
                        isSelected = category.id == selectedCategory.id,
                        onSelect = { onSelectCategory(category.id) },
                        onQuickPlay = {
                            onSelectCategory(category.id)
                            onQuickStartMatch(category.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickLaunchCard(
    selectedCategory: KenyanCategory,
    teamsCount: Int,
    settings: UserGameSettings,
    onAdjustRoundSeconds: (Int) -> Unit,
    onSetTeamCount: (Int) -> Unit,
    onOpenSetup: () -> Unit,
    onPlayNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(selectedCategory.accentHex)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.24f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1B1C1E))
                            .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_guessup),
                            contentDescription = "GuessUp! emblem",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = accent.copy(alpha = 0.20f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = selectedCategory.badgeTag,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = selectedCategory.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${selectedCategory.cards.size} words • ${settings.playMode.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Quick Inline Steppers: Round Seconds + Team Count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onAdjustRoundSeconds((settings.roundSeconds - 15).coerceAtLeast(10)) },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("quick_timer_minus")
                            ) {
                                Icon(AppIcons.Remove, contentDescription = "Less time", modifier = Modifier.size(16.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(AppIcons.Timer, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${settings.roundSeconds}s", style = MaterialTheme.typography.titleMedium)
                            }
                            IconButton(
                                onClick = { onAdjustRoundSeconds((settings.roundSeconds + 15).coerceAtMost(300)) },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("quick_timer_plus")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "More time", modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onSetTeamCount((teamsCount - 1).coerceAtLeast(1)) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(AppIcons.Remove, contentDescription = "Fewer teams", modifier = Modifier.size(16.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(AppIcons.Groups, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("$teamsCount", style = MaterialTheme.typography.titleMedium)
                            }
                            IconButton(
                                onClick = { onSetTeamCount((teamsCount + 1).coerceAtMost(6)) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "More teams", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onOpenSetup,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("setup_teams_timer_button")
                ) {
                    Icon(AppIcons.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Game Setup", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Button(
                    onClick = onPlayNow,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF141517)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_game_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Play Now", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DeckCardItem(
    category: KenyanCategory,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onQuickPlay: () -> Unit
) {
    val accent = Color(category.accentHex)
    val borderColor = if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val borderWidth = if (isSelected) 2.5.dp else 1.dp
    val samples = remember(category.id, category.cards) {
        category.cards.take(3).joinToString(" • ") { it.word }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) accent.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(borderWidth, borderColor, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
            .testTag("category_card_${category.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = category.badgeTag,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                IconButton(
                    onClick = onQuickPlay,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play ${category.title}",
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = category.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = samples,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${category.cards.size} words",
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}
