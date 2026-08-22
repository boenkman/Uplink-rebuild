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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.VirtualFile
import com.example.state.GameUiState
import com.example.ui.theme.TerminalDanger
import com.example.ui.theme.TerminalSuccess

enum class BankFilesSubTab {
    LOCAL_FILES, BANK_ACCOUNTS, AGENT_DOSSIER
}

@Composable
fun BankFilesScreen(
    uiState: GameUiState,
    onDecryptFile: (String) -> Unit,
    onDeleteLocalFile: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var activeSubTab by remember { mutableStateOf(BankFilesSubTab.LOCAL_FILES) }

    val usedDisk = uiState.localFiles.sumOf { it.sizeGb }
    val totalDisk = uiState.gateway.totalStorageGb

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TOP DISK HEADER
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
                        text = "GATEWAY SECURE STORAGE & ACCOUNTS",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${usedDisk} / ${totalDisk} GB USED",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { (usedDisk.toFloat() / totalDisk.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = colorScheme.primary,
                    trackColor = colorScheme.surface
                )
            }
        }

        // SUB TABS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                BankFilesSubTab.LOCAL_FILES to "LOCAL FILES (${uiState.localFiles.size})",
                BankFilesSubTab.BANK_ACCOUNTS to "AGENT BANK",
                BankFilesSubTab.AGENT_DOSSIER to "AGENT DOSSIER"
            ).forEach { (tab, label) ->
                val isSelected = activeSubTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSelected) colorScheme.primary else colorScheme.surface)
                        .border(1.dp, if (isSelected) colorScheme.primary else colorScheme.outline, RoundedCornerShape(4.dp))
                        .clickable { activeSubTab = tab }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        // CONTENT
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when (activeSubTab) {
                BankFilesSubTab.LOCAL_FILES -> LocalFilesPanel(uiState, onDecryptFile, onDeleteLocalFile)
                BankFilesSubTab.BANK_ACCOUNTS -> AgentBankPanel(uiState)
                BankFilesSubTab.AGENT_DOSSIER -> AgentDossierPanel(uiState)
            }
        }
    }
}

@Composable
fun LocalFilesPanel(
    uiState: GameUiState,
    onDecryptFile: (String) -> Unit,
    onDeleteFile: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    if (uiState.localFiles.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("GATEWAY DISK STORAGE IS EMPTY", style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurfaceVariant)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(uiState.localFiles) { file ->
            var showContent by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth().testTag("local_file_${file.id}"),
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
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "${file.sizeGb} GB | ${if (file.isEncrypted) "CIPHER v${file.encryptionLevel}" else "DECRYPTED"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (file.isEncrypted) {
                                Button(
                                    onClick = { onDecryptFile(file.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("decrypt_file_${file.id}")
                                ) {
                                    Text("DECRYPT", style = MaterialTheme.typography.labelSmall)
                                }
                            } else {
                                Button(
                                    onClick = { showContent = !showContent },
                                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.surfaceVariant),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(if (showContent) "HIDE" else "VIEW", style = MaterialTheme.typography.labelSmall, color = colorScheme.primary)
                                }
                            }

                            IconButton(
                                onClick = { onDeleteFile(file.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = "Delete", tint = TerminalDanger, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    if (showContent && !file.isEncrypted) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(colorScheme.surfaceVariant)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = file.content.ifEmpty { "[Raw binary data stream: ${file.sizeGb}GB verified]" },
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgentBankPanel(uiState: GameUiState) {
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(uiState.agentAccounts) { account ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "SWISS OFFSHORE BANKING VAULT",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Account Holder: ${account.ownerName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "IBAN / Acc: ${account.accountNumber} | PIN: ${account.pin}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "AVAILABLE BALANCE: ${uiState.agent.credits} CREDITS",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AgentDossierPanel(uiState: GameUiState) {
    val colorScheme = MaterialTheme.colorScheme
    val agent = uiState.agent

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "UPLINK CORPORATION AGENT DOSSIER",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            DiagnosticRow("ALIAS / CODENAME", agent.alias)
            DiagnosticRow("UPLINK RATING", agent.rating.title)
            DiagnosticRow("RATING POINTS", "${agent.ratingPoints} pts")
            DiagnosticRow("NEUROMANCER RATING", agent.neuromancer.title)
            DiagnosticRow("CONTRACTS CLEARED", "${agent.successfulMissionsCount} Missions")
            DiagnosticRow("SYSTEMS INFILTRATED", "${agent.accountsHackedCount} Hosts")
            DiagnosticRow("ACTIVE LIQUID ASSETS", "${agent.credits} C")
        }
    }
}
