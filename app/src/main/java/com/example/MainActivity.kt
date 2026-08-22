package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.state.ActiveTab
import com.example.state.GameViewModel
import com.example.ui.components.CyberDesktopNavigation
import com.example.ui.components.CyberTopBar
import com.example.ui.components.GameOverDialog
import com.example.ui.components.TraceWarningBanner
import com.example.ui.screens.*
import com.example.ui.theme.UplinkTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsState()

            UplinkTheme(themeMode = uiState.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            Column {
                                CyberTopBar(
                                    uiState = uiState,
                                    onTimeMultiplierChange = { viewModel.setTimeMultiplier(it) },
                                    onToggleSound = { viewModel.toggleSound() },
                                    onThemeChange = { viewModel.setTheme(it) },
                                    onDisconnect = { viewModel.disconnect() }
                                )
                                TraceWarningBanner(
                                    trace = uiState.trace,
                                    onDisconnect = { viewModel.disconnect() }
                                )
                                CyberDesktopNavigation(
                                    selectedTab = uiState.activeTab,
                                    hasConnectedNode = uiState.connectedNodeId != null,
                                    onTabSelected = { viewModel.selectTab(it) }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (uiState.activeTab) {
                                ActiveTab.MAP_NETWORK -> MapNetworkScreen(
                                    uiState = uiState,
                                    onToggleBounce = { viewModel.toggleBounceNode(it) },
                                    onClearBounce = { viewModel.clearBounceRoute() },
                                    onConnect = { viewModel.connectToNode(it) },
                                    onDisconnect = { viewModel.disconnect() }
                                )
                                ActiveTab.TARGET_SERVER -> TargetServerScreen(
                                    uiState = uiState,
                                    onPasswordCrack = { viewModel.startPasswordCracking(it) },
                                    onFirewallBypass = { viewModel.startFirewallBypass(it) },
                                    onProxyBypass = { viewModel.startProxyBypass(it) },
                                    onMonitorBypass = { viewModel.startMonitorBypass(it) },
                                    onCopyFile = { nodeId, file -> viewModel.copyFileToGateway(nodeId, file) },
                                    onDeleteFile = { nodeId, fileId -> viewModel.deleteRemoteFile(nodeId, fileId) },
                                    onScrubLog = { nodeId, logId -> viewModel.scrubLog(nodeId, logId) },
                                    onModifyAcademic = { nodeId, name, deg, gpa, status ->
                                        viewModel.modifyAcademicRecord(nodeId, name, deg, gpa, status)
                                    },
                                    onModifyCriminal = { nodeId, name, crime, clear ->
                                        viewModel.modifyCriminalRecord(nodeId, name, crime, clear)
                                    },
                                    onTransferBank = { nodeId, acc, amount ->
                                        viewModel.transferBankFunds(nodeId, acc, amount)
                                    },
                                    onDisconnect = { viewModel.disconnect() },
                                    onGoToMap = { viewModel.selectTab(ActiveTab.MAP_NETWORK) }
                                )
                                ActiveTab.SOFTWARE_SUITE -> SoftwareSuiteScreen(
                                    uiState = uiState,
                                    onRunTool = {}
                                )
                                ActiveTab.MISSIONS_NEWS -> MissionsNewsScreen(
                                    uiState = uiState,
                                    onAcceptMission = { viewModel.acceptMission(it) },
                                    onNavigateToMap = { viewModel.selectTab(ActiveTab.MAP_NETWORK) }
                                )
                                ActiveTab.GATEWAY_SHOP -> GatewayShopScreen(
                                    uiState = uiState,
                                    onBuyHardware = { viewModel.buyHardware(it) },
                                    onBuySoftware = { viewModel.buySoftware(it) }
                                )
                                ActiveTab.BANK_FILES -> BankFilesScreen(
                                    uiState = uiState,
                                    onDecryptFile = { viewModel.decryptLocalFile(it) },
                                    onDeleteLocalFile = { viewModel.deleteLocalFile(it) }
                                )
                                ActiveTab.TERMINAL_CLI -> HackingScreen(
                                    uiState = uiState,
                                    onExecuteCommand = { viewModel.executeTerminalCommand(it) },
                                    onAcceptMission = { viewModel.acceptMission(it) },
                                    onStartCrack = { viewModel.startPasswordCracking(it) },
                                    onStartFirewallBypass = { viewModel.startFirewallBypass(it) },
                                    onStartProxyBypass = { viewModel.startProxyBypass(it) },
                                    onStartMonitorBypass = { viewModel.startMonitorBypass(it) },
                                    onDisconnect = { viewModel.disconnect() }
                                )
                            }

                            if (uiState.isGameOver) {
                                GameOverDialog(
                                    reason = uiState.gameOverReason,
                                    onRestart = { viewModel.restartGame() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
