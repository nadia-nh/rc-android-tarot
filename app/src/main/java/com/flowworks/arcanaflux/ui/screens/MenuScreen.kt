package com.flowworks.arcanaflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowworks.arcanaflux.domain.model.DrawnCard
import com.flowworks.arcanaflux.ui.components.CardDisplay
import com.flowworks.arcanaflux.ui.theme.LocalSpacing
import com.flowworks.arcanaflux.ui.theme.PreviewConstants
import com.flowworks.arcanaflux.ui.theme.SimpleTarotTheme
import com.flowworks.arcanaflux.ui.theme.TarotSpacing
import com.flowworks.arcanaflux.util.DateUtils

@Composable
fun MenuScreen(
    modifier: Modifier = Modifier,
    isLandscape: Boolean = false,
    dailySpread: List<DrawnCard> = emptyList(),
    onCardClick: (DrawnCard) -> Unit = {}) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(LocalSpacing.current.medium),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MenuScreenDailySpread(
                spacing = LocalSpacing.current,
                isLandscape = isLandscape,
                dailySpread = dailySpread,
                onCardClick = onCardClick
            )
        }
    }
}

@Composable
fun MenuScreenDailySpread(
    spacing: TarotSpacing = LocalSpacing.current,
    isLandscape: Boolean = false,
    dailySpread: List<DrawnCard> = listOf(),
    onCardClick: (DrawnCard) -> Unit = {}
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (dailySpread.isNotEmpty()) {
            Text(
                text = "Your Daily Card",
                style = MaterialTheme.typography.titleMedium
                    .copy(fontSize = 32.sp, fontStyle = FontStyle.Italic),
            )
            Spacer(modifier = Modifier.height(spacing.large))
            Text(
                text = DateUtils.getTodayDate(),
                style = MaterialTheme.typography.titleMedium
                    .copy(color = Color.Gray),
            )
            Spacer(modifier = Modifier.height(spacing.medium))
            dailySpread.forEach { card ->
                CardDisplay(
                    modifier = if (isLandscape) {
                        Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                    } else {
                        Modifier
                            .widthIn(max = 220.dp)
                            .fillMaxWidth()
                    },
                    isLandscape = isLandscape,
                    drawnCard = card,
                    onCardClick = onCardClick
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MenuScreenDailySpreadPreview() {
    SimpleTarotTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
        MenuScreenDailySpread(
            dailySpread = listOf(PreviewConstants.drawnCard),
        )
            }
    }
}

@Preview(showBackground = true)
@Composable
fun MenuScreenPreview() {
    SimpleTarotTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            MenuScreen(
                dailySpread = listOf(PreviewConstants.drawnCard),
            )
        }
    }
}