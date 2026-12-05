package com.flipnlearn.ai.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.flipnlearn.ai.model.Deck
import com.flipnlearn.ai.model.Flashcard
import com.flipnlearn.ai.model.SampleData
import com.flipnlearn.ai.model.Topic
import com.flipnlearn.ai.model.TopicCategory
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Holds mutable categories, topics, and decks, persisted locally as JSON.
 */
class FlashcardStore(context: Context) {
    private val storageFile = File(context.applicationContext.filesDir, "flashcards_data.json")

    var categories by mutableStateOf<List<TopicCategory>>(emptyList())
        private set

    var decks by mutableStateOf<List<Deck>>(emptyList())
        private set

    init {
        loadOrSeed()
    }

    private fun loadOrSeed() {
        if (!storageFile.exists()) {
            categories = SampleData.categories
            decks = SampleData.decks
            save()
            return
        }

        val parsed = runCatching {
            val root = JSONObject(storageFile.readText())
            val catsJson = root.getJSONArray("categories")
            val loadedCats = buildList {
                for (i in 0 until catsJson.length()) {
                    val c = catsJson.getJSONObject(i)
                    val topicsJson = c.getJSONArray("topics")
                    val loadedTopics = buildList {
                        for (j in 0 until topicsJson.length()) {
                            val t = topicsJson.getJSONObject(j)
                            add(
                                Topic(
                                    id = t.getString("id"),
                                    name = t.getString("name"),
                                    color = Color(t.getInt("color"))
                                )
                            )
                        }
                    }
                    add(
                        TopicCategory(
                            id = c.getString("id"),
                            name = c.getString("name"),
                            color = Color(c.getInt("color")),
                            topics = loadedTopics
                        )
                    )
                }
            }

            val decksJson = root.getJSONArray("decks")
            val loadedDecks = buildList {
                for (i in 0 until decksJson.length()) {
                    val d = decksJson.getJSONObject(i)
                    val cardsJson = d.getJSONArray("cards")
                    val loadedCards = buildList {
                        for (k in 0 until cardsJson.length()) {
                            val card = cardsJson.getJSONObject(k)
                            add(
                                Flashcard(
                                    id = card.getString("id"),
                                    front = card.getString("front"),
                                    back = card.getString("back")
                                )
                            )
                        }
                    }
                    add(
                        Deck(
                            id = d.getString("id"),
                            title = d.getString("title"),
                            topicId = d.getString("topicId"),
                            topicName = d.getString("topicName"),
                            accentColor = Color(d.getInt("accentColor")),
                            cards = loadedCards
                        )
                    )
                }
            }

            loadedCats to loadedDecks
        }.getOrNull()

        if (parsed != null) {
            categories = parsed.first
            decks = parsed.second
        } else {
            categories = SampleData.categories
            decks = SampleData.decks
            save()
        }
    }

    private fun save() {
        val root = JSONObject().apply {
            put("categories", JSONArray().apply {
                categories.forEach { cat ->
                    put(JSONObject().apply {
                        put("id", cat.id)
                        put("name", cat.name)
                        put("color", cat.color.toArgb())
                        put("topics", JSONArray().apply {
                            cat.topics.forEach { topic ->
                                put(JSONObject().apply {
                                    put("id", topic.id)
                                    put("name", topic.name)
                                    put("color", topic.color.toArgb())
                                })
                            }
                        })
                    })
                }
            })
            put("decks", JSONArray().apply {
                decks.forEach { deck ->
                    put(JSONObject().apply {
                        put("id", deck.id)
                        put("title", deck.title)
                        put("topicId", deck.topicId)
                        put("topicName", deck.topicName)
                        put("accentColor", deck.accentColor.toArgb())
                        put("cards", JSONArray().apply {
                            deck.cards.forEach { card ->
                                put(JSONObject().apply {
                                    put("id", card.id)
                                    put("front", card.front)
                                    put("back", card.back)
                                })
                            }
                        })
                    })
                }
            })
        }
        storageFile.writeText(root.toString())
    }

    fun addCategory(name: String, color: Color): TopicCategory {
        val trimmed = name.trim()
        val created = TopicCategory(
            id = "cat_${UUID.randomUUID()}",
            name = trimmed,
            color = color,
            topics = emptyList()
        )
        categories = categories + created
        save()
        return created
    }

    fun renameCategory(categoryId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        categories = categories.map { if (it.id == categoryId) it.copy(name = trimmed) else it }
        save()
    }

    fun recolorCategory(categoryId: String, newColor: Color) {
        categories = categories.map { if (it.id == categoryId) it.copy(color = newColor) else it }
        save()
    }

