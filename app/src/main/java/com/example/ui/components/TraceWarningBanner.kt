package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.state.TraceState
import com.example.ui.theme.TerminalDanger
import com.example.ui.theme.TerminalWarning

@Composable
fun TraceWarningBanner(
    trace: TraceState,
    onDisconnect: () -> Unit
) {
    if (!trace.isActive) return

    val infiniteTransition = rememberInfiniteTransition(label = "tracePulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val isHighRisk = trace.tracePercentage > 0.65f
    val bannerColor = if (isHighRisk) TerminalDanger else TerminalWarning

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(bannerColor.copy(alpha = 0.2f * pulseAlpha))
            .border(1.dp, bannerColor.copy(alpha = pulseAlpha), RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Active Trace Warning",
                tint = bannerColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "ACTIVE TRACE DETECTED: ${(trace.tracePercentage * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = bannerColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Origin: ${trace.targetNodeName} | Remaining: ${trace.remainingSeconds.toInt()}s",
                    style = MaterialTheme.typography.labelSmall,
                    color = bannerColor.copy(alpha = 0.9f)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = onDisconnect,
            colors = ButtonDefaults.buttonColors(
                containerColor = TerminalDanger,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.testTag("emergency_abort_btn")
        ) {
            Text(
                text = "ABORT LINK",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
