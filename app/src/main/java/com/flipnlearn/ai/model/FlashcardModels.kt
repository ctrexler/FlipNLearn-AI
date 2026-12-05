package com.flipnlearn.ai.model

import androidx.compose.ui.graphics.Color

data class Flashcard(
    val id: String,
    val front: String,
    val back: String
)

data class Topic(
    val id: String,
    val name: String,
    val color: Color
)

data class TopicCategory(
    val id: String,
    val name: String,
    val color: Color,
    val topics: List<Topic>
)

data class Deck(
    val id: String,
    val title: String,
    val topicId: String,
    val topicName: String,
    val accentColor: Color,
    val cards: List<Flashcard>
) {
    val cardCount: Int get() = cards.size
}

object SampleData {
    val categories = listOf(
        TopicCategory(
            id = "languages",
            name = "Languages",
            color = Color(0xFF2E7D32),
            topics = listOf(
                Topic("spanish", "Spanish", Color(0xFF388E3C)),
                Topic("japanese", "Japanese", Color(0xFF00796B)),
                Topic("french", "French", Color(0xFF3949AB))
            )
        ),
        TopicCategory(
            id = "science",
            name = "Science",
            color = Color(0xFF1565C0),
            topics = listOf(
                Topic("biology", "Biology", Color(0xFF2E7D32)),
                Topic("chemistry", "Chemistry", Color(0xFFEF6C00)),
                Topic("physics", "Physics", Color(0xFF0277BD))
            )
        ),
        TopicCategory(
            id = "programming",
            name = "Programming",
            color = Color(0xFF6A1B9A),
            topics = listOf(
                Topic("kotlin", "Kotlin", Color(0xFF7B1FA2)),
                Topic("algorithms", "Algorithms", Color(0xFF00838F)),
                Topic("system_design", "System Design", Color(0xFF455A64))
            )
        ),
        TopicCategory(
            id = "history",
            name = "History",
            color = Color(0xFF8D4E2A),
            topics = listOf(
                Topic("world_history", "World History", Color(0xFF6D4C41)),
                Topic("ancient_rome", "Ancient Rome", Color(0xFFAD1457))
            )
        )
    )

