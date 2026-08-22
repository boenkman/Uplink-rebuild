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
import com.example.model.HardwareSpec
import com.example.model.HardwareType
import com.example.model.SoftwareItem
import com.example.state.GameUiState
import com.example.ui.theme.TerminalDanger
import com.example.ui.theme.TerminalSuccess
import com.example.ui.theme.TerminalWarning

enum class ShopTab {
    HARDWARE, SOFTWARE, DIAGNOSTICS
}

@Composable
fun GatewayShopScreen(
    uiState: GameUiState,
    onBuyHardware: (HardwareSpec) -> Unit,
    onBuySoftware: (SoftwareItem) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var shopTab by remember { mutableStateOf(ShopTab.HARDWARE) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TOP GATEWAY STATS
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
                        text = "UPLINK INTERNAL SERVICES: UPGRADES",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "CREDITS: ${uiState.agent.credits} C",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Current Rig: ${uiState.gateway.cpuName} | ${uiState.gateway.totalRamMb}MB RAM | ${uiState.gateway.totalStorageGb}GB Disk",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }

        // TABS: Hardware / Software / Diagnostics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                ShopTab.HARDWARE to "HARDWARE COMPONENTS",
                ShopTab.SOFTWARE to "SOFTWARE PACKAGES",
                ShopTab.DIAGNOSTICS to "GATEWAY SECURITY"
            ).forEach { (tab, label) ->
                val isSelected = shopTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSelected) colorScheme.primary else colorScheme.surface)
                        .border(1.dp, if (isSelected) colorScheme.primary else colorScheme.outline, RoundedCornerShape(4.dp))
                        .clickable { shopTab = tab }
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
            when (shopTab) {
                ShopTab.HARDWARE -> HardwareCatalog(uiState, onBuyHardware)
                ShopTab.SOFTWARE -> SoftwareCatalog(uiState, onBuySoftware)
                ShopTab.DIAGNOSTICS -> DiagnosticsPanel(uiState)
            }
        }
    }
}

@Composable
fun HardwareCatalog(
    uiState: GameUiState,
    onBuy: (HardwareSpec) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(uiState.availableHardware) { spec ->
            val canAfford = uiState.agent.credits >= spec.price
            val isAlreadyInstalled = when (spec.type) {
                HardwareType.CPU -> uiState.gateway.cpuName == spec.name
                HardwareType.MODEM -> uiState.gateway.modemName == spec.name
                HardwareType.SECURITY -> {
                    if (spec.id.contains("sensor")) uiState.gateway.motionSensorArmed
                    else uiState.gateway.nukeArmed
                }
                else -> false
            }

            Card(
                modifier = Modifier.fillMaxWidth().testTag("hardware_item_${spec.id}"),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = spec.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                            Text(
                                text = spec.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { onBuy(spec) },
                            enabled = canAfford && !isAlreadyInstalled,
                            colors = ButtonDefaults.buttonColors(containerColor = if (isAlreadyInstalled) TerminalSuccess else colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("buy_hardware_${spec.id}")
                        ) {
                            Text(
                                text = if (isAlreadyInstalled) "INSTALLED" else "${spec.price} C",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SoftwareCatalog(
    uiState: GameUiState,
    onBuy: (SoftwareItem) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(uiState.availableSoftwareShop) { item ->
            val canAfford = uiState.agent.credits >= item.price

            Card(
                modifier = Modifier.fillMaxWidth().testTag("shop_software_${item.id}"),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.type.displayName} v${item.version}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                            Text(
                                text = "Category: ${item.type.category} | RAM: ${item.ramRequiredMb}MB | Disk: ${item.diskRequiredGb}GB",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { onBuy(item) },
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("buy_software_${item.id}")
                        ) {
                            Text(
                                text = "${item.price} C",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiagnosticsPanel(uiState: GameUiState) {
    val colorScheme = MaterialTheme.colorScheme
    val gw = uiState.gateway

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PHYSICAL GATEWAY DIAGNOSTICS",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                DiagnosticRow("PROCESSOR UNIT", "${gw.cpuName} (${gw.cpuSpeedMhz} MHz)")
                DiagnosticRow("MEMORY STACK", "${gw.totalRamMb} MB High-Speed SDRAM")
                DiagnosticRow("MASS STORAGE", "${gw.totalStorageGb} GB Solid State Cryo-Drive")
                DiagnosticRow("OPTICAL MODEM", gw.modemName)
                DiagnosticRow(
                    "PROXIMITY MOTION SENSOR",
                    if (gw.motionSensorArmed) "ONLINE (Armed)" else "OFFLINE (Not Installed)"
                )
                DiagnosticRow(
                    "THERMAL SELF-DESTRUCT NUKE",
                    if (gw.nukeArmed) "ARMED (Destroys Hardware if Traced)" else "UNARMED (Vulnerable to Police Raid)"
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.outline))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "AGENT FORENSIC PROFILE",
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Passive Heat / Police Investigation: ${(uiState.agent.passiveTraceHeat * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (uiState.agent.passiveTraceHeat > 0.5f) TerminalDanger else TerminalSuccess,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "To keep police heat low, always connect to InterNIC after operations and delete intermediate routing bounce logs.",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DiagnosticRow(label: String, value: String) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurface, fontWeight = FontWeight.Bold)
    }
}
