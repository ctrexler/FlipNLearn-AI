package com.flipnlearn.ai.model

import androidx.compose.ui.graphics.Color

data class Topic(
    val id: String,
    val name: String
)

data class TopicCategory(
    val id: String,
    val name: String,
    val topics: List<Topic>
)

data class Deck(
    val id: String,
    val title: String,
    val topicId: String,
    val topicName: String,
    val cardCount: Int,
    val accentColor: Color
)

object SampleData {
    val categories = listOf(
        TopicCategory(
            id = "languages",
            name = "Languages",
            topics = listOf(
                Topic("spanish", "Spanish"),
                Topic("japanese", "Japanese"),
                Topic("french", "French")
            )
        ),
        TopicCategory(
            id = "science",
            name = "Science",
            topics = listOf(
                Topic("biology", "Biology"),
                Topic("chemistry", "Chemistry"),
                Topic("physics", "Physics")
            )
        ),
        TopicCategory(
            id = "programming",
            name = "Programming",
            topics = listOf(
                Topic("kotlin", "Kotlin"),
                Topic("algorithms", "Algorithms"),
                Topic("system_design", "System Design")
            )
        ),
        TopicCategory(
            id = "history",
            name = "History",
            topics = listOf(
                Topic("world_history", "World History"),
                Topic("ancient_rome", "Ancient Rome")
            )
        )
    )

    val decks = listOf(
        Deck("d1", "Everyday Spanish Verbs", "spanish", "Spanish", 32, Color(0xFF4CAF50)),
        Deck("d2", "Travel Phrases", "spanish", "Spanish", 24, Color(0xFF26A69A)),
        Deck("d3", "Hiragana & Katakana", "japanese", "Japanese", 46, Color(0xFFEF5350)),
        Deck("d4", "JLPT N5 Vocabulary", "japanese", "Japanese", 60, Color(0xFFEC407A)),
        Deck("d5", "French Essentials", "french", "French", 28, Color(0xFF5C6BC0)),
        Deck("d6", "Cell Structure", "biology", "Biology", 18, Color(0xFF66BB6A)),
        Deck("d7", "Periodic Table Groups", "chemistry", "Chemistry", 22, Color(0xFFFFA726)),
        Deck("d8", "Classical Mechanics", "physics", "Physics", 25, Color(0xFF42A5F5)),
        Deck("d9", "Kotlin Coroutines", "kotlin", "Kotlin", 20, Color(0xFF7E57C2)),
        Deck("d10", "Compose State & Effects", "kotlin", "Kotlin", 16, Color(0xFFAB47BC)),
        Deck("d11", "Graph & Tree Patterns", "algorithms", "Algorithms", 30, Color(0xFF29B6F6)),
        Deck("d12", "Caching & Sharding", "system_design", "System Design", 19, Color(0xFF78909C)),
        Deck("d13", "Key Turning Points", "world_history", "World History", 27, Color(0xFF8D6E63)),
        Deck("d14", "Roman Republic", "ancient_rome", "Ancient Rome", 21, Color(0xFFD4E157))
    )
}
