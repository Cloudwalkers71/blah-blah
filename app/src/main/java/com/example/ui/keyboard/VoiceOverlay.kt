package com.example.ui.keyboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SupportedLanguage
import com.example.engine.VoiceState
import com.example.ui.theme.LocalGlossTheme

@Composable
fun VoiceOverlay(
    voiceState: VoiceState,
    rmsLevel: Float,
    language: SupportedLanguage,
    ecoMode: Boolean,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalGlossTheme.current
    val smoothLevel by animateFloatAsState(
        targetValue = if (voiceState is VoiceState.Listening || voiceState is VoiceState.Partial) {
            rmsLevel.coerceIn(0.1f, 1f)
        } else 0.08f,
        animationSpec = tween(durationMillis = if (ecoMode) 40 else 90),
        label = "voiceRms"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Voice · ${language.nativeName}",
                style = MaterialTheme.typography.labelLarge,
                color = theme.primary
            )
            IconButton(
                onClick = onCancel,
                modifier = Modifier.testTag("voice_close_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close_panel),
                    tint = theme.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Neon waveform bars
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(54.dp)
        ) {
            val weights = listOf(0.45f, 0.72f, 1.0f, 0.85f, 0.6f, 0.92f, 0.5f)
            weights.forEachIndexed { idx, w ->
                val barHeight = (10f + 42f * smoothLevel * w).dp
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(barHeight)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    if (idx % 2 == 0) theme.primary else theme.secondary,
                                    theme.rimEnd
                                )
                            )
                        )
                )
            }
        }

        val statusText = when (voiceState) {
            VoiceState.Idle -> "Tap mic to speak"
            VoiceState.Listening -> "Listening…"
            is VoiceState.Partial -> voiceState.text
            is VoiceState.Error -> voiceState.message
        }
        Text(
            text = statusText,
            style = MaterialTheme.typography.bodyMedium,
            color = if (voiceState is VoiceState.Error) theme.danger else theme.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        IconButton(
            onClick = if (voiceState is VoiceState.Error) onRetry else onCancel,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(theme.primary.copy(alpha = 0.25f), theme.secondary.copy(alpha = 0.25f)))
                )
                .border(1.5.dp, theme.primary, CircleShape)
                .testTag("voice_action_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Mic,
                contentDescription = stringResource(R.string.cd_voice_typing),
                tint = theme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
