package com.flipnlearn.ai.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.flipnlearn.ai.BuildConfig
import com.flipnlearn.ai.model.Deck
import com.flipnlearn.ai.model.SampleData
import com.flipnlearn.ai.model.TopicCategory
import com.flipnlearn.ai.ui.components.StackedDeckCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    isCheckingUpdate: Boolean,
    onCheckForUpdates: () -> Unit,
    onOpenDeck: (Deck) -> Unit
) {
    val categories = remember { SampleData.categories }
    val allDecks = remember { SampleData.decks }

    val deckCountsByTopic = remember(allDecks) {
        allDecks.groupingBy { it.topicId }.eachCount()
    }

    val expandedCategories = remember {
        mutableStateMapOf<String, Boolean>().apply {
            categories.firstOrNull()?.let { put(it.id, true) }
        }
    }
    var selectedTopicId by remember { mutableStateOf<String?>(null) }

    val visibleDecks = remember(selectedTopicId, allDecks) {
        if (selectedTopicId == null) {
            allDecks
        } else {
            allDecks.filter { it.topicId == selectedTopicId }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "FlipNLearn AI",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RectangleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onCheckForUpdates,
                        enabled = !isCheckingUpdate
                    ) {
                        if (isCheckingUpdate) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = "Check for updates"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TopicCategoriesPane(
                categories = categories,
                deckCountsByTopic = deckCountsByTopic,
                totalDeckCount = allDecks.size,
                expandedCategories = expandedCategories,
                selectedTopicId = selectedTopicId,
                onToggleCategory = { categoryId ->
                    expandedCategories[categoryId] = !(expandedCategories[categoryId] ?: false)
                },
                onSelectTopic = { topicId ->
                    selectedTopicId = topicId
                },
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight()
            )

            VerticalDivider()

            DecksPane(
                decks = visibleDecks,
                onDeckClick = onOpenDeck,
                modifier = Modifier
                    .weight(0.62f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun TopicCategoriesPane(
    categories: List<TopicCategory>,
    deckCountsByTopic: Map<String, Int>,
    totalDeckCount: Int,
    expandedCategories: Map<String, Boolean>,
    selectedTopicId: String?,
    onToggleCategory: (String) -> Unit,
    onSelectTopic: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item(key = "all_topics") {
            val isSelected = selectedTopicId == null
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectTopic(null) },
                shape = RectangleShape,
                color = if (isSelected) Color(0xFF263238) else Color(0xFF455A64),
                border = if (isSelected) BorderStroke(2.dp, Color.White) else null
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "All Topics",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (totalDeckCount == 1) "1 Deck" else "$totalDeckCount Decks",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        items(categories, key = { it.id }) { category ->
            val isExpanded = expandedCategories[category.id] ?: false
            Column(modifier = Modifier.fillMaxWidth()) {
                // Thin colored rectangle for category
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleCategory(category.id) },
                    shape = RectangleShape,
                    color = category.color
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ChevronRight,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Thicker colored rectangles for topics inside the category
                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        category.topics.forEach { topic ->
                            val isSelected = selectedTopicId == topic.id
                            val count = deckCountsByTopic[topic.id] ?: 0
                            val countLabel = if (count == 1) "1 Deck" else "$count Decks"

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectTopic(topic.id) },
                                shape = RectangleShape,
                                color = topic.color,
                                border = if (isSelected) {
                                    BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface)
                                } else {
                                    null
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = topic.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = countLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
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

@Composable
private fun DecksPane(
    decks: List<Deck>,
    onDeckClick: (Deck) -> Unit,
    modifier: Modifier = Modifier
) {
    if (decks.isEmpty()) {
        Box(
            modifier = modifier.padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No decks in this topic yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(decks, key = { it.id }) { deck ->
            StackedDeckCard(
                deck = deck,
                onClick = { onDeckClick(deck) }
            )
        }
    }
}
