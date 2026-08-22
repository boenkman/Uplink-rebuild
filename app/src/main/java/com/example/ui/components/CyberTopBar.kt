package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ThemeMode
import com.example.state.GameUiState
import com.example.ui.theme.TerminalDanger
import com.example.ui.theme.TerminalWarning
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CyberTopBar(
    uiState: GameUiState,
    onTimeMultiplierChange: (Int) -> Unit,
    onToggleSound: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onDisconnect: () -> Unit
) {
    var showThemeMenu by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme
    val dateStr = remember(uiState.agent.inGameSeconds) {
        val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.US)
        sdf.format(Date(uiState.agent.inGameSeconds * 1000))
    }

    val usedRam = uiState.installedSoftware.filter { it.isRunning }.sumOf { it.ramRequiredMb }
    val usedDisk = uiState.localFiles.sumOf { it.sizeGb }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surface)
            .border(width = 1.dp, color = colorScheme.outline)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Agent Alias & Clock
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (uiState.connectedNodeId != null) TerminalDanger else colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "AGENT ${uiState.agent.alias.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            // Center: Speed buttons (0x, 1x, 2x, 4x)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(colorScheme.surfaceVariant)
                    .padding(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(0 to "PAUSE", 1 to "1x", 2 to "2x", 4 to "4x").forEach { (speed, label) ->
                    val isSelected = uiState.timeMultiplier == speed
                    Box(
                        modifier = Modifier
                            .testTag("speed_btn_$speed")
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) colorScheme.primary else Color.Transparent)
                            .clickable { onTimeMultiplierChange(speed) }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Right: Credits & Utilities
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Bank Credits
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${uiState.agent.credits} C",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = uiState.agent.rating.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Sound Mute Toggle
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.size(32.dp).testTag("sound_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (uiState.isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "Sound Toggle",
                        tint = if (uiState.isMuted) colorScheme.onSurfaceVariant else colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Theme Palette Selector
                Box {
                    IconButton(
                        onClick = { showThemeMenu = true },
                        modifier = Modifier.size(32.dp).testTag("theme_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Change Theme",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showThemeMenu,
                        onDismissRequest = { showThemeMenu = false },
                        modifier = Modifier.background(colorScheme.surface)
                    ) {
                        ThemeMode.values().forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode.title, style = MaterialTheme.typography.bodyMedium) },
                                onClick = {
                                    onThemeChange(mode)
                                    showThemeMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Sub Telemetry Header (CPU, RAM, DISK, POLICE HEAT)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CPU: ${uiState.gateway.cpuSpeedMhz}MHz | RAM: ${usedRam}/${uiState.gateway.totalRamMb}MB | DISK: ${usedDisk}/${uiState.gateway.totalStorageGb}GB",
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )

            // Police passive heat meter
            if (uiState.agent.passiveTraceHeat > 0.05f) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "HEAT: ${(uiState.agent.passiveTraceHeat * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (uiState.agent.passiveTraceHeat > 0.6f) TerminalDanger else TerminalWarning,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Status banner if present
        if (!uiState.statusMessage.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "> ${uiState.statusMessage}",
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.primary,
                maxLines = 1
            )
        }
    }
}
