package com.example.state

import com.example.model.*

enum class ActiveTab {
    MAP_NETWORK,
    TARGET_SERVER,
    SOFTWARE_SUITE,
    MISSIONS_NEWS,
    GATEWAY_SHOP,
    BANK_FILES,
    TERMINAL_CLI
}

data class TraceState(
    val isActive: Boolean = false,
    val totalSeconds: Int = 45,
    val remainingSeconds: Float = 45.0f,
    val targetNodeName: String = "",
    val tracePercentage: Float = 0.0f
)

data class CommandLineEntry(
    val command: String,
    val output: String,
    val isError: Boolean = false
)

data class GameUiState(
    val agent: AgentProfile = AgentProfile(),
    val gateway: GatewaySystem = GatewaySystem(),
    val themeMode: ThemeMode = ThemeMode.CYBER_CYAN,
    val activeTab: ActiveTab = ActiveTab.MAP_NETWORK,
    val timeMultiplier: Int = 1, // 0 = pause, 1 = normal, 2 = 2x, 4 = 4x, 10 = 10x
    val isMuted: Boolean = false,
    
    // Nodes & Routing
    val nodes: List<TargetNode> = emptyList(),
    val bounceRouteIds: List<String> = emptyList(), // Sequence of node IDs bounced through
    val connectedNodeId: String? = null,
    
    // Trace & Security
    val trace: TraceState = TraceState(),
    val isGameOver: Boolean = false,
    val gameOverReason: String = "",
    
    // Software Inventory
    val installedSoftware: List<SoftwareItem> = emptyList(),
    val localFiles: List<VirtualFile> = emptyList(),
    val agentAccounts: List<BankAccount> = emptyList(),
    
    // Missions & News
    val missions: List<Mission> = emptyList(),
    val news: List<SubEtherNews> = emptyList(),
    
    // Hardware Shop Catalog
    val availableHardware: List<HardwareSpec> = emptyList(),
    val availableSoftwareShop: List<SoftwareItem> = emptyList(),
    
    // Terminal CLI History
    val terminalHistory: List<CommandLineEntry> = emptyList(),
    
    // Notifications / System alerts
    val statusMessage: String? = null
)