    val decks = listOf(
        Deck(
            id = "d1",
            title = "Everyday Spanish Verbs",
            topicId = "spanish",
            topicName = "Spanish",
            accentColor = Color(0xFF388E3C),
            cards = listOf(
                Flashcard("d1_1", "Hablar", "To speak / talk"),
                Flashcard("d1_2", "Comer", "To eat"),
                Flashcard("d1_3", "Vivir", "To live"),
                Flashcard("d1_4", "Tener", "To have"),
                Flashcard("d1_5", "Ir", "To go")
            )
        ),
        Deck(
            id = "d2",
            title = "Travel Phrases",
            topicId = "spanish",
            topicName = "Spanish",
            accentColor = Color(0xFF00897B),
            cards = listOf(
                Flashcard("d2_1", "¿Dónde está la estación?", "Where is the station?"),
                Flashcard("d2_2", "La cuenta, por favor", "The bill, please"),
                Flashcard("d2_3", "Necesito ayuda", "I need help"),
                Flashcard("d2_4", "¿Cuánto cuesta esto?", "How much does this cost?")
            )
        ),
        Deck(
            id = "d3",
            title = "Hiragana Basics",
            topicId = "japanese",
            topicName = "Japanese",
            accentColor = Color(0xFF00796B),
            cards = listOf(
                Flashcard("d3_1", "あ (a)", "Pronounced 'ah' as in father"),
                Flashcard("d3_2", "い (i)", "Pronounced 'ee' as in see"),
                Flashcard("d3_3", "う (u)", "Pronounced 'oo' as in food"),
                Flashcard("d3_4", "え (e)", "Pronounced 'eh' as in bed"),
                Flashcard("d3_5", "お (o)", "Pronounced 'oh' as in go")
            )
        ),
        Deck(
            id = "d4",
            title = "French Essentials",
            topicId = "french",
            topicName = "French",
            accentColor = Color(0xFF3949AB),
            cards = listOf(
                Flashcard("d4_1", "Bonjour", "Hello / Good day"),
                Flashcard("d4_2", "Merci beaucoup", "Thank you very much"),
                Flashcard("d4_3", "S'il vous plaît", "Please (formal)"),
                Flashcard("d4_4", "À bientôt", "See you soon")
            )
        ),
        Deck(
            id = "d5",
            title = "Cell Structure",
            topicId = "biology",
            topicName = "Biology",
            accentColor = Color(0xFF2E7D32),
            cards = listOf(
                Flashcard("d5_1", "Mitochondria", "Generates most of the cell's ATP energy"),
                Flashcard("d5_2", "Ribosome", "Synthesizes proteins from mRNA"),
                Flashcard("d5_3", "Golgi Apparatus", "Modifies, sorts, and packages proteins"),
                Flashcard("d5_4", "Lysosome", "Breaks down waste and cellular debris")
            )
        ),
        Deck(
            id = "d6",
            title = "Periodic Table Groups",
            topicId = "chemistry",
            topicName = "Chemistry",
            accentColor = Color(0xFFEF6C00),
            cards = listOf(
                Flashcard("d6_1", "Group 1: Alkali Metals", "Highly reactive metals with 1 valence electron"),
                Flashcard("d6_2", "Group 17: Halogens", "Reactive nonmetals with 7 valence electrons"),
                Flashcard("d6_3", "Group 18: Noble Gases", "Inert gases with full valence shells")
            )
        ),
        Deck(
            id = "d7",
            title = "Classical Mechanics",
            topicId = "physics",
            topicName = "Physics",
            accentColor = Color(0xFF0277BD),
            cards = listOf(
                Flashcard("d7_1", "Newton's Second Law", "F = m × a (Force equals mass times acceleration)"),
                Flashcard("d7_2", "Kinetic Energy", "KE = ½ m v²"),
                Flashcard("d7_3", "Momentum", "p = m × v (conserved in closed systems)")
            )
        ),
        Deck(
            id = "d8",
            title = "Kotlin Coroutines",
            topicId = "kotlin",
            topicName = "Kotlin",
            accentColor = Color(0xFF7B1FA2),
            cards = listOf(
                Flashcard("d8_1", "suspend fun", "Function that can pause and resume without blocking a thread"),
                Flashcard("d8_2", "Dispatchers.IO", "Thread pool optimized for disk and network I/O"),
                Flashcard("d8_3", "viewModelScope", "CoroutineScope tied to a ViewModel's lifecycle")
            )
        ),
        Deck(
            id = "d9",
            title = "Graph & Tree Patterns",
            topicId = "algorithms",
            topicName = "Algorithms",
            accentColor = Color(0xFF00838F),
            cards = listOf(
                Flashcard("d9_1", "BFS (Breadth-First Search)", "Uses a queue; finds shortest path in unweighted graphs"),
                Flashcard("d9_2", "DFS (Depth-First Search)", "Uses a stack or recursion; explores full branches first"),
                Flashcard("d9_3", "Topological Sort", "Linear ordering of vertices in a DAG")
            )
        ),
        Deck(
            id = "d10",
            title = "Caching & Sharding",
            topicId = "system_design",
            topicName = "System Design",
            accentColor = Color(0xFF455A64),
            cards = listOf(
                Flashcard("d10_1", "Write-Through Cache", "Writes to cache and database synchronously"),
                Flashcard("d10_2", "Consistent Hashing", "Minimizes key remapping when shards are added or removed"),
                Flashcard("d10_3", "Read Replica", "Asynchronously synced copy for scaling read traffic")
            )
        ),
        Deck(
            id = "d11",
            title = "Key Turning Points",
            topicId = "world_history",
            topicName = "World History",
            accentColor = Color(0xFF6D4C41),
            cards = listOf(
                Flashcard("d11_1", "1440: Printing Press", "Gutenberg's movable type accelerates spread of knowledge"),
                Flashcard("d11_2", "1760: Industrial Revolution", "Mechanized manufacturing transforms global economies"),
                Flashcard("d11_3", "1969: ARPANET", "Packet-switched network lays the foundation for the Internet")
            )
        ),
        Deck(
            id = "d12",
            title = "Roman Republic",
            topicId = "ancient_rome",
            topicName = "Ancient Rome",
            accentColor = Color(0xFFAD1457),
            cards = listOf(
                Flashcard("d12_1", "Consuls", "Two annually elected chief magistrates commanding the army"),
                Flashcard("d12_2", "Twelve Tables", "Earliest written codification of Roman law (449 BCE)"),
                Flashcard("d12_3", "Tribune of the Plebs", "Elected representative with veto power over magistrates")
            )
        )
    )
}
