package com.flipnlearn.ai.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.flipnlearn.ai.BuildConfig
import com.flipnlearn.ai.data.FlashcardStore
import com.flipnlearn.ai.model.Deck
import com.flipnlearn.ai.model.Topic
import com.flipnlearn.ai.model.TopicCategory
import com.flipnlearn.ai.ui.components.ActionMenuDialog
import com.flipnlearn.ai.ui.components.ColorPickerDialog
import com.flipnlearn.ai.ui.components.ConfirmActionDialog
import com.flipnlearn.ai.ui.components.MenuAction
import com.flipnlearn.ai.ui.components.NameAndOptionalColorDialog
import com.flipnlearn.ai.ui.components.PaletteColors
import com.flipnlearn.ai.ui.components.StackedDeckCard
import kotlin.math.roundToInt

private sealed interface DragItem {
    val id: String
    val label: String
    val color: Color

    data class Category(val category: TopicCategory) : DragItem {
        override val id: String get() = category.id
        override val label: String get() = category.name
        override val color: Color get() = category.color
    }

    data class TopicDrag(val topic: Topic, val sourceCategoryId: String) : DragItem {
        override val id: String get() = topic.id
        override val label: String get() = topic.name
        override val color: Color get() = topic.color
    }

    data class DeckDrag(val deck: Deck) : DragItem {
        override val id: String get() = deck.id
        override val label: String get() = deck.title
        override val color: Color get() = deck.accentColor
    }
}

private sealed interface ActiveDialog {
    data object CreateMenu : ActiveDialog
    data object AddCategory : ActiveDialog
    data class RenameCategory(val category: TopicCategory) : ActiveDialog
    data class RecolorCategory(val category: TopicCategory) : ActiveDialog
    data class DeleteCategory(val category: TopicCategory) : ActiveDialog
    data class CategoryMenu(val category: TopicCategory) : ActiveDialog

    data class AddTopic(val categoryId: String) : ActiveDialog
    data class RenameTopic(val topic: Topic) : ActiveDialog
    data class RecolorTopic(val topic: Topic) : ActiveDialog
    data class DeleteTopic(val topic: Topic) : ActiveDialog
    data class TopicMenu(val topic: Topic) : ActiveDialog

    data class AddDeck(val topicId: String) : ActiveDialog
    data class RenameDeck(val deck: Deck) : ActiveDialog
    data class DeleteDeck(val deck: Deck) : ActiveDialog
    data class DeckMenu(val deck: Deck) : ActiveDialog

