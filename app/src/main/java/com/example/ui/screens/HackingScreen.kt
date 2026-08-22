package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Mission
import com.example.model.MissionStatus
import com.example.model.SoftwareType
import com.example.state.GameUiState
import com.example.ui.theme.TerminalDanger
import com.example.ui.theme.TerminalSuccess
import com.example.ui.theme.TerminalWarning

/**
 * Base game engine HackingScreen composable.
 * Features:
 * - Real-time terminal-like text interface with command history & auto-scroll
 * - Player credit balance & ledger tracking HUD
 * - Live mission status manager (Active, Available, Completed, Failed contracts)
 * - Remote host hacking controls & quick command execution
 */
@Composable
fun HackingScreen(
    uiState: GameUiState,
    onExecuteCommand: (String) -> Unit,
    onAcceptMission: (String) -> Unit,
    onStartCrack: (String) -> Unit,
    onStartFirewallBypass: (String) -> Unit,
    onStartProxyBypass: (String) -> Unit,
    onStartMonitorBypass: (String) -> Unit,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    var selectedPanel by remember { mutableStateOf(0) } // 0: Terminal, 1: Mission Status, 2: Financial Ledger

    val connectedNode = uiState.nodes.find { it.id == uiState.connectedNodeId }
    val activeMissions = uiState.missions.filter { it.status == MissionStatus.ACCEPTED }
    val availableMissions = uiState.missions.filter { it.status == MissionStatus.AVAILABLE }
    val completedMissions = uiState.missions.filter { it.status == MissionStatus.COMPLETED }

    LaunchedEffect(uiState.terminalHistory.size) {
        if (uiState.terminalHistory.isNotEmpty()) {
            listState.animateScrollToItem(uiState.terminalHistory.size - 1)
        }
    }

    val quickCommands = listOf(
        "help", "balance", "missions", "status", "scan", "crack", "bypass fw", "bypass prx", "ls", "disconnect", "clear"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TOP HUD: Credit Balance & Mission Status Overview
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hacking_hud_card"),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Credit Balance Indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = "Credits",
                        tint = TerminalSuccess,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "CREDIT BALANCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${uiState.agent.credits} c",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TerminalSuccess,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Active Mission Status Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = "Missions",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "ACTIVE CONTRACTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${activeMissions.size} In Progress (${completedMissions.size} Done)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Connection & Trace Telemetry
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (connectedNode != null) Icons.Default.Sensors else Icons.Default.SensorsOff,
                        contentDescription = "Link Status",
                        tint = if (connectedNode != null) TerminalDanger else colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "LINK STATUS",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = connectedNode?.name ?: "OFFLINE",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (connectedNode != null) colorScheme.primary else colorScheme.outline,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // NAVIGATION SWITCHER TABS (Terminal | Mission Status | Financial Ledger)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val panelTabs = listOf("TERMINAL INTERFACE", "MISSION STATUS (${activeMissions.size})", "CREDIT LEDGER")
            panelTabs.forEachIndexed { index, title ->
                val isSelected = selectedPanel == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSelected) colorScheme.primary else colorScheme.surface)
                        .border(1.dp, if (isSelected) colorScheme.primary else colorScheme.outline, RoundedCornerShape(4.dp))
                        .clickable { selectedPanel = index }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // MAIN CONTENT SWITCHER
        when (selectedPanel) {
            0 -> {
                // TERMINAL INTERFACE PANEL
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Quick command shortcut chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickCommands.forEach { cmd ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(colorScheme.surfaceVariant)
                                    .border(1.dp, colorScheme.outline, RoundedCornerShape(3.dp))
                                    .clickable { onExecuteCommand(cmd) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = cmd,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.primary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Terminal Output Display
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("hacking_terminal_output"),
                        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item {
                                Text(
                                    text = "UPLINK OS v4.20 TERMINAL INTERFACE READY.\nType 'help' for command manual or 'missions' to check contracts.\nType 'balance' for credit balance ledger.",
                                    color = colorScheme.outline,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                                Divider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    color = colorScheme.outline.copy(alpha = 0.3f)
                                )
                            }

                            items(uiState.terminalHistory) { entry ->
                                Column {
                                    Text(
                                        text = "agent@uplink-rig:~$ ${entry.command}",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = colorScheme.primary
                                    )
                                    Text(
                                        text = entry.output,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = if (entry.isError) TerminalDanger else colorScheme.onSurface,
                                        modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Terminal Input Prompt
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hacking_terminal_input"),
                            placeholder = {
                                Text(
                                    "Enter command (e.g. balance, missions, scan, crack)...",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp
                                )
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = colorScheme.primary
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colorScheme.primary,
                                unfocusedBorderColor = colorScheme.outline
                            )
                        )

                        Button(
                            onClick = {
                                if (inputText.isNotBlank()) {
                                    onExecuteCommand(inputText)
                                    inputText = ""
                                }
                            },
                            modifier = Modifier.testTag("hacking_terminal_submit_btn"),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Execute")
                        }
                    }
                }
            }

            1 -> {
                // MISSION STATUS MANAGER PANEL
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("hacking_mission_status_panel"),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Text(
                                text = "CONTRACT & MISSION STATUS MANAGER",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Current Agent Rating: ${uiState.agent.rating.title} (${uiState.agent.ratingPoints} rating points)",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                fontFamily = FontFamily.Monospace
                            )
                            Divider(
                                modifier = Modifier.padding(vertical = 6.dp),
                                color = colorScheme.outline.copy(alpha = 0.4f)
                            )
                        }

                        // Active Accepted Missions
                        if (activeMissions.isNotEmpty()) {
                            item {
                                Text(
                                    text = ">> IN PROGRESS CONTRACTS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TerminalWarning,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            items(activeMissions) { mission ->
                                MissionCardItem(
                                    mission = mission,
                                    onAccept = null,
                                    colorScheme = colorScheme
                                )
                            }
                        }

                        // Available Missions
                        item {
                            Text(
                                text = ">> AVAILABLE CONTRACTS (${availableMissions.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        if (availableMissions.isEmpty()) {
                            item {
                                Text(
                                    text = "No additional contracts available on SubEther newsfeed.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.outline,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        } else {
                            items(availableMissions) { mission ->
                                MissionCardItem(
                                    mission = mission,
                                    onAccept = { onAcceptMission(mission.id) },
                                    colorScheme = colorScheme
                                )
                            }
                        }

                        // Completed Missions
                        if (completedMissions.isNotEmpty()) {
                            item {
                                Text(
                                    text = ">> COMPLETED CONTRACTS (${completedMissions.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TerminalSuccess,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            items(completedMissions) { mission ->
                                MissionCardItem(
                                    mission = mission,
                                    onAccept = null,
                                    colorScheme = colorScheme
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                // CREDIT BALANCE & FINANCIAL LEDGER
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("hacking_credit_ledger_panel"),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "FINANCIAL LEDGER & AGENT ACCOUNT",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary,
                            fontFamily = FontFamily.Monospace
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Primary Uplink Account:", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                    Text("ACC-904128", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colorScheme.primary)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Current Credit Balance:", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                    Text("${uiState.agent.credits} Credits", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TerminalSuccess)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Successful Operations:", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                    Text("${uiState.agent.successfulMissionsCount} Contracts", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Accounts Compromised:", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                    Text("${uiState.agent.accountsHackedCount} Hosts", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                }
                            }
                        }

                        Text(
                            text = "GATEWAY HARDWARE ALLOCATION",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary,
                            fontFamily = FontFamily.Monospace
                        )

                        Text(
                            text = "CPU: ${uiState.gateway.cpuName} (${uiState.gateway.cpuSpeedMhz} MHz)\nRAM: ${uiState.gateway.totalRamMb} MB Memory\nDisk Storage: ${uiState.gateway.totalStorageGb} GB\nModem Relay: ${uiState.gateway.modemName} (${uiState.gateway.modemSpeedGbps} Gbps)",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionCardItem(
    mission: Mission,
    onAccept: (() -> Unit)?,
    colorScheme: ColorScheme
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (mission.status) {
                MissionStatus.ACCEPTED -> colorScheme.primary.copy(alpha = 0.1f)
                MissionStatus.COMPLETED -> TerminalSuccess.copy(alpha = 0.08f)
                MissionStatus.FAILED -> TerminalDanger.copy(alpha = 0.08f)
                MissionStatus.AVAILABLE -> colorScheme.surfaceVariant
            }
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                when (mission.status) {
                    MissionStatus.ACCEPTED -> colorScheme.primary
                    MissionStatus.COMPLETED -> TerminalSuccess
                    MissionStatus.FAILED -> TerminalDanger
                    MissionStatus.AVAILABLE -> colorScheme.outline
                }
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mission.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = colorScheme.primary
                )
                Text(
                    text = "[${mission.status.name}]",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = when (mission.status) {
                        MissionStatus.ACCEPTED -> TerminalWarning
                        MissionStatus.COMPLETED -> TerminalSuccess
                        MissionStatus.FAILED -> TerminalDanger
                        MissionStatus.AVAILABLE -> colorScheme.outline
                    }
                )
            }

            Text(
                text = "Employer: ${mission.employer} | Target: ${mission.targetNodeId}",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp
            )

            Text(
                text = mission.description,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurface,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bounty: ${mission.rewardCredits} Credits (+${mission.ratingReward} pts)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TerminalSuccess,
                    fontFamily = FontFamily.Monospace
                )

                if (onAccept != null && mission.status == MissionStatus.AVAILABLE) {
                    Button(
                        onClick = onAccept,
                        shape = RoundedCornerShape(3.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("ACCEPT CONTRACT", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}
