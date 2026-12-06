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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.PlayMode
import com.example.data.UserGameSettings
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
    onOpenDeckEditor: (String) -> Unit,
    onCreateDeck: (title: String, subtitle: String, accentHex: Long) -> Unit,
    onOpenSetup: () -> Unit,
    onQuickStartMatch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId } ?: categories.first()
    var showCreateDeckDialog by remember { mutableStateOf(false) }

    if (showCreateDeckDialog) {
        var deckTitle by remember { mutableStateOf("") }
        var deckSub by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDeckDialog = false },
            title = { Text("New Custom Deck") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = deckTitle,
                        onValueChange = { deckTitle = it.take(32) },
                        label = { Text("Deck Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = deckSub,
                        onValueChange = { deckSub = it.take(40) },
                        label = { Text("Topic (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCreateDeckDialog = false
                        onCreateDeck(
                            deckTitle.ifBlank { "My Deck" },
                            deckSub.ifBlank { "Custom Words" },
                            0xFF0F5E42L
                        )
                    }
                ) {
                    Text("Create & Edit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDeckDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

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
                // LEFT PANE: Mode Chips + Decks Grid + Create Button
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
                        OutlinedButton(
                            onClick = { showCreateDeckDialog = true },
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("create_deck_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Deck", style = MaterialTheme.typography.labelLarge)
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
                        items(categories, key = { it.id }) { category ->
                            DeckCardItem(
                                category = category,
                                isSelected = category.id == selectedCategory.id,
                                onSelect = { onSelectCategory(category.id) },
                                onEdit = {
                                    onSelectCategory(category.id)
                                    onOpenDeckEditor(category.id)
                                },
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
                    onEditDeck = { onOpenDeckEditor(selectedCategory.id) },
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
                        onEditDeck = { onOpenDeckEditor(selectedCategory.id) },
                        onOpenSetup = onOpenSetup,
                        onPlayNow = { onQuickStartMatch(selectedCategory.id) }
                    )
                }
                items(categories, key = { it.id }) { category ->
                    DeckCardItem(
                        category = category,
                        isSelected = category.id == selectedCategory.id,
                        onSelect = { onSelectCategory(category.id) },
                        onEdit = {
                            onSelectCategory(category.id)
                            onOpenDeckEditor(category.id)
                        },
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
    onEditDeck: () -> Unit,
    onOpenSetup: () -> Unit,
    onPlayNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(selectedCategory.accentHex)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_kenya_hero_banner),
                    contentDescription = "Deck backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.10f),
                                    Color.Black.copy(alpha = 0.78f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = selectedCategory.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${selectedCategory.cards.size} words • ${settings.playMode.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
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
                                Icon(Icons.Rounded.Remove, contentDescription = "Less time", modifier = Modifier.size(16.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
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
                                Icon(Icons.Rounded.Remove, contentDescription = "Fewer teams", modifier = Modifier.size(16.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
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

                // Edit Deck & Game Setup buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onEditDeck,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("edit_deck_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit Words", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = onOpenSetup,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("setup_teams_timer_button")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Setup", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Button(
                    onClick = onPlayNow,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_game_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Play Now", style = MaterialTheme.typography.titleLarge, color = Color.White)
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
    onEdit: () -> Unit,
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

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit ${category.title}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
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
