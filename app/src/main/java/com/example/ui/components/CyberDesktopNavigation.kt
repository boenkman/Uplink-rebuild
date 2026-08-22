package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.state.ActiveTab

data class NavTabItem(
    val tab: ActiveTab,
    val label: String,
    val icon: ImageVector
)

@Composable
fun CyberDesktopNavigation(
    selectedTab: ActiveTab,
    hasConnectedNode: Boolean,
    onTabSelected: (ActiveTab) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    val tabs = listOf(
        NavTabItem(ActiveTab.MAP_NETWORK, "MAP / GRID", Icons.Default.Public),
        NavTabItem(ActiveTab.TARGET_SERVER, if (hasConnectedNode) "REMOTE HOST" else "HOST (IDLE)", Icons.Default.Computer),
        NavTabItem(ActiveTab.SOFTWARE_SUITE, "SOFTWARE/RAM", Icons.Default.Memory),
        NavTabItem(ActiveTab.MISSIONS_NEWS, "UPLINK JOBS", Icons.Default.Assignment),
        NavTabItem(ActiveTab.GATEWAY_SHOP, "HARDWARE SHOP", Icons.Default.ShoppingCart),
        NavTabItem(ActiveTab.BANK_FILES, "DISK / BANK", Icons.Default.AccountBalance),
        NavTabItem(ActiveTab.TERMINAL_CLI, "TERMINAL CLI", Icons.Default.Terminal)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surface)
            .border(width = 1.dp, color = colorScheme.outline)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { item ->
            val isSelected = selectedTab == item.tab
            val isHostWithLink = item.tab == ActiveTab.TARGET_SERVER && hasConnectedNode

            Box(
                modifier = Modifier
                    .testTag("nav_tab_${item.tab.name.lowercase()}")
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        when {
                            isSelected -> colorScheme.primary
                            isHostWithLink -> colorScheme.primary.copy(alpha = 0.15f)
                            else -> colorScheme.surfaceVariant
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = when {
                            isSelected -> colorScheme.primary
                            isHostWithLink -> colorScheme.primary
                            else -> colorScheme.outline
                        },
                        shape = RoundedCornerShape(4.dp)
                    )
                    .clickable { onTabSelected(item.tab) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) colorScheme.onPrimary else colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
