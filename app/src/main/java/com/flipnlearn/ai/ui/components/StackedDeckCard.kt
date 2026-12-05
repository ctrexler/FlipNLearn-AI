package com.flipnlearn.ai.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.flipnlearn.ai.model.Deck

/**
 * Renders a deck with its title above (left-aligned), a 3-card squared index stack
 * matching the full study card aspect ratio (1.55f), and the card count below (right-aligned).
 */
@Composable
fun StackedDeckCard(
    deck: Deck,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    stackModifier: Modifier = Modifier
) {
    val step = 6.dp
    val firstThree = listOf(
        deck.cards.getOrNull(0)?.front.orEmpty(),
        deck.cards.getOrNull(1)?.front.orEmpty(),
        deck.cards.getOrNull(2)?.front.orEmpty()
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = deck.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Reserve space for the 2 cards behind stepping up and to the right.
        Box(
            modifier = stackModifier
                .fillMaxWidth()
                .padding(top = step * 2, end = step * 2)
        ) {
            // 3rd card (furthest back: up and to the right)
            IndexCardFace(
                text = firstThree[2],
                isCompact = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.55f)
                    .offset(x = step * 2, y = -step * 2)
            )

            // 2nd card (middle)
            IndexCardFace(
                text = firstThree[1],
                isCompact = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.55f)
                    .offset(x = step, y = -step)
            )

            // 1st card (front/top, interactive)
            IndexCardFace(
                text = firstThree[0],
                isCompact = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.55f)
                    .pointerInput(deck.id) {
                        detectTapGestures(onTap = { onClick() })
                    }
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        val countLabel = if (deck.cardCount == 1) "1 card" else "${deck.cardCount} cards"
        Text(
            text = countLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.End)
        )
    }
}
