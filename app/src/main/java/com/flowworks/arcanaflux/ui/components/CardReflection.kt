package com.flowworks.arcanaflux.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowworks.arcanaflux.domain.model.DrawnCard
import com.flowworks.arcanaflux.domain.model.getReflection
import com.flowworks.arcanaflux.ui.theme.LocalSpacing
import com.flowworks.arcanaflux.ui.theme.PreviewConstants
import com.flowworks.arcanaflux.ui.theme.SimpleTarotTheme
import com.flowworks.arcanaflux.ui.theme.TarotSpacing

@Composable
fun CardReflection(
    drawnCard: DrawnCard,
    modifier: Modifier = Modifier,
    spacing: TarotSpacing = LocalSpacing.current
) {
    val reflection = drawnCard.getReflection()
    if (reflection.isBlank()) return

    val containerColor = MaterialTheme.colorScheme.surfaceVariant
        .copy(alpha = 0.5f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        tonalElevation = 1.dp
    ) {
        CardReflectionContent(
            reflection = reflection,
            spacing = spacing
        )
    }
}

@Composable
private fun CardReflectionContent(
    reflection: String = "",
    spacing: TarotSpacing = LocalSpacing.current
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(spacing.medium)
    ) {
        CardReflectionHeader(spacing = spacing)
        Spacer(modifier = Modifier.height(spacing.small))
        CardReflectionText(reflection = reflection)
    }
}

@Composable
private fun CardReflectionHeader(
    spacing: TarotSpacing = LocalSpacing.current
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.surfaceTint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(spacing.small))
        Text(
            text = "Reflection",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun CardReflectionText(
    reflection: String = ""
) {
    Text(
        text = reflection,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontStyle = FontStyle.Italic,
            lineHeight = 22.sp
        ),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Start
    )
}

@Preview(showBackground = true)
@Composable
fun CardReflectionHeaderPreview() {
    SimpleTarotTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CardReflectionHeader()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CardReflectionTextPreview() {
    SimpleTarotTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CardReflectionText(
                reflection = PreviewConstants.drawnCard.getReflection())
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CardReflectionContentPreview() {
    SimpleTarotTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CardReflectionContent(
                reflection = PreviewConstants.drawnCard.getReflection())
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CardReflectionPreview() {
    SimpleTarotTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CardReflection(drawnCard = PreviewConstants.drawnCard)
        }
    }
}
