package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CharadesCard
import com.example.data.KenyanCategory

private val DeckColorPalette = listOf(
    0xFF0F5E42L,
    0xFFC8432BL,
    0xFF0E7490L,
    0xFF2563EBL,
    0xFFD98E00L,
    0xFF7C3AEDL
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckEditorScreen(
    category: KenyanCategory,
    onBack: () -> Unit,
    onUpdateDeckMeta: (title: String, subtitle: String, accentHex: Long) -> Unit,
    onAddCard: (word: String, clue: String) -> Unit,
    onUpdateCard: (index: Int, word: String, clue: String) -> Unit,
    onDeleteCard: (index: Int) -> Unit,
    onDeleteCustomDeck: () -> Unit,
    onResetBuiltInDeck: () -> Unit,
    onPlayDeck: () -> Unit
) {
    var titleInput by remember(category.id) { mutableStateOf(category.title) }
    var subtitleInput by remember(category.id) { mutableStateOf(category.subtitle) }
    var selectedColor by remember(category.id) { mutableLongStateOf(category.accentHex) }

    LaunchedEffect(category.title, category.subtitle, category.accentHex) {
        titleInput = category.title
        subtitleInput = category.subtitle
        selectedColor = category.accentHex
    }

    var newWord by remember { mutableStateOf("") }
    var newClue by remember { mutableStateOf("") }
    var editingCardPair by remember { mutableStateOf<Pair<Int, CharadesCard>?>(null) }

    if (editingCardPair != null) {
        val (idx, card) = editingCardPair!!
        var editWord by remember(idx, card) { mutableStateOf(card.word) }
        var editClue by remember(idx, card) { mutableStateOf(card.quickClue) }
        AlertDialog(
            onDismissRequest = { editingCardPair = null },
            title = { Text("Edit Word") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editWord,
                        onValueChange = { editWord = it.take(40) },
                        label = { Text("Word") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editClue,
                        onValueChange = { editClue = it.take(80) },
                        label = { Text("Clue (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editWord.isNotBlank()) {
                            onUpdateCard(idx, editWord, editClue)
                            editingCardPair = null
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCardPair = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    val accentColor = Color(selectedColor)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Edit Deck", style = MaterialTheme.typography.titleLarge)
                        Surface(
                            color = accentColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${category.cards.size} words",
                                style = MaterialTheme.typography.labelMedium,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("deck_editor_back")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (category.isCustom) {
                        IconButton(onClick = onDeleteCustomDeck) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete deck")
                        }
                    } else {
                        IconButton(onClick = onResetBuiltInDeck) {
                            Icon(Icons.Rounded.Restore, contentDescription = "Reset default words")
                        }
                    }
                    Button(
                        onClick = {
                            onUpdateDeckMeta(titleInput, subtitleInput, selectedColor)
                            onPlayDeck()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Play")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left Column: Deck Details + Add Word
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Deck Details", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = {
                                titleInput = it.take(32)
                                onUpdateDeckMeta(titleInput, subtitleInput, selectedColor)
                            },
                            label = { Text("Deck Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_deck_title")
                        )
                        OutlinedTextField(
                            value = subtitleInput,
                            onValueChange = {
                                subtitleInput = it.take(40)
                                onUpdateDeckMeta(titleInput, subtitleInput, selectedColor)
                            },
                            label = { Text("Subtitle") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Color:", style = MaterialTheme.typography.labelMedium)
                            DeckColorPalette.forEach { hex ->
                                val isChosen = hex == selectedColor
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .then(
                                            if (isChosen) {
                                                Modifier.border(2.5.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable {
                                            selectedColor = hex
                                            onUpdateDeckMeta(titleInput, subtitleInput, hex)
                                        }
                                )
                            }
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Add Word", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = newWord,
                            onValueChange = { newWord = it.take(40) },
                            label = { Text("Word") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_add_word_input")
                        )
                        OutlinedTextField(
                            value = newClue,
                            onValueChange = { newClue = it.take(80) },
                            label = { Text("Quick clue (optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (newWord.isNotBlank()) {
                                    onAddCard(newWord, newClue)
                                    newWord = ""
                                    newClue = ""
                                }
                            },
                            enabled = newWord.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("editor_add_word_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add to Deck")
                        }
                    }
                }
            }

            // Right Column: Editable Words List
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Words (${category.cards.size})", style = MaterialTheme.typography.titleMedium)
                        if (!category.isCustom) {
                            OutlinedButton(
                                onClick = onResetBuiltInDeck,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Reset", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(category.cards) { index, card ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { editingCardPair = index to card }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = card.word,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (card.quickClue.isNotBlank()) {
                                            Text(
                                                text = card.quickClue,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { editingCardPair = index to card },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Edit,
                                            contentDescription = "Edit ${card.word}",
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    if (category.cards.size > 1) {
                                        IconButton(
                                            onClick = { onDeleteCard(index) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Delete,
                                                contentDescription = "Delete ${card.word}",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
