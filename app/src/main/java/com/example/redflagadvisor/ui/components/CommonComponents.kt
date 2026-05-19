package com.example.redflagadvisor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.redflagadvisor.domain.model.HealthIndex
import com.example.redflagadvisor.domain.model.SignalType
import com.example.redflagadvisor.ui.theme.SignalGreen
import com.example.redflagadvisor.ui.theme.SignalGreenDark
import com.example.redflagadvisor.ui.theme.SignalRed
import com.example.redflagadvisor.ui.theme.SignalRedDark
import com.example.redflagadvisor.ui.theme.SignalYellow
import com.example.redflagadvisor.ui.theme.SignalYellowDark

fun signalColor(signal: SignalType): Color = when (signal) {
    SignalType.RED -> SignalRed
    SignalType.YELLOW -> SignalYellow
    SignalType.GREEN -> SignalGreen
}

fun signalEmoji(signal: SignalType): String = when (signal) {
    SignalType.RED -> "🔴"
    SignalType.YELLOW -> "🟡"
    SignalType.GREEN -> "🟢"
}

fun healthColor(health: HealthIndex): Color = when (health) {
    HealthIndex.GREEN -> SignalGreenDark
    HealthIndex.YELLOW -> SignalYellowDark
    HealthIndex.RED -> SignalRedDark
}

fun healthEmoji(health: HealthIndex): String = when (health) {
    HealthIndex.GREEN -> "🟢"
    HealthIndex.YELLOW -> "🟡"
    HealthIndex.RED -> "🔴"
}

@Composable
fun SignalBadge(signal: SignalType, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = signalColor(signal).copy(alpha = 0.25f),
    ) {
        Text(
            text = "${signalEmoji(signal)} ${signal.name.lowercase()}",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
fun RatingDisplay(rating: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < rating) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription = null,
                tint = SignalYellowDark,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun RatingPicker(rating: Int, onRatingChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        repeat(5) { index ->
            val value = index + 1
            IconButton(onClick = { onRatingChange(value) }) {
                Icon(
                    imageVector = if (value <= rating) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = "Rating $value",
                    tint = SignalYellowDark,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagFlow(
    tags: List<String>,
    modifier: Modifier = Modifier,
    selected: Set<String> = emptySet(),
    onToggle: ((String) -> Unit)? = null,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        tags.forEach { tag ->
            if (onToggle != null) {
                FilterChip(
                    selected = tag in selected,
                    onClick = { onToggle(tag) },
                    label = { Text(tag) },
                )
            } else {
                AssistChip(onClick = {}, label = { Text(tag) }, enabled = false)
            }
        }
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun HealthBadge(health: HealthIndex) {
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(healthColor(health)),
    )
}
