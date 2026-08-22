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
import com.example.model.Mission
import com.example.model.MissionStatus
import com.example.model.SubEtherNews
import com.example.state.GameUiState
import com.example.ui.theme.TerminalSuccess
import com.example.ui.theme.TerminalWarning

enum class JobSubTab {
    AVAILABLE, ACTIVE, COMPLETED, NEWS
}

@Composable
fun MissionsNewsScreen(
    uiState: GameUiState,
    onAcceptMission: (String) -> Unit,
    onNavigateToMap: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var activeSubTab by remember { mutableStateOf(JobSubTab.AVAILABLE) }

    val availableMissions = uiState.missions.filter { it.status == MissionStatus.AVAILABLE }
    val acceptedMissions = uiState.missions.filter { it.status == MissionStatus.ACCEPTED }
    val completedMissions = uiState.missions.filter { it.status == MissionStatus.COMPLETED }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // AGENT RATING BADGE HEADER
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(colorScheme.primary))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "UPLINK CORPORATION CONTRACT BOARD",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Agent Clearance: ${uiState.agent.rating.title} (${uiState.agent.ratingPoints} pts)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(colorScheme.primary.copy(alpha = 0.2f))
                        .border(1.dp, colorScheme.primary, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${acceptedMissions.size} ACTIVE JOBS",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // SUB TABS (Available, Active, Completed, News)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                JobSubTab.AVAILABLE to "AVAILABLE (${availableMissions.size})",
                JobSubTab.ACTIVE to "ACTIVE (${acceptedMissions.size})",
                JobSubTab.COMPLETED to "DONE (${completedMissions.size})",
                JobSubTab.NEWS to "SUB-ETHER NEWS"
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

        // CONTENT AREA
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when (activeSubTab) {
                JobSubTab.AVAILABLE -> MissionList(
                    missions = availableMissions,
                    uiState = uiState,
                    onAccept = onAcceptMission,
                    showAcceptButton = true
                )
                JobSubTab.ACTIVE -> MissionList(
                    missions = acceptedMissions,
                    uiState = uiState,
                    onAccept = {},
                    showAcceptButton = false,
                    showNavigateMap = true,
                    onNavigateToMap = onNavigateToMap
                )
                JobSubTab.COMPLETED -> MissionList(
                    missions = completedMissions,
                    uiState = uiState,
                    onAccept = {},
                    showAcceptButton = false
                )
                JobSubTab.NEWS -> NewsList(news = uiState.news)
            }
        }
    }
}

@Composable
fun MissionList(
    missions: List<Mission>,
    uiState: GameUiState,
    onAccept: (String) -> Unit,
    showAcceptButton: Boolean,
    showNavigateMap: Boolean = false,
    onNavigateToMap: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme

    if (missions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("NO CONTRACTS IN THIS CATEGORY", style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurfaceVariant)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(missions) { mission ->
            val hasRating = uiState.agent.rating.minPoints >= mission.requiredRating.minPoints

            Card(
                modifier = Modifier.fillMaxWidth().testTag("mission_card_${mission.id}"),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(
                        when (mission.status) {
                            MissionStatus.ACCEPTED -> TerminalWarning
                            MissionStatus.COMPLETED -> TerminalSuccess
                            else -> colorScheme.outline
                        }
                    )
                )
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mission.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.primary
                            )
                            Text(
                                text = "Employer: ${mission.employer} | Min Clearance: ${mission.requiredRating.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+${mission.rewardCredits} C",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "+${mission.ratingReward} pts",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = mission.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (showAcceptButton) {
                        Button(
                            onClick = { onAccept(mission.id) },
                            enabled = hasRating,
                            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().testTag("accept_mission_${mission.id}")
                        ) {
                            Text(
                                text = if (hasRating) "ACCEPT CONTRACT" else "CLEARANCE LOCKED (${mission.requiredRating.title} REQUIRED)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (showNavigateMap) {
                        Button(
                            onClick = onNavigateToMap,
                            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Public, contentDescription = "Map", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("GO TO TARGET ON MAP", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewsList(news: List<SubEtherNews>) {
    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(news) { item ->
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
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = item.date,
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = item.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurface
                    )
                }
            }
        }
    }
}
