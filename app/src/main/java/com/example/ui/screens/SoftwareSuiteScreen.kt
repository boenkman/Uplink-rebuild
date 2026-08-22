package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.SoftwareItem
import com.example.model.SoftwareType
import com.example.state.GameUiState
import com.example.ui.theme.TerminalDanger
import com.example.ui.theme.TerminalSuccess

@Composable
fun SoftwareSuiteScreen(
    uiState: GameUiState,
    onRunTool: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val totalRam = uiState.gateway.totalRamMb
    val usedRam = uiState.installedSoftware.filter { it.isRunning }.sumOf { it.ramRequiredMb }
    val freeRam = totalRam - usedRam

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // RAM BUFFER HEADER
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.primary))
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GATEWAY SYSTEM RAM ALLOCATION",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$usedRam / $totalRam MB (${freeRam} MB FREE)",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (freeRam < 4) TerminalDanger else colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { (usedRam.toFloat() / totalRam.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = if (usedRam >= totalRam) TerminalDanger else colorScheme.primary,
                    trackColor = colorScheme.surface
                )
            }
        }

        Text(
            text = "INSTALLED SOFTWARE PACKAGES (${uiState.installedSoftware.size})",
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(uiState.installedSoftware) { software ->
                SoftwareCard(software = software, uiState = uiState)
            }
        }
    }
}

@Composable
fun SoftwareCard(
    software: SoftwareItem,
    uiState: GameUiState
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth().testTag("software_card_${software.id}"),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(if (software.isRunning) colorScheme.primary else colorScheme.outline)
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when (software.type) {
                            SoftwareType.PASSWORD_BREAKER, SoftwareType.DICTIONARY_HACKER -> Icons.Default.Key
                            SoftwareType.DECRYPTER -> Icons.Default.LockOpen
                            SoftwareType.FIREWALL_BYPASSER, SoftwareType.PROXY_BYPASSER, SoftwareType.MONITOR_BYPASSER -> Icons.Default.Security
                            SoftwareType.LOG_DELETER, SoftwareType.LOG_UNDELETER -> Icons.Default.CleaningServices
                            SoftwareType.TRACE_TRACKER -> Icons.Default.GpsFixed
                            SoftwareType.VOICE_ANALYZER -> Icons.Default.Mic
                            else -> Icons.Default.Apps
                        },
                        contentDescription = software.type.displayName,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${software.type.displayName} v${software.version}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "Category: ${software.type.category} | RAM: ${software.ramRequiredMb}MB | Disk: ${software.diskRequiredGb}GB",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (software.isRunning) colorScheme.primary.copy(alpha = 0.2f) else colorScheme.surfaceVariant)
                        .border(1.dp, if (software.isRunning) colorScheme.primary else colorScheme.outline, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (software.isRunning) "EXECUTING" else "STANDBY",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (software.isRunning) colorScheme.primary else colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (software.isRunning || software.progress > 0f) {
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { software.progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = TerminalSuccess,
                    trackColor = colorScheme.surfaceVariant
                )
                if (software.targetDetail.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = software.targetDetail,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.primary
                    )
                }
            }
        }
    }
}
