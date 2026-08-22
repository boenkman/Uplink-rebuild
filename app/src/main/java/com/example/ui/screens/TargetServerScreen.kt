package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.model.*
import com.example.state.GameUiState
import com.example.ui.theme.TerminalDanger
import com.example.ui.theme.TerminalSuccess
import com.example.ui.theme.TerminalWarning

enum class ServerTab {
    FILES, LOGS, ACADEMIC_RECORDS, CRIMINAL_RECORDS, BANK_ACCOUNTS
}

@Composable
fun TargetServerScreen(
    uiState: GameUiState,
    onPasswordCrack: (String) -> Unit,
    onFirewallBypass: (String) -> Unit,
    onProxyBypass: (String) -> Unit,
    onMonitorBypass: (String) -> Unit,
    onCopyFile: (String, VirtualFile) -> Unit,
    onDeleteFile: (String, String) -> Unit,
    onScrubLog: (String, String) -> Unit,
    onModifyAcademic: (String, String, String, Double, String) -> Unit,
    onModifyCriminal: (String, String, String, Boolean) -> Unit,
    onTransferBank: (String, String, Long) -> Unit,
    onDisconnect: () -> Unit,
    onGoToMap: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val connectedId = uiState.connectedNodeId
    val connectedNode = uiState.nodes.find { it.id == connectedId }

    if (connectedNode == null) {
        // Idle Standby Screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SignalCellularOff,
                    contentDescription = "No Uplink",
                    tint = colorScheme.outline,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = "NO UPLINK ESTABLISHED",
                    style = MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select a target host from the Cyber Map & Grid to establish a connection link.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Button(
                    onClick = onGoToMap,
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                    modifier = Modifier.testTag("goto_map_btn")
                ) {
                    Icon(Icons.Default.Public, contentDescription = "Open Map", tint = colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("OPEN CYBER MAP", color = colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        return
    }

    var activeServerTab by remember(connectedNode.id) {
        mutableStateOf(
            when {
                connectedNode.academicRecords.isNotEmpty() -> ServerTab.ACADEMIC_RECORDS
                connectedNode.criminalRecords.isNotEmpty() -> ServerTab.CRIMINAL_RECORDS
                connectedNode.bankAccounts.isNotEmpty() -> ServerTab.BANK_ACCOUNTS
                else -> ServerTab.FILES
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TOP SERVER HEADER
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
                    Column {
                        Text(
                            text = connectedNode.name.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "IP: ${connectedNode.ip} | Sec Level: ${connectedNode.securityLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = onDisconnect,
                        colors = ButtonDefaults.buttonColors(containerColor = TerminalDanger),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("server_disconnect_btn")
                    ) {
                        Text("DISCONNECT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // SECURITY STATUS & CRACK CONTROLS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Password Cracker Button
                    val isCracked = connectedNode.isPasswordCracked
                    OutlinedButton(
                        onClick = { onPasswordCrack(connectedNode.id) },
                        enabled = !isCracked,
                        modifier = Modifier.weight(1f).testTag("crack_password_btn"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (isCracked) TerminalSuccess else colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = if (isCracked) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = "Password",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isCracked) "CRACKED" else "CRACK PW",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp
                        )
                    }

                    // Firewall Bypasser
                    if (connectedNode.hasFirewall) {
                        OutlinedButton(
                            onClick = { onFirewallBypass(connectedNode.id) },
                            enabled = !connectedNode.firewallBypassed,
                            modifier = Modifier.weight(1f).testTag("bypass_fw_btn"),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (connectedNode.firewallBypassed) TerminalSuccess else TerminalWarning
                            )
                        ) {
                            Text(
                                text = if (connectedNode.firewallBypassed) "FW: OK" else "BYPASS FW",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp
                            )
                        }
                    }

                    // Proxy Bypasser
                    if (connectedNode.hasProxy) {
                        OutlinedButton(
                            onClick = { onProxyBypass(connectedNode.id) },
                            enabled = !connectedNode.proxyBypassed,
                            modifier = Modifier.weight(1f).testTag("bypass_proxy_btn"),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (connectedNode.proxyBypassed) TerminalSuccess else TerminalWarning
                            )
                        ) {
                            Text(
                                text = if (connectedNode.proxyBypassed) "PRX: OK" else "BYPASS PRX",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp
                            )
                        }
                    }

                    // Monitor Bypasser
                    if (connectedNode.hasMonitor) {
                        OutlinedButton(
                            onClick = { onMonitorBypass(connectedNode.id) },
                            enabled = !connectedNode.monitorBypassed,
                            modifier = Modifier.weight(1f).testTag("bypass_monitor_btn"),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (connectedNode.monitorBypassed) TerminalSuccess else TerminalDanger
                            )
                        ) {
                            Text(
                                text = if (connectedNode.monitorBypassed) "MON: OK" else "BYPASS MON",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // SERVER NAVIGATION SUB-TABS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val availableTabs = mutableListOf<Pair<ServerTab, String>>()
            availableTabs.add(ServerTab.FILES to "FILES (${connectedNode.files.size})")
            availableTabs.add(ServerTab.LOGS to "LOGS (${connectedNode.logs.size})")
            if (connectedNode.academicRecords.isNotEmpty()) {
                availableTabs.add(ServerTab.ACADEMIC_RECORDS to "ACADEMIC DB")
            }
            if (connectedNode.criminalRecords.isNotEmpty()) {
                availableTabs.add(ServerTab.CRIMINAL_RECORDS to "CRIMINAL DB")
            }
            if (connectedNode.bankAccounts.isNotEmpty()) {
                availableTabs.add(ServerTab.BANK_ACCOUNTS to "BANK ACCOUNTS")
            }

            availableTabs.forEach { (tab, label) ->
                val isSelected = activeServerTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSelected) colorScheme.primary else colorScheme.surface)
                        .border(1.dp, if (isSelected) colorScheme.primary else colorScheme.outline, RoundedCornerShape(4.dp))
                        .clickable { activeServerTab = tab }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // MAIN CONTENT AREA
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when (activeServerTab) {
                ServerTab.FILES -> FilesSection(connectedNode, uiState, onCopyFile, onDeleteFile)
                ServerTab.LOGS -> LogsSection(connectedNode, onScrubLog)
                ServerTab.ACADEMIC_RECORDS -> AcademicSection(connectedNode, onModifyAcademic)
                ServerTab.CRIMINAL_RECORDS -> CriminalSection(connectedNode, onModifyCriminal)
                ServerTab.BANK_ACCOUNTS -> BankSection(connectedNode, onTransferBank)
            }
        }
    }
}

@Composable
fun FilesSection(
    node: TargetNode,
    uiState: GameUiState,
    onCopyFile: (String, VirtualFile) -> Unit,
    onDeleteFile: (String, String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    if (node.files.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("NO DATA FILES ON REMOTE HOST", style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurfaceVariant)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(node.files) { file ->
            val isAlreadyCopied = uiState.localFiles.any { it.name == file.name }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (file.isEncrypted) Icons.Default.EnhancedEncryption else Icons.Default.InsertDriveFile,
                                contentDescription = "File",
                                tint = if (file.isClassified) TerminalDanger else colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = file.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (file.isClassified) TerminalDanger else colorScheme.onSurface
                                )
                                Text(
                                    text = "${file.sizeGb} GB | ${if (file.isEncrypted) "CIPHER v${file.encryptionLevel}" else "UNENCRYPTED"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Download button
                            Button(
                                onClick = { onCopyFile(node.id, file) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isAlreadyCopied) TerminalSuccess else colorScheme.primary),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("download_file_${file.name}")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isAlreadyCopied) "SAVED" else "COPY", style = MaterialTheme.typography.labelSmall)
                            }

                            // Delete button
                            IconButton(
                                onClick = { onDeleteFile(node.id, file.id) },
                                modifier = Modifier.size(32.dp).testTag("delete_file_${file.name}")
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = "Delete", tint = TerminalDanger, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    if (file.content.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = file.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LogsSection(
    node: TargetNode,
    onScrubLog: (String, String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    if (node.logs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("SYSTEM LOGS BUFFER IS CLEAN", style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurfaceVariant)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(node.logs) { log ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(colorScheme.surface)
                    .border(0.5.dp, colorScheme.outline, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (log.isDeleted) "[SCRUBBED ENTRY]" else "${log.timestamp} - ${log.action}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (log.isDeleted) colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else colorScheme.onSurface,
                        fontWeight = if (log.isDeleted) FontWeight.Normal else FontWeight.Bold
                    )
                    Text(
                        text = if (log.isDeleted) "Forensic signature neutralized" else "Source IP: ${log.sourceIp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                if (!log.isDeleted) {
                    Button(
                        onClick = { onScrubLog(node.id, log.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = TerminalWarning),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("scrub_log_${log.id}")
                    ) {
                        Text("SCRUB", style = MaterialTheme.typography.labelSmall, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AcademicSection(
    node: TargetNode,
    onModifyAcademic: (String, String, String, Double, String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(node.academicRecords) { record ->
            var expanded by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = record.personName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                            Text(
                                text = "SSN: ${record.ssn} | ${record.degree}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Status: ${record.graduationStatus} (GPA: ${record.gpa})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (record.graduationStatus == "Graduated") TerminalSuccess else TerminalWarning
                            )
                        }

                        Button(
                            onClick = {
                                // Falsify/Graduate student
                                onModifyAcademic(node.id, record.personName, record.degree, 3.85, "Graduated")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("falsify_academic_${record.personName}")
                        ) {
                            Text("SET GRADUATED (3.85 GPA)", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CriminalSection(
    node: TargetNode,
    onModifyCriminal: (String, String, String, Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(node.criminalRecords) { record ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = record.personName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                            Text(
                                text = "SSN: ${record.ssn} | Wanted: ${record.wantedLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (record.convictions.isNotEmpty()) TerminalDanger else TerminalSuccess
                            )
                            Text(
                                text = "Convictions: ${if (record.convictions.isEmpty()) "None (Clean Record)" else record.convictions.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Clear record button
                        Button(
                            onClick = { onModifyCriminal(node.id, record.personName, "", true) },
                            colors = ButtonDefaults.buttonColors(containerColor = TerminalSuccess),
                            modifier = Modifier.weight(1f).testTag("clear_record_${record.personName}"),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("CLEAR RECORD", style = MaterialTheme.typography.labelSmall)
                        }

                        // Frame button
                        Button(
                            onClick = { onModifyCriminal(node.id, record.personName, "Grand Cyber Espionage", false) },
                            colors = ButtonDefaults.buttonColors(containerColor = TerminalDanger),
                            modifier = Modifier.weight(1f).testTag("frame_record_${record.personName}"),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("+ FRAME FELONY", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BankSection(
    node: TargetNode,
    onTransferBank: (String, String, Long) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(node.bankAccounts) { account ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = account.ownerName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                            Text(
                                text = "Account: ${account.accountNumber} | PIN: ${account.pin}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Balance: ${account.balance} C",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                val transferAmount = minOf(50000L, account.balance)
                                onTransferBank(node.id, account.accountNumber, transferAmount)
                            },
                            enabled = account.balance > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("transfer_bank_${account.accountNumber}")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Transfer", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WIRE 50,000 C", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
