package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.deckEditorDataStore: DataStore<Preferences> by preferencesDataStore(name = "guessup_decks_store")

class DeckRepository(private val context: Context) {
    private object Keys {
        val DECK_OVERRIDES_JSON = stringPreferencesKey("deck_overrides_json")
        val CUSTOM_DECKS_JSON = stringPreferencesKey("custom_decks_json")
    }

    val categoriesFlow: Flow<List<KenyanCategory>> = context.deckEditorDataStore.data.map { prefs ->
        val overrides = parseDecksJson(prefs[Keys.DECK_OVERRIDES_JSON], isCustom = false)
            .associateBy { it.id }
        val builtInMerged = KenyanDecks.categories.map { base ->
            overrides[base.id] ?: base
        }
        val customDecks = parseDecksJson(prefs[Keys.CUSTOM_DECKS_JSON], isCustom = true)
        customDecks + builtInMerged
    }

    suspend fun createCustomDeck(
        title: String,
        subtitle: String,
        accentHex: Long,
        initialCards: List<CharadesCard> = emptyList()
    ): String {
        val cleanTitle = title.trim().ifBlank { "Custom Deck" }.take(32)
        val cleanSub = subtitle.trim().ifBlank { "Custom Words" }.take(40)
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        val cards = initialCards.ifEmpty {
            listOf(
                CharadesCard("Sample Word", "Edit or add more words")
            )
        }
        val newDeck = KenyanCategory(
            id = id,
            title = cleanTitle,
            subtitle = cleanSub,
            description = cleanSub,
            badgeTag = "Custom",
            accentHex = accentHex,
            cards = cards,
            isCustom = true
        )
        context.deckEditorDataStore.edit { prefs ->
            val currentCustom = parseDecksJson(prefs[Keys.CUSTOM_DECKS_JSON], isCustom = true).toMutableList()
            currentCustom.add(0, newDeck)
            prefs[Keys.CUSTOM_DECKS_JSON] = encodeDecksJson(currentCustom)
        }
        return id
    }

    suspend fun updateDeckMeta(
        deckId: String,
        title: String,
        subtitle: String,
        accentHex: Long
    ) {
        val cleanTitle = title.trim().ifBlank { return }.take(32)
        val cleanSub = subtitle.trim().take(40)
        mutateDeck(deckId) { deck ->
            deck.copy(
                title = cleanTitle,
                subtitle = cleanSub.ifBlank { deck.subtitle },
                description = cleanSub.ifBlank { deck.description },
                accentHex = accentHex
            )
        }
    }

    suspend fun addCard(deckId: String, word: String, quickClue: String) {
        val cleanWord = word.trim().take(40)
        if (cleanWord.isBlank()) return
        val cleanClue = quickClue.trim().take(80)
        mutateDeck(deckId) { deck ->
            deck.copy(cards = listOf(CharadesCard(cleanWord, cleanClue)) + deck.cards)
        }
    }

    suspend fun updateCard(deckId: String, index: Int, word: String, quickClue: String) {
        val cleanWord = word.trim().take(40)
        if (cleanWord.isBlank()) return
        val cleanClue = quickClue.trim().take(80)
        mutateDeck(deckId) { deck ->
            if (index !in deck.cards.indices) return@mutateDeck deck
            val updated = deck.cards.mapIndexed { idx, card ->
                if (idx == index) CharadesCard(cleanWord, cleanClue) else card
            }
            deck.copy(cards = updated)
        }
    }

    suspend fun deleteCard(deckId: String, index: Int) {
        mutateDeck(deckId) { deck ->
            if (deck.cards.size <= 1 || index !in deck.cards.indices) return@mutateDeck deck
            deck.copy(cards = deck.cards.filterIndexed { idx, _ -> idx != index })
        }
    }

    suspend fun deleteCustomDeck(deckId: String) {
        context.deckEditorDataStore.edit { prefs ->
            val currentCustom = parseDecksJson(prefs[Keys.CUSTOM_DECKS_JSON], isCustom = true)
            val filtered = currentCustom.filterNot { it.id == deckId }
            prefs[Keys.CUSTOM_DECKS_JSON] = encodeDecksJson(filtered)
        }
    }

    suspend fun resetBuiltInDeck(deckId: String) {
        context.deckEditorDataStore.edit { prefs ->
            val currentOverrides = parseDecksJson(prefs[Keys.DECK_OVERRIDES_JSON], isCustom = false)
            val filtered = currentOverrides.filterNot { it.id == deckId }
            prefs[Keys.DECK_OVERRIDES_JSON] = encodeDecksJson(filtered)
        }
    }

    private suspend fun mutateDeck(
        deckId: String,
        transform: (KenyanCategory) -> KenyanCategory
    ) {
        context.deckEditorDataStore.edit { prefs ->
            val customDecks = parseDecksJson(prefs[Keys.CUSTOM_DECKS_JSON], isCustom = true).toMutableList()
            val customIdx = customDecks.indexOfFirst { it.id == deckId }
            if (customIdx >= 0) {
                customDecks[customIdx] = transform(customDecks[customIdx])
                prefs[Keys.CUSTOM_DECKS_JSON] = encodeDecksJson(customDecks)
                return@edit
            }

            val base = KenyanDecks.categories.firstOrNull { it.id == deckId } ?: return@edit
            val overrides = parseDecksJson(prefs[Keys.DECK_OVERRIDES_JSON], isCustom = false).toMutableList()
            val overrideIdx = overrides.indexOfFirst { it.id == deckId }
            val current = if (overrideIdx >= 0) overrides[overrideIdx] else base
            val updated = transform(current)
            if (overrideIdx >= 0) {
                overrides[overrideIdx] = updated
            } else {
                overrides.add(updated)
            }
            prefs[Keys.DECK_OVERRIDES_JSON] = encodeDecksJson(overrides)
        }
    }

    private fun parseDecksJson(raw: String?, isCustom: Boolean): List<KenyanCategory> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val cardsArr = obj.optJSONArray("cards") ?: JSONArray()
                    val cards = buildList {
                        for (j in 0 until cardsArr.length()) {
                            val cObj = cardsArr.getJSONObject(j)
                            val word = cObj.optString("word").trim()
                            if (word.isNotEmpty()) {
                                add(CharadesCard(word, cObj.optString("quickClue").trim()))
                            }
                        }
                    }
                    if (cards.isNotEmpty()) {
                        add(
                            KenyanCategory(
                                id = obj.getString("id"),
                                title = obj.getString("title"),
                                subtitle = obj.optString("subtitle"),
                                description = obj.optString("description"),
                                badgeTag = obj.optString("badgeTag", if (isCustom) "Custom" else "Deck"),
                                accentHex = obj.optLong("accentHex", 0xFF0F5E42),
                                cards = cards,
                                isCustom = isCustom
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeDecksJson(decks: List<KenyanCategory>): String {
        val array = JSONArray()
        decks.forEach { deck ->
            val obj = JSONObject().apply {
                put("id", deck.id)
                put("title", deck.title)
                put("subtitle", deck.subtitle)
                put("description", deck.description)
                put("badgeTag", deck.badgeTag)
                put("accentHex", deck.accentHex)
                val cardsArr = JSONArray()
                deck.cards.forEach { card ->
                    cardsArr.put(
                        JSONObject().apply {
                            put("word", card.word)
                            put("quickClue", card.quickClue)
                        }
                    )
                }
                put("cards", cardsArr)
            }
            array.put(obj)
        }
        return array.toString()
    }
}
