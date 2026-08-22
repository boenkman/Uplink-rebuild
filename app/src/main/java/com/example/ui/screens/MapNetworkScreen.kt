package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NodeCategory
import com.example.model.TargetNode
import com.example.state.GameUiState
import com.example.ui.theme.TerminalDanger
import com.example.ui.theme.TerminalSuccess
import com.example.ui.theme.TerminalWarning

@Composable
fun MapNetworkScreen(
    uiState: GameUiState,
    onToggleBounce: (String) -> Unit,
    onClearBounce: () -> Unit,
    onConnect: (String) -> Unit,
    onDisconnect: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var selectedNodeId by remember { mutableStateOf<String?>("internic") }
    var selectedCategoryFilter by remember { mutableStateOf<NodeCategory?>(null) }

    val filteredNodes = remember(uiState.nodes, selectedCategoryFilter) {
        if (selectedCategoryFilter == null) uiState.nodes
        else uiState.nodes.filter { it.category == selectedCategoryFilter }
    }

    val activeSelectedNode = uiState.nodes.find { it.id == selectedNodeId } ?: uiState.nodes.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TOP HALF: Interactive World Cyber Grid Canvas (220dp height)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colorScheme.surface)
                .border(1.dp, colorScheme.outline, RoundedCornerShape(6.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Draw Grid Lines (Lat/Long)
                val gridColor = colorScheme.outline.copy(alpha = 0.4f)
                val numH = 6
                val numV = 10
                for (i in 0..numH) {
                    val y = (canvasHeight / numH) * i
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(canvasWidth, y),
                        strokeWidth = 1f
                    )
                }
                for (i in 0..numV) {
                    val x = (canvasWidth / numV) * i
                    drawLine(
                        color = gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, canvasHeight),
                        strokeWidth = 1f
                    )
                }

                // Draw Bounce Paths between nodes
                val routeNodeList = uiState.bounceRouteIds.mapNotNull { bId -> uiState.nodes.find { it.id == bId } }
                val fullRoute = if (activeSelectedNode != null && !routeNodeList.contains(activeSelectedNode)) {
                    routeNodeList + activeSelectedNode
                } else {
                    routeNodeList
                }

                if (fullRoute.size > 1) {
                    for (i in 0 until fullRoute.size - 1) {
                        val n1 = fullRoute[i]
                        val n2 = fullRoute[i + 1]
                        val p1 = Offset(n1.mapX * canvasWidth, n1.mapY * canvasHeight)
                        val p2 = Offset(n2.mapX * canvasWidth, n2.mapY * canvasHeight)

                        drawLine(
                            color = colorScheme.primary.copy(alpha = 0.8f),
                            start = p1,
                            end = p2,
                            strokeWidth = 2.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }
                }

                // Draw Nodes on Map
                uiState.nodes.forEach { node ->
                    val pos = Offset(node.mapX * canvasWidth, node.mapY * canvasHeight)
                    val isSelected = node.id == selectedNodeId
                    val isBounced = uiState.bounceRouteIds.contains(node.id)
                    val isConnected = uiState.connectedNodeId == node.id

                    val nodeColor = when {
                        isConnected -> TerminalDanger
                        isSelected -> colorScheme.primary
                        isBounced -> TerminalWarning
                        else -> colorScheme.primary.copy(alpha = 0.6f)
                    }

                    // Outer pulse ring if selected or connected
                    if (isSelected || isConnected) {
                        drawCircle(
                            color = nodeColor.copy(alpha = 0.3f),
                            radius = 14f,
                            center = pos
                        )
                    }

                    // Core node dot
                    drawCircle(
                        color = nodeColor,
                        radius = if (isSelected) 6f else 4f,
                        center = pos
                    )
                }
            }

            // Overlay Badge / Telemetry Label
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.85f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GLOBAL CYBER GRID [${uiState.nodes.size} HOSTS]",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            // Bounce count overlay badge
            if (uiState.bounceRouteIds.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(TerminalWarning.copy(alpha = 0.2f))
                        .border(1.dp, TerminalWarning, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${uiState.bounceRouteIds.size} BOUNCES ARMED",
                        style = MaterialTheme.typography.labelSmall,
                        color = TerminalWarning,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // MIDDLE: Selected Node Action Box
        if (activeSelectedNode != null) {
            val isConnected = uiState.connectedNodeId == activeSelectedNode.id
            val isBounced = uiState.bounceRouteIds.contains(activeSelectedNode.id)
            val estimatedTrace = activeSelectedNode.baseTraceSeconds + (uiState.bounceRouteIds.size * 8)

            Card(
                modifier = Modifier.fillMaxWidth().testTag("selected_node_card"),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(if (isConnected) TerminalDanger else colorScheme.primary))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = activeSelectedNode.name.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "IP: ${activeSelectedNode.ip} | ${activeSelectedNode.category.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        // Security Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (activeSelectedNode.securityLevel > 6) TerminalDanger.copy(alpha = 0.2f) else colorScheme.surface)
                                .border(1.dp, if (activeSelectedNode.securityLevel > 6) TerminalDanger else colorScheme.outline, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "SEC LVL ${activeSelectedNode.securityLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeSelectedNode.securityLevel > 6) TerminalDanger else colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Subsystem indicators (Firewall, Proxy, Monitor)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubsystemBadge("FIREWALL", activeSelectedNode.hasFirewall, activeSelectedNode.firewallBypassed)
                        SubsystemBadge("PROXY", activeSelectedNode.hasProxy, activeSelectedNode.proxyBypassed)
                        SubsystemBadge("MONITOR", activeSelectedNode.hasMonitor, activeSelectedNode.monitorBypassed)
                        
                        Text(
                            text = "TRACE: ~${estimatedTrace}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Bounce Toggle button
                        OutlinedButton(
                            onClick = { onToggleBounce(activeSelectedNode.id) },
                            modifier = Modifier.weight(1f).testTag("bounce_btn"),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (isBounced) TerminalWarning else colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = if (isBounced) Icons.Default.Check else Icons.Default.AddLink,
                                contentDescription = "Bounce",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBounced) "IN BOUNCE CHAIN" else "+ ADD BOUNCE",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        // Connect / Disconnect button
                        if (isConnected) {
                            Button(
                                onClick = onDisconnect,
                                modifier = Modifier.weight(1f).testTag("disconnect_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = TerminalDanger)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Disconnect", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("TERMINATE LINK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { onConnect(activeSelectedNode.id) },
                                modifier = Modifier.weight(1f).testTag("connect_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Connect", tint = colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ESTABLISH UPLINK", color = colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // BOTTOM: Target Node List
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "NETWORK NODE REGISTRY",
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            if (uiState.bounceRouteIds.isNotEmpty()) {
                TextButton(
                    onClick = onClearBounce,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                ) {
                    Text("CLEAR BOUNCES", style = MaterialTheme.typography.labelSmall, color = TerminalDanger)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(filteredNodes) { node ->
                val isSelected = node.id == selectedNodeId
                val isConnected = uiState.connectedNodeId == node.id
                val isBounced = uiState.bounceRouteIds.contains(node.id)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isSelected) colorScheme.surfaceVariant else colorScheme.surface)
                        .border(
                            1.dp,
                            when {
                                isConnected -> TerminalDanger
                                isSelected -> colorScheme.primary
                                isBounced -> TerminalWarning
                                else -> colorScheme.outline
                            },
                            RoundedCornerShape(4.dp)
                        )
                        .clickable { selectedNodeId = node.id }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (node.category) {
                                NodeCategory.UPLINK -> Icons.Default.Security
                                NodeCategory.BANKING -> Icons.Default.AccountBalance
                                NodeCategory.CRIMINAL -> Icons.Default.Gavel
                                NodeCategory.ACADEMIC -> Icons.Default.School
                                NodeCategory.CORPORATE -> Icons.Default.Business
                                else -> Icons.Default.Public
                            },
                            contentDescription = node.name,
                            tint = if (isConnected) TerminalDanger else colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = node.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                text = "${node.ip} • ${node.category.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isBounced) {
                            Text(
                                text = "[BOUNCE]",
                                style = MaterialTheme.typography.labelSmall,
                                color = TerminalWarning,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                        if (isConnected) {
                            Text(
                                text = "[LINKED]",
                                style = MaterialTheme.typography.labelSmall,
                                color = TerminalDanger,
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
fun SubsystemBadge(label: String, present: Boolean, bypassed: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    val text = when {
        !present -> "$label: NONE"
        bypassed -> "$label: BYPASSED"
        else -> "$label: ACTIVE"
    }
    val badgeColor = when {
        !present -> colorScheme.onSurfaceVariant
        bypassed -> TerminalSuccess
        else -> TerminalDanger
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(badgeColor.copy(alpha = 0.15f))
            .border(0.5.dp, badgeColor.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = badgeColor,
            fontSize = 9.sp
        )
    }
}