    fun deleteCategory(categoryId: String) {
        val removedTopicIds = categories.find { it.id == categoryId }?.topics?.map { it.id }?.toSet().orEmpty()
        categories = categories.filterNot { it.id == categoryId }
        if (removedTopicIds.isNotEmpty()) {
            decks = decks.filterNot { it.topicId in removedTopicIds }
        }
        save()
    }

    fun reorderCategory(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex || fromIndex !in categories.indices || toIndex !in categories.indices) return
        val mutable = categories.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        categories = mutable
        save()
    }

    fun addTopic(categoryId: String, name: String, color: Color): Topic {
        val created = Topic(
            id = "topic_${UUID.randomUUID()}",
            name = name.trim(),
            color = color
        )
        categories = categories.map { cat ->
            if (cat.id == categoryId) cat.copy(topics = cat.topics + created) else cat
        }
        save()
        return created
    }

    fun renameTopic(topicId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        categories = categories.map { cat ->
            cat.copy(topics = cat.topics.map { if (it.id == topicId) it.copy(name = trimmed) else it })
        }
        decks = decks.map { if (it.topicId == topicId) it.copy(topicName = trimmed) else it }
        save()
    }

    fun recolorTopic(topicId: String, newColor: Color) {
        categories = categories.map { cat ->
            cat.copy(topics = cat.topics.map { if (it.id == topicId) it.copy(color = newColor) else it })
        }
        decks = decks.map { if (it.topicId == topicId) it.copy(accentColor = newColor) else it }
        save()
    }

    fun deleteTopic(topicId: String) {
        categories = categories.map { cat ->
            cat.copy(topics = cat.topics.filterNot { it.id == topicId })
        }
        decks = decks.filterNot { it.topicId == topicId }
        save()
    }

    fun reorderTopicInCategory(categoryId: String, fromIndex: Int, toIndex: Int) {
        categories = categories.map { cat ->
            if (cat.id != categoryId) {
                cat
            } else if (fromIndex == toIndex || fromIndex !in cat.topics.indices || toIndex !in cat.topics.indices) {
                cat
            } else {
                val mutable = cat.topics.toMutableList()
                val item = mutable.removeAt(fromIndex)
                mutable.add(toIndex, item)
                cat.copy(topics = mutable)
            }
        }
        save()
    }

    fun moveTopicToCategory(topicId: String, targetCategoryId: String) {
        val topic = categories.flatMap { it.topics }.find { it.id == topicId } ?: return
        val currentCategory = categories.find { cat -> cat.topics.any { it.id == topicId } }
        if (currentCategory?.id == targetCategoryId) return

        categories = categories.map { cat ->
            when (cat.id) {
                currentCategory?.id -> cat.copy(topics = cat.topics.filterNot { it.id == topicId })
                targetCategoryId -> cat.copy(topics = cat.topics + topic)
                else -> cat
            }
        }
        save()
    }

    fun addDeck(topicId: String, title: String): Deck? {
        val topic = categories.flatMap { it.topics }.find { it.id == topicId } ?: return null
        val deckId = "deck_${UUID.randomUUID()}"
        val created = Deck(
            id = deckId,
            title = title.trim(),
            topicId = topic.id,
            topicName = topic.name,
            accentColor = topic.color,
            cards = listOf(
                Flashcard("${deckId}_1", "Card 1 Front", "Card 1 Back"),
                Flashcard("${deckId}_2", "Card 2 Front", "Card 2 Back"),
                Flashcard("${deckId}_3", "Card 3 Front", "Card 3 Back")
            )
        )
        decks = decks + created
        save()
        return created
    }

    fun renameDeck(deckId: String, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        decks = decks.map { if (it.id == deckId) it.copy(title = trimmed) else it }
        save()
    }

    fun deleteDeck(deckId: String) {
        decks = decks.filterNot { it.id == deckId }
        save()
    }

    fun reorderVisibleDeck(visibleDeckIds: List<String>, fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex || fromIndex !in visibleDeckIds.indices || toIndex !in visibleDeckIds.indices) return
        val fromId = visibleDeckIds[fromIndex]
        val toId = visibleDeckIds[toIndex]
        val globalFrom = decks.indexOfFirst { it.id == fromId }
        val globalTo = decks.indexOfFirst { it.id == toId }
        if (globalFrom == -1 || globalTo == -1) return

        val mutable = decks.toMutableList()
        val item = mutable.removeAt(globalFrom)
        mutable.add(globalTo, item)
        decks = mutable
        save()
    }

    fun moveDeckToTopic(deckId: String, targetTopicId: String) {
        val targetTopic = categories.flatMap { it.topics }.find { it.id == targetTopicId } ?: return
        decks = decks.map { deck ->
            if (deck.id == deckId) {
                deck.copy(
                    topicId = targetTopic.id,
                    topicName = targetTopic.name,
                    accentColor = targetTopic.color
                )
            } else {
                deck
            }
        }
        save()
    }
}
