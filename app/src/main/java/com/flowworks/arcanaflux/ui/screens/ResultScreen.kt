package com.flowworks.arcanaflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.Dp
import com.flowworks.arcanaflux.ui.components.CardDisplay
import com.flowworks.arcanaflux.domain.model.DrawnCard
import com.flowworks.arcanaflux.ui.components.StyledButton
import com.flowworks.arcanaflux.ui.theme.LocalSpacing
import com.flowworks.arcanaflux.ui.theme.TarotSpacing
import com.flowworks.arcanaflux.ui.theme.PreviewConstants
import com.flowworks.arcanaflux.ui.theme.SimpleTarotTheme

@Composable
fun ResultsScreen(
    modifier: Modifier = Modifier,
    isLandscape: Boolean = false,
    cards : List<DrawnCard>,
    isSaved: Boolean = false,
    allCardsRevealed: Boolean = false,
    onSave: () -> Unit = {},
    onReveal: (index: Int) -> Unit = {},
    onCardClick: (DrawnCard) -> Unit = {}) {
    val spacing = LocalSpacing.current
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            cardItems(cards, isLandscape, null, onReveal, onCardClick)
            item {
                SaveButton(
                    isLandscape = isLandscape,
                    spacing = spacing,
                    isSaved = isSaved,
                    allCardsRevealed = allCardsRevealed,
                    onSave = onSave
                )
            }
        }
    }
}

@Composable
fun ResultScreenTopAppBar(
    modifier: Modifier = Modifier,
    cardCount: Int = 1,
    onBack: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = if (cardCount == 1) "Your Card" else "Your Spread",
                color = MaterialTheme . colorScheme . onBackground,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back")
            }
        }
    )
}

@Composable
fun CardsDisplay(
    isLandscape: Boolean = false,
    spacing: TarotSpacing = LocalSpacing.current,
    cards: List<DrawnCard>,
    cardHeight: Dp? = null,
    onReveal: (index: Int) -> Unit = {},
    onCardClick: (DrawnCard) -> Unit = {}) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
        contentPadding = PaddingValues(vertical = spacing.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        cardItems(cards, isLandscape, cardHeight, onReveal, onCardClick)
    }
}

private fun LazyListScope.cardItems(
    cards: List<DrawnCard>,
    isLandscape: Boolean,
    cardHeight: Dp? = null,
    onReveal: (Int) -> Unit,
    onCardClick: (DrawnCard) -> Unit
) {
    itemsIndexed(
        items = cards,
        key = { _, card -> card.card.name }
    ) { index, card ->
        val modifier = if (cardHeight != null) {
            Modifier.height(cardHeight)
        } else {
            if (isLandscape) {
                Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
            } else {
                Modifier
                    .widthIn(max = 220.dp)
                    .fillMaxWidth()
            }
        }

        CardDisplay(
            modifier = modifier,
            isLandscape = isLandscape,
            drawnCard = card,
            onReveal = { onReveal(index) },
            onCardClick = onCardClick
        )
    }
}

@Composable
fun SaveButton(
    isLandscape: Boolean = false,
    spacing: TarotSpacing = LocalSpacing.current,
    isSaved: Boolean,
    allCardsRevealed: Boolean,
    onSave: () -> Unit = {}) {
    StyledButton(
        isLandscape = isLandscape,
        text = if (isSaved) "Saved" else "Save Reading",
        style = MaterialTheme.typography.bodyMedium,
        spacing = spacing,
        enabled = allCardsRevealed && !isSaved,
        displayIcon = isSaved,
        icon = Icons.Default.Check,
        onClick = onSave
    )
}

@Preview(showBackground = true)
@PreviewScreenSizes
@Composable
fun CardsDisplayLandscapePreview() {
    SimpleTarotTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CardsDisplay(
                isLandscape = true,
                cards = PreviewConstants.tarotCards)
        }
    }
}

@Preview(showBackground = true)
@PreviewScreenSizes
@Composable
fun CardsDisplayPortraitPreview() {
    SimpleTarotTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CardsDisplay(
                isLandscape = false,
                cards = PreviewConstants.tarotCards)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SaveButtonPreview() {
    SimpleTarotTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            SaveButton(isSaved = false, allCardsRevealed = true)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ResultsScreenPreview() {
    SimpleTarotTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            ResultsScreen(cards = PreviewConstants.tarotCards)
        }
    }
}