    data class MoveTopicConfirm(val topic: Topic, val targetCategory: TopicCategory) : ActiveDialog
    data class MoveDeckConfirm(val deck: Deck, val targetTopic: Topic) : ActiveDialog
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    store: FlashcardStore,
    isCheckingUpdate: Boolean,
    onCheckForUpdates: () -> Unit,
    onOpenDeck: (Deck) -> Unit
) {
    val categories = store.categories
    val allDecks = store.decks
    val haptics = LocalHapticFeedback.current

    val deckCountsByTopic = remember(allDecks) {
        allDecks.groupingBy { it.topicId }.eachCount()
    }

    val expandedCategories = remember {
        mutableStateMapOf<String, Boolean>().apply {
            categories.firstOrNull()?.let { put(it.id, true) }
        }
    }
    var selectedTopicId by remember { mutableStateOf<String?>(null) }

    // Clear selection if the selected topic was deleted
    val allTopicIds = remember(categories) { categories.flatMap { it.topics }.map { it.id }.toSet() }
    if (selectedTopicId != null && selectedTopicId !in allTopicIds) {
        selectedTopicId = null
    }

    val visibleDecks = remember(selectedTopicId, allDecks) {
        if (selectedTopicId == null) allDecks else allDecks.filter { it.topicId == selectedTopicId }
    }
    val visibleDeckIds = remember(visibleDecks) { visibleDecks.map { it.id } }

    // Bounds in root coordinates for drag hit-testing
    val categoryBounds = remember { mutableStateMapOf<String, Rect>() }
    val topicBounds = remember { mutableStateMapOf<String, Rect>() }
    val deckBounds = remember { mutableStateMapOf<String, Rect>() }

    var activeDrag by remember { mutableStateOf<DragItem?>(null) }
    var dragPointerRoot by remember { mutableStateOf(Offset.Zero) }
    var totalDragDistance by remember { mutableStateOf(0f) }
    var hoveredCategoryId by remember { mutableStateOf<String?>(null) }
    var hoveredTopicId by remember { mutableStateOf<String?>(null) }
    var activeDialog by remember { mutableStateOf<ActiveDialog?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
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
                        IconButton(onClick = { activeDialog = ActiveDialog.CreateMenu }) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Create new"
                            )
                        }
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
                // Left pane: slightly narrower (32%)
                LazyColumn(
                    modifier = Modifier
                        .weight(0.32f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item(key = "all_topics") {
                        val isSelected = selectedTopicId == null
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTopicId = null },
                            shape = RectangleShape,
                            color = if (isSelected) Color(0xFF263238) else Color(0xFF455A64),
                            border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface) else null
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "All Topics",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (allDecks.size == 1) "1 Deck" else "${allDecks.size} Decks",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    items(categories, key = { it.id }) { category ->
                        val isExpanded = expandedCategories[category.id] ?: false
                        val isHoveredForDrop = hoveredCategoryId == category.id
                        val isBeingDragged = activeDrag?.id == category.id && totalDragDistance >= 14f

                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Thin colored rectangle for category
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer { alpha = if (isBeingDragged) 0.4f else 1f }
                                    .onGloballyPositioned { coords ->
                                        categoryBounds[category.id] = coords.boundsInRoot()
                                    }
                                    .pointerInput(category.id, categories) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { localOffset ->
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                val boxTopLeft = categoryBounds[category.id]?.topLeft ?: Offset.Zero
                                                dragPointerRoot = boxTopLeft + localOffset
                                                totalDragDistance = 0f
                                                activeDrag = DragItem.Category(category)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragPointerRoot += dragAmount
                                                totalDragDistance += dragAmount.getDistance()
                                                if (totalDragDistance >= 14f) {
                                                    val fromIdx = store.categories.indexOfFirst { it.id == category.id }
                                                    val targetId = categoryBounds.entries
                                                        .firstOrNull { (id, rect) -> id != category.id && rect.contains(dragPointerRoot) }
                                                        ?.key
                                                    if (targetId != null && fromIdx != -1) {
                                                        val toIdx = store.categories.indexOfFirst { it.id == targetId }
                                                        if (toIdx != -1) {
                                                            store.reorderCategory(fromIdx, toIdx)
                                                        }
                                                    }
                                                }
                                            },
                                            onDragEnd = {
                                                if (totalDragDistance < 14f) {
                                                    activeDialog = ActiveDialog.CategoryMenu(category)
                                                }
                                                activeDrag = null
                                                totalDragDistance = 0f
                                            },
                                            onDragCancel = {
                                                activeDrag = null
                                                totalDragDistance = 0f
                                            }
                                        )
                                    }
                                    .clickable {
                                        expandedCategories[category.id] = !isExpanded
                                    },
                                shape = RectangleShape,
                                color = category.color,
                                border = if (isHoveredForDrop) {
                                    BorderStroke(2.dp, Color.Yellow)
                                } else {
                                    null
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ChevronRight,
                                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                                        modifier = Modifier.size(16.dp),
                                        tint = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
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

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 6.dp, top = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    category.topics.forEach { topic ->
                                        val isSelected = selectedTopicId == topic.id
                                        val isTopicHovered = hoveredTopicId == topic.id
                                        val isTopicDragged = activeDrag?.id == topic.id && totalDragDistance >= 14f
                                        val count = deckCountsByTopic[topic.id] ?: 0
                                        val countLabel = if (count == 1) "1 Deck" else "$count Decks"

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .graphicsLayer { alpha = if (isTopicDragged) 0.4f else 1f }
                                                .onGloballyPositioned { coords ->
                                                    topicBounds[topic.id] = coords.boundsInRoot()
                                                }
                                                .pointerInput(topic.id, category.id, categories) {
                                                    detectDragGesturesAfterLongPress(
                                                        onDragStart = { localOffset ->
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            val topLeft = topicBounds[topic.id]?.topLeft ?: Offset.Zero
                                                            dragPointerRoot = topLeft + localOffset
                                                            totalDragDistance = 0f
                                                            activeDrag = DragItem.TopicDrag(topic, category.id)
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragPointerRoot += dragAmount
                                                            totalDragDistance += dragAmount.getDistance()
                                                            if (totalDragDistance >= 14f) {
                                                                val hoveredCat = categoryBounds.entries
                                                                    .firstOrNull { (_, rect) -> rect.contains(dragPointerRoot) }
                                                                    ?.key
                                                                if (hoveredCat != null && hoveredCat != category.id) {
                                                                    hoveredCategoryId = hoveredCat
                                                                } else {
                                                                    hoveredCategoryId = null
                                                                    val catObj = store.categories.find { it.id == category.id }
                                                                    val targetTopicId = topicBounds.entries
                                                                        .firstOrNull { (id, rect) -> id != topic.id && rect.contains(dragPointerRoot) }
                                                                        ?.key
                                                                    if (catObj != null && targetTopicId != null) {
                                                                        val fromIdx = catObj.topics.indexOfFirst { it.id == topic.id }
                                                                        val toIdx = catObj.topics.indexOfFirst { it.id == targetTopicId }
                                                                        if (fromIdx != -1 && toIdx != -1) {
                                                                            store.reorderTopicInCategory(category.id, fromIdx, toIdx)
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        onDragEnd = {
                                                            val targetCatId = hoveredCategoryId
                                                            if (totalDragDistance < 14f) {
                                                                activeDialog = ActiveDialog.TopicMenu(topic)
                                                            } else if (targetCatId != null && targetCatId != category.id) {
                                                                val targetCat = store.categories.find { it.id == targetCatId }
                                                                if (targetCat != null) {
                                                                    activeDialog = ActiveDialog.MoveTopicConfirm(topic, targetCat)
                                                                }
                                                            }
                                                            activeDrag = null
                                                            hoveredCategoryId = null
                                                            totalDragDistance = 0f
                                                        },
                                                        onDragCancel = {
                                                            activeDrag = null
                                                            hoveredCategoryId = null
                                                            totalDragDistance = 0f
                                                        }
                                                    )
                                                }
                                                .clickable { selectedTopicId = topic.id },
                                            shape = RectangleShape,
                                            color = topic.color,
                                            border = when {
                                                isTopicHovered -> BorderStroke(2.dp, Color.Yellow)
                                                isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface)
                                                else -> null
                                            }
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(
                                                    text = topic.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = countLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.85f),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                VerticalDivider()

                // Right pane: wider (68%)
                if (visibleDecks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(0.68f)
                            .fillMaxHeight()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No decks here yet. Tap + to create one.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.68f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        items(visibleDecks, key = { it.id }) { deck ->
                            val isDeckDragged = activeDrag?.id == deck.id && totalDragDistance >= 14f
                            StackedDeckCard(
                                deck = deck,
                                onClick = { onOpenDeck(deck) },
                                modifier = Modifier
                                    .graphicsLayer { alpha = if (isDeckDragged) 0.4f else 1f }
                                    .onGloballyPositioned { coords ->
                                        deckBounds[deck.id] = coords.boundsInRoot()
                                    }
                                    .pointerInput(deck.id, visibleDeckIds) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { localOffset ->
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                val topLeft = deckBounds[deck.id]?.topLeft ?: Offset.Zero
                                                dragPointerRoot = topLeft + localOffset
                                                totalDragDistance = 0f
                                                activeDrag = DragItem.DeckDrag(deck)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragPointerRoot += dragAmount
                                                totalDragDistance += dragAmount.getDistance()
                                                if (totalDragDistance >= 14f) {
                                                    val overTopicId = topicBounds.entries
                                                        .firstOrNull { (_, rect) -> rect.contains(dragPointerRoot) }
                                                        ?.key
                                                    if (overTopicId != null) {
                                                        hoveredTopicId = overTopicId
                                                    } else {
                                                        hoveredTopicId = null
                                                        val targetDeckId = deckBounds.entries
                                                            .firstOrNull { (id, rect) -> id != deck.id && rect.contains(dragPointerRoot) }
                                                            ?.key
                                                        if (targetDeckId != null) {
                                                            val fromIdx = visibleDeckIds.indexOf(deck.id)
                                                            val toIdx = visibleDeckIds.indexOf(targetDeckId)
                                                            if (fromIdx != -1 && toIdx != -1) {
                                                                store.reorderVisibleDeck(visibleDeckIds, fromIdx, toIdx)
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            onDragEnd = {
                                                val targetTopicId = hoveredTopicId
                                                if (totalDragDistance < 14f) {
                                                    activeDialog = ActiveDialog.DeckMenu(deck)
                                                } else if (targetTopicId != null && targetTopicId != deck.topicId) {
                                                    val targetTopic = store.categories
                                                        .flatMap { it.topics }
                                                        .find { it.id == targetTopicId }
                                                    if (targetTopic != null) {
                                                        activeDialog = ActiveDialog.MoveDeckConfirm(deck, targetTopic)
                                                    }
                                                }
                                                activeDrag = null
                                                hoveredTopicId = null
                                                totalDragDistance = 0f
                                            },
                                            onDragCancel = {
                                                activeDrag = null
                                                hoveredTopicId = null
                                                totalDragDistance = 0f
                                            }
                                        )
                                    }
                            )
                        }
                    }
                }
            }
        }

        // Floating drag preview chip following finger
        val dragging = activeDrag
        if (dragging != null && totalDragDistance >= 14f) {
            Surface(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (dragPointerRoot.x - 60f).roundToInt(),
                            y = (dragPointerRoot.y - 60f).roundToInt()
                        )
                    },
                shape = RectangleShape,
                color = dragging.color.copy(alpha = 0.92f),
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, Color.White)
            ) {
                Text(
                    text = dragging.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }

    // Dialogs & context menus
    when (val dialog = activeDialog) {
        null -> Unit
        ActiveDialog.CreateMenu -> {
            val actions = buildList {
                add(MenuAction("New Category") { activeDialog = ActiveDialog.AddCategory })
                val firstTopicId = selectedTopicId ?: categories.firstOrNull()?.topics?.firstOrNull()?.id
                if (firstTopicId != null) {
                    add(MenuAction("New Deck") { activeDialog = ActiveDialog.AddDeck(firstTopicId) })
                }
            }
            ActionMenuDialog(
                title = "Create",
                actions = actions,
                onDismiss = { activeDialog = null }
            )
        }

        ActiveDialog.AddCategory -> {
            NameAndOptionalColorDialog(
                title = "New Category",
                label = "Category name",
                initialColor = PaletteColors.first(),
                confirmLabel = "Create",
                onDismiss = { activeDialog = null },
                onConfirm = { name, color ->
                    val created = store.addCategory(name, color ?: PaletteColors.first())
                    expandedCategories[created.id] = true
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.CategoryMenu -> {
            ActionMenuDialog(
                title = dialog.category.name,
                actions = listOf(
                    MenuAction("Add Topic") { activeDialog = ActiveDialog.AddTopic(dialog.category.id) },
                    MenuAction("Rename") { activeDialog = ActiveDialog.RenameCategory(dialog.category) },
                    MenuAction("Change Color") { activeDialog = ActiveDialog.RecolorCategory(dialog.category) },
                    MenuAction("Delete", isDestructive = true) {
                        activeDialog = ActiveDialog.DeleteCategory(dialog.category)
                    }
                ),
                onDismiss = { activeDialog = null }
            )
        }

        is ActiveDialog.RenameCategory -> {
            NameAndOptionalColorDialog(
                title = "Rename Category",
                initialName = dialog.category.name,
                label = "Category name",
                onDismiss = { activeDialog = null },
                onConfirm = { name, _ ->
                    store.renameCategory(dialog.category.id, name)
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.RecolorCategory -> {
            ColorPickerDialog(
                title = "Category Color",
                currentColor = dialog.category.color,
                onDismiss = { activeDialog = null },
                onSelect = { color ->
                    store.recolorCategory(dialog.category.id, color)
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.DeleteCategory -> {
            ConfirmActionDialog(
                title = "Delete Category",
                message = "Delete \"${dialog.category.name}\" and all of its topics and decks?",
                confirmLabel = "Delete",
                isDestructive = true,
                onDismiss = { activeDialog = null },
                onConfirm = {
                    store.deleteCategory(dialog.category.id)
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.AddTopic -> {
            NameAndOptionalColorDialog(
                title = "New Topic",
                label = "Topic name",
                initialColor = PaletteColors[1],
                confirmLabel = "Create",
                onDismiss = { activeDialog = null },
                onConfirm = { name, color ->
                    val created = store.addTopic(dialog.categoryId, name, color ?: PaletteColors[1])
                    expandedCategories[dialog.categoryId] = true
                    selectedTopicId = created.id
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.TopicMenu -> {
            ActionMenuDialog(
                title = dialog.topic.name,
                actions = listOf(
                    MenuAction("Add Deck") { activeDialog = ActiveDialog.AddDeck(dialog.topic.id) },
                    MenuAction("Rename") { activeDialog = ActiveDialog.RenameTopic(dialog.topic) },
                    MenuAction("Change Color") { activeDialog = ActiveDialog.RecolorTopic(dialog.topic) },
                    MenuAction("Delete", isDestructive = true) {
                        activeDialog = ActiveDialog.DeleteTopic(dialog.topic)
                    }
                ),
                onDismiss = { activeDialog = null }
            )
        }

        is ActiveDialog.RenameTopic -> {
            NameAndOptionalColorDialog(
                title = "Rename Topic",
                initialName = dialog.topic.name,
                label = "Topic name",
                onDismiss = { activeDialog = null },
                onConfirm = { name, _ ->
                    store.renameTopic(dialog.topic.id, name)
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.RecolorTopic -> {
            ColorPickerDialog(
                title = "Topic Color",
                currentColor = dialog.topic.color,
                onDismiss = { activeDialog = null },
                onSelect = { color ->
                    store.recolorTopic(dialog.topic.id, color)
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.DeleteTopic -> {
            ConfirmActionDialog(
                title = "Delete Topic",
                message = "Delete \"${dialog.topic.name}\" and all of its decks?",
                confirmLabel = "Delete",
                isDestructive = true,
                onDismiss = { activeDialog = null },
                onConfirm = {
                    store.deleteTopic(dialog.topic.id)
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.AddDeck -> {
            NameAndOptionalColorDialog(
                title = "New Deck",
                label = "Deck title",
                confirmLabel = "Create",
                onDismiss = { activeDialog = null },
                onConfirm = { name, _ ->
                    store.addDeck(dialog.topicId, name)
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.DeckMenu -> {
            ActionMenuDialog(
                title = dialog.deck.title,
                actions = listOf(
                    MenuAction("Rename") { activeDialog = ActiveDialog.RenameDeck(dialog.deck) },
                    MenuAction("Delete", isDestructive = true) {
                        activeDialog = ActiveDialog.DeleteDeck(dialog.deck)
                    }
                ),
                onDismiss = { activeDialog = null }
            )
        }

        is ActiveDialog.RenameDeck -> {
            NameAndOptionalColorDialog(
                title = "Rename Deck",
                initialName = dialog.deck.title,
                label = "Deck title",
                onDismiss = { activeDialog = null },
                onConfirm = { name, _ ->
                    store.renameDeck(dialog.deck.id, name)
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.DeleteDeck -> {
            ConfirmActionDialog(
                title = "Delete Deck",
                message = "Delete \"${dialog.deck.title}\"?",
                confirmLabel = "Delete",
                isDestructive = true,
                onDismiss = { activeDialog = null },
                onConfirm = {
                    store.deleteDeck(dialog.deck.id)
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.MoveTopicConfirm -> {
            ConfirmActionDialog(
                title = "Move Topic",
                message = "Move \"${dialog.topic.name}\" into \"${dialog.targetCategory.name}\"?",
                confirmLabel = "Move",
                onDismiss = { activeDialog = null },
                onConfirm = {
                    store.moveTopicToCategory(dialog.topic.id, dialog.targetCategory.id)
                    expandedCategories[dialog.targetCategory.id] = true
                    activeDialog = null
                }
            )
        }

        is ActiveDialog.MoveDeckConfirm -> {
            ConfirmActionDialog(
                title = "Move Deck",
                message = "Move \"${dialog.deck.title}\" to topic \"${dialog.targetTopic.name}\"?",
                confirmLabel = "Move",
                onDismiss = { activeDialog = null },
                onConfirm = {
                    store.moveDeckToTopic(dialog.deck.id, dialog.targetTopic.id)
                    activeDialog = null
                }
            )
        }
    }
}
