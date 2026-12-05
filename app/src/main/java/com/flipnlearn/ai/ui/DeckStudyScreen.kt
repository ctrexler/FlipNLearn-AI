package com.flipnlearn.ai.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.flipnlearn.ai.model.Deck
import com.flipnlearn.ai.model.Flashcard
import com.flipnlearn.ai.ui.components.IndexCardFace
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckStudyScreen(
    deck: Deck,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val cards = deck.cards
    var currentIndex by remember(deck.id) { mutableIntStateOf(0) }
    var isFlipped by remember(deck.id) { mutableStateOf(false) }

    val flipRotation = remember(deck.id) { Animatable(0f) }

    LaunchedEffect(currentIndex) {
        isFlipped = false
        flipRotation.snapTo(0f)
    }

    val dragOffsetX = remember(deck.id) { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to decks"
                        )
                    }
                },
                title = {
                    Text(
                        text = deck.title,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    if (cards.isNotEmpty()) {
                        Text(
                            text = "${currentIndex + 1} / ${cards.size}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (cards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("This deck has no cards yet.")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds()
                    .pointerInput(currentIndex, cards.size) {
                        val widthPx = size.width.toFloat()
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    val target = dragOffsetX.value + dragAmount
                                    val clamped = when {
                                        currentIndex == 0 && target > 0f -> target * 0.25f
                                        currentIndex == cards.lastIndex && target < 0f -> target * 0.25f
                                        else -> target
                                    }
                                    dragOffsetX.snapTo(clamped)
                                }
                            },
                            onDragEnd = {
                                scope.launch {
                                    val offset = dragOffsetX.value
                                    val threshold = widthPx * 0.25f
                                    when {
                                        offset < -threshold && currentIndex < cards.lastIndex -> {
                                            dragOffsetX.animateTo(-widthPx, tween(200))
                                            currentIndex += 1
                                            dragOffsetX.snapTo(0f)
                                        }
                                        offset > threshold && currentIndex > 0 -> {
                                            dragOffsetX.animateTo(widthPx, tween(200))
                                            currentIndex -= 1
                                            dragOffsetX.snapTo(0f)
                                        }
                                        else -> {
                                            dragOffsetX.animateTo(0f, tween(200))
                                        }
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragOffsetX.animateTo(0f, tween(200))
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val offsetPx = dragOffsetX.value

                // Incoming card from the right when swiping left
                if (offsetPx < 0f && currentIndex < cards.lastIndex) {
                    StudyCardContainer(
                        card = cards[currentIndex + 1],
                        flipAngle = 0f,
                        onTap = {},
                        modifier = Modifier
                            .offset { IntOffset((offsetPx + widthPx).roundToInt(), 0) }
                            .padding(horizontal = 24.dp)
                    )
                }

                // Incoming card from the left when swiping right
                if (offsetPx > 0f && currentIndex > 0) {
                    StudyCardContainer(
                        card = cards[currentIndex - 1],
                        flipAngle = 0f,
                        onTap = {},
                        modifier = Modifier
                            .offset { IntOffset((offsetPx - widthPx).roundToInt(), 0) }
                            .padding(horizontal = 24.dp)
                    )
                }

                // Active card
                StudyCardContainer(
                    card = cards[currentIndex],
                    flipAngle = flipRotation.value,
                    onTap = {
                        if (abs(dragOffsetX.value) < 8f) {
                            isFlipped = !isFlipped
                            scope.launch {
                                flipRotation.animateTo(
                                    targetValue = if (isFlipped) 180f else 0f,
                                    animationSpec = tween(durationMillis = 250)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .offset { IntOffset(offsetPx.roundToInt(), 0) }
                        .padding(horizontal = 24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Tap card to flip  •  Swipe to change card",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StudyCardContainer(
    card: Flashcard,
    flipAngle: Float,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.55f)
            .graphicsLayer {
                rotationX = flipAngle
                cameraDistance = 12f * density
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onTap
            )
    ) {
        if (flipAngle <= 90f) {
            IndexCardFace(
                text = card.front,
                isBackSide = false,
                isCompact = false,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            IndexCardFace(
                text = card.back,
                isBackSide = true,
                isCompact = false,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationX = 180f
                    }
            )
        }
    }
}
