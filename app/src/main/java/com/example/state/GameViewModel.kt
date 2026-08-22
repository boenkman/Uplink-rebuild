package com.example.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundSynth
import com.example.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null
    private var crackingJob: Job? = null

    init {
        initializeInitialWorld()
        startGameLoop()
    }

    private fun initializeInitialWorld() {
        val initialNodes = listOf(
            TargetNode(
                id = "internic",
                name = "InterNIC Public Domain Registry",
                ip = "127.0.0.1",
                category = NodeCategory.PUBLIC,
                mapX = 0.50f,
                mapY = 0.35f,
                securityLevel = 1,
                adminPassword = "admin",
                baseTraceSeconds = 999,
                hasMonitor = false,
                logs = listOf(
                    AccessLog("log_01", "10:14:02 Nov 14", "127.0.0.1", "Public Domain Query"),
                    AccessLog("log_02", "10:22:15 Nov 14", "192.168.1.1", "InterNIC Index Refresh")
                ),
                files = listOf(
                    VirtualFile("fn_01", "DomainRegistry.db", 4, false, 0, "Global IP Domain records for public access.")
                )
            ),
            TargetNode(
                id = "uplink_public",
                name = "Uplink Public Access Server",
                ip = "10.0.0.1",
                category = NodeCategory.UPLINK,
                mapX = 0.28f,
                mapY = 0.22f,
                securityLevel = 1,
                adminPassword = "uplink_guest",
                baseTraceSeconds = 999,
                hasMonitor = false,
                files = listOf(
                    VirtualFile("up_01", "AgentGuidelines.txt", 1, false, 0, "RULE #1: Trust is a weakness.\nRULE #2: Always delete your bounce logs at InterNIC.\nRULE #3: Disconnect immediately when a trace nears 100%."),
                    VirtualFile("up_02", "BypassMechanisms.doc", 2, false, 0, "Firewalls block specific ports. Proxies inspect packets. Monitors notify sysadmins immediately.")
                )
            ),
            TargetNode(
                id = "uplink_internal",
                name = "Uplink Internal Services System",
                ip = "10.0.0.2",
                category = NodeCategory.UPLINK,
                mapX = 0.32f,
                mapY = 0.25f,
                securityLevel = 4,
                adminPassword = "alpha_gateway",
                baseTraceSeconds = 60,
                hasMonitor = false
            ),
            TargetNode(
                id = "academic_db",
                name = "International Academic Database",
                ip = "48.21.90.12",
                category = NodeCategory.ACADEMIC,
                mapX = 0.72f,
                mapY = 0.28f,
                securityLevel = 3,
                adminPassword = "oxford_scholar",
                hasFirewall = true,
                firewallLevel = 2,
                hasMonitor = true,
                baseTraceSeconds = 40,
                academicRecords = listOf(
                    AcademicRecord("Dr. Carl Stevens", "901-44-1290", "Ph.D. Quantum Computing", 3.95, "Graduated"),
                    AcademicRecord("Sarah Chen", "884-21-9934", "B.Sc. Cybernetics", 2.40, "Incomplete"),
                    AcademicRecord("Arthur Dent", "771-00-4242", "B.A. Astrophysics", 3.10, "Graduated"),
                    AcademicRecord("Viktor Vance", "612-88-3411", "M.Sc. Artificial Intelligence", 1.85, "Probation")
                ),
                files = listOf(
                    VirtualFile("ac_01", "GraduationArchives_2010.dat", 8, true, 1, "Encrypted student diplomas and academic certifications.")
                )
            ),
            TargetNode(
                id = "criminal_db",
                name = "Global Criminal Database (Interpol)",
                ip = "194.109.137.4",
                category = NodeCategory.CRIMINAL,
                mapX = 0.44f,
                mapY = 0.58f,
                securityLevel = 6,
                adminPassword = "justice_blind",
                hasFirewall = true,
                firewallLevel = 3,
                hasProxy = true,
                proxyLevel = 2,
                hasMonitor = true,
                baseTraceSeconds = 30,
                criminalRecords = listOf(
                    CriminalRecord("Marcus Sterling", "112-99-4401", listOf("Corporate Espionage", "Wire Fraud"), "Class A Felony"),
                    CriminalRecord("Elena Rostova", "339-12-8700", listOf("Unauthorized Mainframe Infiltration"), "Wanted"),
                    CriminalRecord("David Vance", "554-10-2299", emptyList(), "Clean Record")
                ),
                files = listOf(
                    VirtualFile("cr_01", "InterpolFugitiveList.enc", 12, true, 2, "Interpol most-wanted cyber criminals and international red notices.")
                )
            ),
            TargetNode(
                id = "arunmor_corp",
                name = "Arunmor Corporation Research Server",
                ip = "212.80.12.8",
                category = NodeCategory.CORPORATE,
                mapX = 0.82f,
                mapY = 0.62f,
                securityLevel = 7,
                adminPassword = "faith_protocol",
                hasFirewall = true,
                firewallLevel = 4,
                hasProxy = true,
                proxyLevel = 4,
                hasMonitor = true,
                baseTraceSeconds = 25,
                files = listOf(
                    VirtualFile("ar_01", "Project_Faith_v1.0.bin", 15, true, 3, "Arunmor's classified defensive vaccination algorithm designed to eradicate Revelation.", isClassified = true),
                    VirtualFile("ar_02", "CorporateFinancials_Q4.xls", 6, false, 0, "Internal quarterly earnings and private executive bonus structures.")
                )
            ),
            TargetNode(
                id = "andromeda_corp",
                name = "Andromeda Research Corp (ARC)",
                ip = "174.55.90.3",
                category = NodeCategory.CORPORATE,
                mapX = 0.15f,
                mapY = 0.70f,
                securityLevel = 8,
                adminPassword = "revelation_core",
                hasFirewall = true,
                firewallLevel = 5,
                hasProxy = true,
                proxyLevel = 5,
                hasMonitor = true,
                baseTraceSeconds = 20,
                files = listOf(
                    VirtualFile("arc_01", "Revelation_Payload.iso", 20, true, 4, "ARC's devastating internet-wide payload weapon designed to destroy all global mainframes.", isClassified = true),
                    VirtualFile("arc_02", "AgentInfiltrationPlan.doc", 5, true, 2, "List of rogue agents hired to bypass international securities.")
                )
            ),
            TargetNode(
                id = "bank_zurich",
                name = "Zurich International Bank",
                ip = "193.120.44.1",
                category = NodeCategory.BANKING,
                mapX = 0.60f,
                mapY = 0.48f,
                securityLevel = 9,
                adminPassword = "swiss_vault_99",
                hasFirewall = true,
                firewallLevel = 5,
                hasProxy = true,
                proxyLevel = 5,
                hasMonitor = true,
                baseTraceSeconds = 18,
                bankAccounts = listOf(
                    BankAccount("ACC-4491-002", "Dr. Carl Stevens", 125000L, "4491"),
                    BankAccount("ACC-8821-994", "Marcus Sterling", 450000L, "8821"),
                    BankAccount("ACC-1100-338", "ARC Secret Slush Fund", 1200000L, "9012")
                ),
                files = listOf(
                    VirtualFile("bnk_01", "SwiftTransactions_Nov2010.dat", 10, true, 3, "Ledger of multi-million dollar high-frequency wire transfers.")
                )
            ),
            TargetNode(
                id = "social_security",
                name = "Social Security Administration Server",
                ip = "199.20.10.5",
                category = NodeCategory.GOVERNMENT,
                mapX = 0.35f,
                mapY = 0.78f,
                securityLevel = 5,
                adminPassword = "federal_record",
                hasFirewall = true,
                firewallLevel = 3,
                hasMonitor = true,
                baseTraceSeconds = 35,
                files = listOf(
                    VirtualFile("ss_01", "CitizenRegistry_2010.db", 14, false, 0, "SSN identity numbers and residential addresses.")
                )
            )
        )

        val initialSoftware = listOf(
            SoftwareItem("sw_pw_1", SoftwareType.PASSWORD_BREAKER, version = 1, ramRequiredMb = 4, diskRequiredGb = 2, price = 500L),
            SoftwareItem("sw_log_1", SoftwareType.LOG_DELETER, version = 1, ramRequiredMb = 2, diskRequiredGb = 1, price = 400L),
            SoftwareItem("sw_trace_1", SoftwareType.TRACE_TRACKER, version = 1, ramRequiredMb = 2, diskRequiredGb = 1, price = 300L),
            SoftwareItem("sw_fc_1", SoftwareType.FILE_COPIER, version = 1, ramRequiredMb = 2, diskRequiredGb = 1, price = 250L),
            SoftwareItem("sw_fd_1", SoftwareType.FILE_DELETER, version = 1, ramRequiredMb = 2, diskRequiredGb = 1, price = 200L)
        )

        val softwareShop = listOf(
            SoftwareItem("sw_pw_2", SoftwareType.PASSWORD_BREAKER, version = 2, ramRequiredMb = 6, diskRequiredGb = 3, price = 1200L),
            SoftwareItem("sw_pw_3", SoftwareType.PASSWORD_BREAKER, version = 3, ramRequiredMb = 8, diskRequiredGb = 4, price = 2500L),
            SoftwareItem("sw_dict_1", SoftwareType.DICTIONARY_HACKER, version = 1, ramRequiredMb = 4, diskRequiredGb = 2, price = 800L),
            SoftwareItem("sw_dec_1", SoftwareType.DECRYPTER, version = 1, ramRequiredMb = 4, diskRequiredGb = 2, price = 1000L),
            SoftwareItem("sw_dec_2", SoftwareType.DECRYPTER, version = 2, ramRequiredMb = 8, diskRequiredGb = 4, price = 2200L),
            SoftwareItem("sw_dec_3", SoftwareType.DECRYPTER, version = 3, ramRequiredMb = 12, diskRequiredGb = 6, price = 4500L),
            SoftwareItem("sw_fw_1", SoftwareType.FIREWALL_BYPASSER, version = 1, ramRequiredMb = 6, diskRequiredGb = 3, price = 1500L),
            SoftwareItem("sw_proxy_1", SoftwareType.PROXY_BYPASSER, version = 1, ramRequiredMb = 6, diskRequiredGb = 3, price = 1500L),
            SoftwareItem("sw_mon_1", SoftwareType.MONITOR_BYPASSER, version = 1, ramRequiredMb = 8, diskRequiredGb = 4, price = 3000L),
            SoftwareItem("sw_log_4", SoftwareType.LOG_DELETER, version = 4, ramRequiredMb = 6, diskRequiredGb = 3, price = 2800L),
            SoftwareItem("sw_voice_1", SoftwareType.VOICE_ANALYZER, version = 1, ramRequiredMb = 8, diskRequiredGb = 4, price = 3500L)
        )

        val hardwareShop = listOf(
            HardwareSpec("hw_cpu_200", "Cyberdyne 200MHz Dual", HardwareType.CPU, 1500L, speedMhz = 200, description = "Double cracking speed & simultaneous operations."),
            HardwareSpec("hw_cpu_500", "Overdrive Quantum 500MHz Quad", HardwareType.CPU, 4500L, speedMhz = 500, description = "Military grade multi-threaded instruction processor."),
            HardwareSpec("hw_ram_32", "High-Density 32MB RAM", HardwareType.RAM, 800L, capacityMb = 32, description = "Run multiple heavy bypassers and crackers at once."),
            HardwareSpec("hw_ram_64", "Enterprise 64MB RAM Matrix", HardwareType.RAM, 2000L, capacityMb = 64, description = "Massive buffer for concurrent cyber suite utilities."),
            HardwareSpec("hw_hdd_100", "Quantum Solid Storage 100GB", HardwareType.STORAGE, 600L, capacityGb = 100, description = "Ample disk space to archive stolen classified files."),
            HardwareSpec("hw_hdd_300", "Holographic Matrix Drive 300GB", HardwareType.STORAGE, 1800L, capacityGb = 300, description = "High-capacity secure vault storage."),
            HardwareSpec("hw_modem_1", "Gigabit Fiber Optical Gateway Modem", HardwareType.MODEM, 1200L, speedGbps = 1.0, description = "Fast data extraction and route ping latency reduction."),
            HardwareSpec("hw_sec_sensor", "Gateway Proximity Motion Sensor", HardwareType.SECURITY, 2500L, description = "Detects physical federal law enforcement raids."),
            HardwareSpec("hw_sec_nuke", "Gateway Self-Destruct Thermal Charge", HardwareType.SECURITY, 5000L, description = "Arm thermal nuke to incinerate memory if trace completes.")
        )

        val initialMissions = listOf(
            Mission(
                id = "m_01",
                title = "Steal Financials from Arunmor Corp",
                employer = "Unknown Competitor",
                targetNodeId = "arunmor_corp",
                type = MissionType.STEAL_FILE,
                rewardCredits = 3500L,
                requiredRating = AgentRating.REGISTERED,
                ratingReward = 60,
                description = "Infiltrate Arunmor Research Server, bypass security, copy CorporateFinancials_Q4.xls to your Gateway, and disconnect clean.",
                targetFileName = "CorporateFinancials_Q4.xls"
            ),
            Mission(
                id = "m_02",
                title = "Falsify Academic Degree for Sarah Chen",
                employer = "Private Client",
                targetNodeId = "academic_db",
                type = MissionType.MODIFY_ACADEMIC,
                rewardCredits = 4200L,
                requiredRating = AgentRating.BEGINNER,
                ratingReward = 80,
                description = "Access the International Academic Database. Locate Sarah Chen's record and change her status to 'Graduated' with 3.85 GPA in B.Sc. Cybernetics.",
                targetPersonName = "Sarah Chen",
                targetDegree = "Graduated"
            ),
            Mission(
                id = "m_03",
                title = "Frame Rival Executive at Criminal Database",
                employer = "Global Syndicate",
                targetNodeId = "criminal_db",
                type = MissionType.FRAME_CRIMINAL,
                rewardCredits = 6500L,
                requiredRating = AgentRating.NOVICE,
                ratingReward = 120,
                description = "Infiltrate Interpol Global Criminal Database and add a high-priority conviction ('Grand Cyber Espionage') against David Vance.",
                targetPersonName = "David Vance",
                targetCrime = "Grand Cyber Espionage"
            ),
            Mission(
                id = "m_04",
                title = "Destroy ARC Research Mainframe",
                employer = "Arunmor Internal Security",
                targetNodeId = "andromeda_corp",
                type = MissionType.DESTROY_SYSTEM,
                rewardCredits = 12000L,
                requiredRating = AgentRating.CONFIDENT,
                ratingReward = 250,
                description = "ARC is finalizing the catastrophic Revelation virus. Hack ARC server, delete Revelation_Payload.iso and all data files, and wipe the system.",
                targetFileName = "Revelation_Payload.iso"
            ),
            Mission(
                id = "m_05",
                title = "High-Stakes Wire Transfer: Zurich Bank",
                employer = "Anonymous Blackhat Broker",
                targetNodeId = "bank_zurich",
                type = MissionType.BANK_TRANSFER,
                rewardCredits = 15000L,
                requiredRating = AgentRating.CONFIDENT,
                ratingReward = 300,
                description = "Infiltrate Zurich Bank, crack account ACC-8821-994, and transfer at least 50,000 Credits to your own agent account.",
                targetAccount = "ACC-8821-994",
                targetTransferAmount = 50000L
            )
        )

        val initialNews = listOf(
            SubEtherNews(
                id = "news_01",
                date = "Nov 14, 2010",
                title = "Uplink Corporation Welcomes New Freelance Agents",
                body = "Uplink Corporation has activated global recruitment protocols. The company reminds agents to uphold contract secrecy and maintain bounce hygiene.",
                category = "General"
            ),
            SubEtherNews(
                id = "news_02",
                date = "Nov 13, 2010",
                title = "Interpol Upgrades Global Cyber Tracking Systems",
                body = "Law enforcement agencies announce enhanced passive log tracking. Unscrubbed connection logs at public relays will be scrutinized by cyber forensic units.",
                category = "Security"
            ),
            SubEtherNews(
                id = "news_03",
                date = "Nov 12, 2010",
                title = "ARC & Arunmor Locked in Hostile Corporate War",
                body = "Rumors circulate that Andromeda Research Corp is developing an aggressive cyber payload codenamed 'Revelation', while Arunmor prepares defensive 'Faith' countermeasures.",
                category = "Corporate"
            )
        )

        val initialAgentAccount = listOf(
            BankAccount("ACC-0019-902", "Agent C0ldZero", 3000L, "1337")
        )

        _uiState.value = GameUiState(
            nodes = initialNodes,
            installedSoftware = initialSoftware,
            availableHardware = hardwareShop,
            availableSoftwareShop = softwareShop,
            missions = initialMissions,
            news = initialNews,
            agentAccounts = initialAgentAccount,
            terminalHistory = listOf(
                CommandLineEntry("uplink_os_init", "UPLINK OS v4.0.7 [Cybernetic Kernel]\nReady. Type 'help' for terminal commands.")
            )
        )
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (isActive) {
                val mult = _uiState.value.timeMultiplier
                if (mult > 0 && !_uiState.value.isGameOver) {
                    advanceGameTime(mult)
                    processActiveTrace(mult)
                    processPassiveTrace()
                }
                delay(1000L)
            }
        }
    }

    private fun advanceGameTime(multiplier: Int) {
        _uiState.update { current ->
            val addedSeconds = (multiplier * 5).toLong()
            current.copy(
                agent = current.agent.copy(
                    inGameSeconds = current.agent.inGameSeconds + addedSeconds
                )
            )
        }
    }

    private fun processActiveTrace(multiplier: Int) {
        val state = _uiState.value
        val connectedId = state.connectedNodeId ?: return
        val connectedNode = state.nodes.find { it.id == connectedId } ?: return

        // If monitor is bypassed or node has no monitor, no trace occurs
        if (!connectedNode.hasMonitor || connectedNode.monitorBypassed) {
            if (state.trace.isActive) {
                _uiState.update { it.copy(trace = TraceState(isActive = false)) }
            }
            return
        }

        // Trace is active!
        val remaining = state.trace.remainingSeconds - (1.0f * multiplier)
        if (remaining <= 0) {
            // Trace completed! BUSTED / ARRESTED!
            triggerTraceCatch(connectedNode)
        } else {
            val total = state.trace.totalSeconds.toFloat()
            val pct = ((total - remaining) / total).coerceIn(0f, 1f)
            
            // Audio alert if trace is getting critical (>60%)
            if (pct > 0.6f && !state.isMuted) {
                SoundSynth.playAlarm()
            }

            _uiState.update {
                it.copy(
                    trace = it.trace.copy(
                        isActive = true,
                        remainingSeconds = remaining,
                        tracePercentage = pct
                    )
                )
            }
        }
    }

    private fun triggerTraceCatch(node: TargetNode) {
        SoundSynth.playAlarm()
        val hasNukeArmed = _uiState.value.gateway.nukeArmed
        if (hasNukeArmed) {
            // Nuke armed! Incinerated gateway, avoided prison!
            _uiState.update {
                it.copy(
                    isGameOver = true,
                    gameOverReason = "GATEWAY INCINERATED: The sysadmin at ${node.name} completed the trace to your IP, but your Gateway thermal nuke detonated! Your hardware was vaporized, destroying all forensic logs and evading federal prison. You survived with your off-grid alias.",
                    trace = TraceState(isActive = false)
                )
            }
        } else {
            // Busted by Federal Police!
            _uiState.update {
                it.copy(
                    isGameOver = true,
                    gameOverReason = "FEDERAL POLICE RAID: The sysadmin at ${node.name} successfully traced your connection back through all bounced relays. Federal cyber forensic agents raided your physical gateway location and seized all equipment. Verdict: 15 Years Federal Incarceration.",
                    trace = TraceState(isActive = false)
                )
            }
        }
    }

    private fun processPassiveTrace() {
        // Look at logs at InterNIC. If unscrubbed logs exist from our IP, passive heat increases slowly.
        val internic = _uiState.value.nodes.find { it.id == "internic" } ?: return
        val dirtyLogs = internic.logs.filter { !it.isDeleted && it.sourceIp != "127.0.0.1" && it.sourceIp != "192.168.1.1" }
        
        if (dirtyLogs.isNotEmpty()) {
            _uiState.update { current ->
                val newHeat = (current.agent.passiveTraceHeat + 0.005f).coerceIn(0f, 1f)
                if (newHeat >= 1.0f && !current.isGameOver) {
                    triggerPassiveBust()
                }
                current.copy(agent = current.agent.copy(passiveTraceHeat = newHeat))
            }
        } else {
            // Heat cools down slowly if no logs left
            _uiState.update { current ->
                val newHeat = (current.agent.passiveTraceHeat - 0.002f).coerceAtLeast(0f)
                current.copy(agent = current.agent.copy(passiveTraceHeat = newHeat))
            }
        }
    }

    private fun triggerPassiveBust() {
        SoundSynth.playAlarm()
        _uiState.update {
            it.copy(
                isGameOver = true,
                gameOverReason = "PASSIVE LOG INVESTIGATION: Federal investigators correlated unscrubbed connection logs left at InterNIC and public relays back to your ISP. Cyber Command tactical units executed a warrant on your Gateway.",
                trace = TraceState(isActive = false)
            )
        }
    }

    // TAB NAVIGATION
    fun selectTab(tab: ActiveTab) {
        SoundSynth.playKeyClick()
        _uiState.update { it.copy(activeTab = tab) }
    }

    // THEME & SOUND CONTROLS
    fun toggleSound() {
        val newMuted = !_uiState.value.isMuted
        SoundSynth.isMuted = newMuted
        _uiState.update { it.copy(isMuted = newMuted) }
    }

    fun setTheme(theme: ThemeMode) {
        SoundSynth.playKeyClick()
        _uiState.update { it.copy(themeMode = theme) }
    }

    fun setTimeMultiplier(multiplier: Int) {
        SoundSynth.playKeyClick()
        _uiState.update { it.copy(timeMultiplier = multiplier) }
    }

    // BOUNCE ROUTING & CONNECTIONS
    fun toggleBounceNode(nodeId: String) {
        SoundSynth.playKeyClick()
        _uiState.update { current ->
            val route = current.bounceRouteIds.toMutableList()
            if (route.contains(nodeId)) {
                route.remove(nodeId)
            } else {
                route.add(nodeId)
            }
            current.copy(bounceRouteIds = route)
        }
    }

    fun clearBounceRoute() {
        SoundSynth.playKeyClick()
        _uiState.update { it.copy(bounceRouteIds = emptyList()) }
    }

    fun connectToNode(nodeId: String) {
        val targetNode = _uiState.value.nodes.find { it.id == nodeId } ?: return
        SoundSynth.playConnect()

        // Calculate trace timer with bounces (base time + 8s per bounce)
        val bounceCount = _uiState.value.bounceRouteIds.size
        val totalTraceSec = targetNode.baseTraceSeconds + (bounceCount * 8)

        // Log connection on target server and intermediate bounce nodes
        val timestamp = SimpleDateFormat("HH:mm:ss MMM dd", Locale.US).format(Date(_uiState.value.agent.inGameSeconds * 1000))
        val proxyIp = if (bounceCount > 0) "10.84.${bounceCount}.${(10..99).random()}" else "192.168.1.100"

        val updatedNodes = _uiState.value.nodes.map { node ->
            if (node.id == nodeId) {
                val newLog = AccessLog("log_${System.currentTimeMillis()}", timestamp, proxyIp, "Connection Established")
                node.copy(isConnected = true, logs = node.logs + newLog)
            } else if (_uiState.value.bounceRouteIds.contains(node.id)) {
                val bounceLog = AccessLog("blog_${System.currentTimeMillis()}_${node.id}", timestamp, "192.168.1.100", "Relayed connection to ${targetNode.ip}")
                node.copy(logs = node.logs + bounceLog)
            } else {
                node.copy(isConnected = false)
            }
        }

        _uiState.update {
            it.copy(
                connectedNodeId = nodeId,
                nodes = updatedNodes,
                activeTab = ActiveTab.TARGET_SERVER,
                trace = TraceState(
                    isActive = targetNode.hasMonitor && !targetNode.monitorBypassed,
                    totalSeconds = totalTraceSec,
                    remainingSeconds = totalTraceSec.toFloat(),
                    targetNodeName = targetNode.name,
                    tracePercentage = 0.0f
                ),
                statusMessage = "Connected to ${targetNode.name} (${targetNode.ip}) via ${bounceCount} bounce(s)."
            )
        }
    }

    fun disconnect() {
        SoundSynth.playBeep(400.0, 60)
        val connectedId = _uiState.value.connectedNodeId

        val updatedNodes = _uiState.value.nodes.map { node ->
            if (node.id == connectedId) {
                val timestamp = SimpleDateFormat("HH:mm:ss MMM dd", Locale.US).format(Date(_uiState.value.agent.inGameSeconds * 1000))
                val disconnectLog = AccessLog("log_${System.currentTimeMillis()}", timestamp, "Relay", "Connection Closed")
                node.copy(isConnected = false, logs = node.logs + disconnectLog)
            } else {
                node.copy(isConnected = false)
            }
        }

        // Stop cracking jobs
        crackingJob?.cancel()

        _uiState.update {
            it.copy(
                connectedNodeId = null,
                nodes = updatedNodes,
                trace = TraceState(isActive = false),
                statusMessage = "Connection terminated."
            )
        }
    }

    // HACKING & SOFTWARE RUNNING
    fun startPasswordCracking(nodeId: String) {
        val targetNode = _uiState.value.nodes.find { it.id == nodeId } ?: return
        if (targetNode.isPasswordCracked) return

        val pwBreaker = _uiState.value.installedSoftware.find { it.type == SoftwareType.PASSWORD_BREAKER }
        if (pwBreaker == null) {
            _uiState.update { it.copy(statusMessage = "ERROR: Password Breaker software not installed!") }
            SoundSynth.playAccessDenied()
            return
        }

        SoundSynth.playHackTick()
        crackingJob?.cancel()
        crackingJob = viewModelScope.launch {
            val cpuPower = _uiState.value.gateway.cpuSpeedMhz
            val toolVersion = pwBreaker.version
            val totalSteps = (targetNode.securityLevel * 10) / (toolVersion * (cpuPower / 100).coerceAtLeast(1))
            val stepDelay = 200L

            for (step in 1..totalSteps) {
                if (!isActive) break
                val progress = step.toFloat() / totalSteps.toFloat()
                SoundSynth.playCrackTick()

                _uiState.update { current ->
                    val updatedSw = current.installedSoftware.map { sw ->
                        if (sw.id == pwBreaker.id) sw.copy(isRunning = true, progress = progress, targetDetail = "Cracking ${targetNode.name} password...") else sw
                    }
                    current.copy(installedSoftware = updatedSw)
                }
                delay(stepDelay)
            }

            // Finished cracking!
            SoundSynth.playAccessGranted()
            _uiState.update { current ->
                val updatedNodes = current.nodes.map { n ->
                    if (n.id == nodeId) n.copy(isPasswordCracked = true) else n
                }
                val updatedSw = current.installedSoftware.map { sw ->
                    if (sw.id == pwBreaker.id) sw.copy(isRunning = false, progress = 1.0f, targetDetail = "Cracked!") else sw
                }
                current.copy(
                    nodes = updatedNodes,
                    installedSoftware = updatedSw,
                    agent = current.agent.copy(accountsHackedCount = current.agent.accountsHackedCount + 1),
                    statusMessage = "SUCCESS: Admin credentials deciphered for ${targetNode.name}."
                )
            }
        }
    }

    fun startFirewallBypass(nodeId: String) {
        val targetNode = _uiState.value.nodes.find { it.id == nodeId } ?: return
        val fwBypasser = _uiState.value.installedSoftware.find { it.type == SoftwareType.FIREWALL_BYPASSER }
        if (fwBypasser == null) {
            _uiState.update { it.copy(statusMessage = "ERROR: Firewall Bypasser not installed!") }
            SoundSynth.playAccessDenied()
            return
        }

        SoundSynth.playBeep(900.0, 60)
        viewModelScope.launch {
            _uiState.update { current ->
                val updatedNodes = current.nodes.map { n ->
                    if (n.id == nodeId) n.copy(firewallBypassed = true) else n
                }
                current.copy(nodes = updatedNodes, statusMessage = "Firewall frequency matched & bypassed.")
            }
            SoundSynth.playAccessGranted()
        }
    }

    fun startProxyBypass(nodeId: String) {
        val targetNode = _uiState.value.nodes.find { it.id == nodeId } ?: return
        val proxyBypasser = _uiState.value.installedSoftware.find { it.type == SoftwareType.PROXY_BYPASSER }
        if (proxyBypasser == null) {
            _uiState.update { it.copy(statusMessage = "ERROR: Proxy Bypasser not installed!") }
            SoundSynth.playAccessDenied()
            return
        }

        SoundSynth.playBeep(850.0, 60)
        viewModelScope.launch {
            _uiState.update { current ->
                val updatedNodes = current.nodes.map { n ->
                    if (n.id == nodeId) n.copy(proxyBypassed = true) else n
                }
                current.copy(nodes = updatedNodes, statusMessage = "SOCKS Proxy filter neutralized.")
            }
            SoundSynth.playAccessGranted()
        }
    }

    fun startMonitorBypass(nodeId: String) {
        val targetNode = _uiState.value.nodes.find { it.id == nodeId } ?: return
        val monBypasser = _uiState.value.installedSoftware.find { it.type == SoftwareType.MONITOR_BYPASSER }
        if (monBypasser == null) {
            _uiState.update { it.copy(statusMessage = "ERROR: Monitor Bypasser not installed!") }
            SoundSynth.playAccessDenied()
            return
        }

        SoundSynth.playBeep(1100.0, 60)
        viewModelScope.launch {
            _uiState.update { current ->
                val updatedNodes = current.nodes.map { n ->
                    if (n.id == nodeId) n.copy(monitorBypassed = true) else n
                }
                current.copy(
                    nodes = updatedNodes,
                    trace = TraceState(isActive = false),
                    statusMessage = "Security Monitor bypassed! Active trace halted."
                )
            }
            SoundSynth.playAccessGranted()
        }
    }

    // FILE OPERATIONS
    fun copyFileToGateway(nodeId: String, file: VirtualFile) {
        val freeStorage = _uiState.value.gateway.totalStorageGb - _uiState.value.localFiles.sumOf { it.sizeGb }
        if (freeStorage < file.sizeGb) {
            _uiState.update { it.copy(statusMessage = "INSUFFICIENT DISK SPACE: Need ${file.sizeGb} GB, available: ${freeStorage} GB.") }
            SoundSynth.playAccessDenied()
            return
        }

        SoundSynth.playBeep(700.0, 50)
        _uiState.update { current ->
            val updatedFiles = current.localFiles + file
            current.copy(
                localFiles = updatedFiles,
                statusMessage = "DOWNLOADED: ${file.name} (${file.sizeGb} GB) copied to Gateway disk."
            )
        }
        SoundSynth.playAccessGranted()
        checkMissions()
    }

    fun deleteRemoteFile(nodeId: String, fileId: String) {
        val targetNode = _uiState.value.nodes.find { it.id == nodeId } ?: return
        val targetFile = targetNode.files.find { it.id == fileId } ?: return

        SoundSynth.playBeep(500.0, 50)
        _uiState.update { current ->
            val updatedNodes = current.nodes.map { n ->
                if (n.id == nodeId) {
                    val updatedFiles = n.files.filter { it.id != fileId }
                    val timestamp = SimpleDateFormat("HH:mm:ss MMM dd", Locale.US).format(Date(current.agent.inGameSeconds * 1000))
                    val log = AccessLog("log_${System.currentTimeMillis()}", timestamp, "Remote", "File Purged: ${targetFile.name}")
                    n.copy(files = updatedFiles, logs = n.logs + log)
                } else n
            }
            current.copy(nodes = updatedNodes, statusMessage = "DELETED: ${targetFile.name} eradicated from remote server.")
        }
        SoundSynth.playAccessGranted()
        checkMissions()
    }

    fun decryptLocalFile(fileId: String) {
        val file = _uiState.value.localFiles.find { it.id == fileId } ?: return
        val decrypter = _uiState.value.installedSoftware.find { it.type == SoftwareType.DECRYPTER }
        if (decrypter == null) {
            _uiState.update { it.copy(statusMessage = "ERROR: Decrypter software required.") }
            SoundSynth.playAccessDenied()
            return
        }

        if (decrypter.version < file.encryptionLevel) {
            _uiState.update { it.copy(statusMessage = "CIPHER TOO STRONG: Requires Decrypter v${file.encryptionLevel}, you have v${decrypter.version}.") }
            SoundSynth.playAccessDenied()
            return
        }

        SoundSynth.playHackTick()
        viewModelScope.launch {
            delay(800)
            _uiState.update { current ->
                val updatedFiles = current.localFiles.map { f ->
                    if (f.id == fileId) f.copy(isEncrypted = false) else f
                }
                current.copy(localFiles = updatedFiles, statusMessage = "CIPHER BROKEN: ${file.name} decrypted successfully.")
            }
            SoundSynth.playAccessGranted()
        }
    }

    fun deleteLocalFile(fileId: String) {
        SoundSynth.playKeyClick()
        _uiState.update { current ->
            val updatedFiles = current.localFiles.filter { it.id != fileId }
            current.copy(localFiles = updatedFiles, statusMessage = "Local file deleted.")
        }
    }

    // LOG DELETION (COVERING TRACKS)
    fun scrubLog(nodeId: String, logId: String) {
        val deleter = _uiState.value.installedSoftware.find { it.type == SoftwareType.LOG_DELETER }
        if (deleter == null) {
            _uiState.update { it.copy(statusMessage = "ERROR: Log Deleter software required.") }
            SoundSynth.playAccessDenied()
            return
        }

        SoundSynth.playBeep(800.0, 40)
        _uiState.update { current ->
            val updatedNodes = current.nodes.map { n ->
                if (n.id == nodeId) {
                    val updatedLogs = n.logs.map { log ->
                        if (log.id == logId) log.copy(isDeleted = true, isInternalScrubbed = deleter.version >= 4) else log
                    }
                    n.copy(logs = updatedLogs)
                } else n
            }
            current.copy(nodes = updatedNodes, statusMessage = "Log entry scrubbed successfully.")
        }
    }

    // DATABASE ALTERATIONS (ACADEMIC / CRIMINAL / BANKING)
    fun modifyAcademicRecord(nodeId: String, personName: String, newDegree: String, newGpa: Double, newStatus: String) {
        SoundSynth.playKeyClick()
        _uiState.update { current ->
            val updatedNodes = current.nodes.map { n ->
                if (n.id == nodeId) {
                    val updatedRecords = n.academicRecords.map { rec ->
                        if (rec.personName.equals(personName, ignoreCase = true)) {
                            rec.copy(degree = newDegree, gpa = newGpa, graduationStatus = newStatus)
                        } else rec
                    }
                    n.copy(academicRecords = updatedRecords)
                } else n
            }
            current.copy(nodes = updatedNodes, statusMessage = "Academic record altered for $personName.")
        }
        SoundSynth.playAccessGranted()
        checkMissions()
    }

    fun modifyCriminalRecord(nodeId: String, personName: String, newCrime: String, clearAll: Boolean) {
        SoundSynth.playKeyClick()
        _uiState.update { current ->
            val updatedNodes = current.nodes.map { n ->
                if (n.id == nodeId) {
                    val updatedRecords = n.criminalRecords.map { rec ->
                        if (rec.personName.equals(personName, ignoreCase = true)) {
                            val convictions = if (clearAll) emptyList() else rec.convictions + newCrime
                            val wanted = if (clearAll) "Clean Record" else "Class A Felony"
                            rec.copy(convictions = convictions, wantedLevel = wanted)
                        } else rec
                    }
                    n.copy(criminalRecords = updatedRecords)
                } else n
            }
            current.copy(nodes = updatedNodes, statusMessage = if (clearAll) "Criminal record cleared for $personName." else "Criminal charge filed against $personName.")
        }
        SoundSynth.playAccessGranted()
        checkMissions()
    }

    fun transferBankFunds(nodeId: String, sourceAccNumber: String, amount: Long) {
        val targetNode = _uiState.value.nodes.find { it.id == nodeId } ?: return
        val sourceAcc = targetNode.bankAccounts.find { it.accountNumber == sourceAccNumber } ?: return

        if (sourceAcc.balance < amount) {
            _uiState.update { it.copy(statusMessage = "INSUFFICIENT FUNDS in target account.") }
            SoundSynth.playAccessDenied()
            return
        }

        SoundSynth.playCreditTransfer()
        _uiState.update { current ->
            val updatedNodes = current.nodes.map { n ->
                if (n.id == nodeId) {
                    val updatedAccounts = n.bankAccounts.map { acc ->
                        if (acc.accountNumber == sourceAccNumber) acc.copy(balance = acc.balance - amount) else acc
                    }
                    n.copy(bankAccounts = updatedAccounts)
                } else n
            }
            val updatedAgentAccounts = current.agentAccounts.map { acc ->
                acc.copy(balance = acc.balance + amount)
            }
            val updatedAgent = current.agent.copy(credits = current.agent.credits + amount)
            current.copy(
                nodes = updatedNodes,
                agentAccounts = updatedAgentAccounts,
                agent = updatedAgent,
                statusMessage = "SWIFT WIRE TRANSFER: $amount Credits transferred to your agent account."
            )
        }
        checkMissions()
    }

    // MISSIONS SYSTEM
    fun acceptMission(missionId: String) {
        SoundSynth.playKeyClick()
        _uiState.update { current ->
            val updatedMissions = current.missions.map { m ->
                if (m.id == missionId) m.copy(status = MissionStatus.ACCEPTED) else m
            }
            current.copy(missions = updatedMissions, statusMessage = "Contract accepted. Check requirements and proceed.")
        }
    }

    fun checkMissions() {
        val state = _uiState.value
        val acceptedMissions = state.missions.filter { it.status == MissionStatus.ACCEPTED }

        for (mission in acceptedMissions) {
            var completed = false
            when (mission.type) {
                MissionType.STEAL_FILE -> {
                    // Check if file is on Gateway disk
                    val filePresent = state.localFiles.any { it.name.equals(mission.targetFileName, ignoreCase = true) }
                    if (filePresent) completed = true
                }
                MissionType.DELETE_FILE -> {
                    val targetNode = state.nodes.find { it.id == mission.targetNodeId }
                    val fileDeleted = targetNode?.files?.none { it.name.equals(mission.targetFileName, ignoreCase = true) } ?: false
                    if (fileDeleted) completed = true
                }
                MissionType.MODIFY_ACADEMIC -> {
                    val targetNode = state.nodes.find { it.id == mission.targetNodeId }
                    val record = targetNode?.academicRecords?.find { it.personName.equals(mission.targetPersonName, ignoreCase = true) }
                    if (record?.graduationStatus?.equals(mission.targetDegree, ignoreCase = true) == true) {
                        completed = true
                    }
                }
                MissionType.FRAME_CRIMINAL -> {
                    val targetNode = state.nodes.find { it.id == mission.targetNodeId }
                    val record = targetNode?.criminalRecords?.find { it.personName.equals(mission.targetPersonName, ignoreCase = true) }
                    if (record?.convictions?.any { it.contains(mission.targetCrime, ignoreCase = true) } == true) {
                        completed = true
                    }
                }
                MissionType.BANK_TRANSFER -> {
                    if (state.agent.credits >= 3000L + mission.targetTransferAmount) {
                        completed = true
                    }
                }
                MissionType.DESTROY_SYSTEM -> {
                    val targetNode = state.nodes.find { it.id == mission.targetNodeId }
                    if (targetNode?.files?.isEmpty() == true) {
                        completed = true
                    }
                }
                else -> {}
            }

            if (completed) {
                completeMission(mission)
            }
        }
    }

    private fun completeMission(mission: Mission) {
        SoundSynth.playCreditTransfer()
        val newPoints = _uiState.value.agent.ratingPoints + mission.ratingReward
        val newRating = AgentRating.values().filter { it.minPoints <= newPoints }.maxByOrNull { it.minPoints } ?: AgentRating.REGISTERED

        val newNewsItem = SubEtherNews(
            id = "news_${System.currentTimeMillis()}",
            date = "Nov 14, 2010",
            title = "Security Incident: ${mission.title}",
            body = "Independent sources confirm unauthorized access related to contract '${mission.title}'. Uplink Corporation logs show successful job clearance.",
            category = "Operations"
        )

        _uiState.update { current ->
            val updatedMissions = current.missions.map { m ->
                if (m.id == mission.id) m.copy(status = MissionStatus.COMPLETED) else m
            }
            val updatedAgent = current.agent.copy(
                credits = current.agent.credits + mission.rewardCredits,
                ratingPoints = newPoints,
                rating = newRating,
                successfulMissionsCount = current.agent.successfulMissionsCount + 1
            )
            current.copy(
                missions = updatedMissions,
                agent = updatedAgent,
                news = listOf(newNewsItem) + current.news,
                statusMessage = "MISSION COMPLETE! Received +${mission.rewardCredits} Credits and +${mission.ratingReward} Rating points."
            )
        }
    }

    // HARDWARE & SOFTWARE SHOP
    fun buyHardware(hardware: HardwareSpec) {
        if (_uiState.value.agent.credits < hardware.price) {
            _uiState.update { it.copy(statusMessage = "INSUFFICIENT FUNDS: Need ${hardware.price} Credits.") }
            SoundSynth.playAccessDenied()
            return
        }

        SoundSynth.playCreditTransfer()
        _uiState.update { current ->
            val newCredits = current.agent.credits - hardware.price
            val gw = current.gateway
            val updatedGateway = when (hardware.type) {
                HardwareType.CPU -> gw.copy(cpuName = hardware.name, cpuSpeedMhz = hardware.speedMhz)
                HardwareType.RAM -> gw.copy(totalRamMb = gw.totalRamMb + hardware.capacityMb)
                HardwareType.STORAGE -> gw.copy(totalStorageGb = gw.totalStorageGb + hardware.capacityGb)
                HardwareType.MODEM -> gw.copy(modemName = hardware.name, modemSpeedGbps = hardware.speedGbps)
                HardwareType.SECURITY -> {
                    if (hardware.id.contains("sensor")) gw.copy(motionSensorArmed = true)
                    else gw.copy(nukeArmed = true)
                }
            }
            current.copy(
                agent = current.agent.copy(credits = newCredits),
                gateway = updatedGateway,
                statusMessage = "PURCHASED: ${hardware.name} installed on Gateway."
            )
        }
    }

    fun buySoftware(software: SoftwareItem) {
        if (_uiState.value.agent.credits < software.price) {
            _uiState.update { it.copy(statusMessage = "INSUFFICIENT FUNDS: Need ${software.price} Credits.") }
            SoundSynth.playAccessDenied()
            return
        }

        val freeStorage = _uiState.value.gateway.totalStorageGb - _uiState.value.localFiles.sumOf { it.sizeGb }
        if (freeStorage < software.diskRequiredGb) {
            _uiState.update { it.copy(statusMessage = "INSUFFICIENT DISK SPACE for software installation.") }
            SoundSynth.playAccessDenied()
            return
        }

        SoundSynth.playCreditTransfer()
        _uiState.update { current ->
            val newCredits = current.agent.credits - software.price
            val updatedShop = current.availableSoftwareShop.filter { it.id != software.id }
            val updatedInstalled = current.installedSoftware + software
            current.copy(
                agent = current.agent.copy(credits = newCredits),
                availableSoftwareShop = updatedShop,
                installedSoftware = updatedInstalled,
                statusMessage = "INSTALLED: ${software.type.displayName} v${software.version}."
            )
        }
    }

    // TERMINAL COMMAND EXECUTION
    fun executeTerminalCommand(input: String) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return

        SoundSynth.playKeyClick()
        val parts = trimmed.split("\\s+".toRegex())
        val cmd = parts[0].lowercase()
        val args = parts.drop(1)

        val output = when (cmd) {
            "help" -> """
                AVAILABLE COMMANDS:
                help               - Display this help manual
                status             - Display Gateway telemetry and CPU/RAM load
                connect <ip|id>    - Connect to remote host
                disconnect         - Close current remote connection
                scan               - List all discovered network host IP nodes
                crack              - Run Password Breaker on connected node
                bypass <fw|prx|mon>- Run bypasser against security subsystem
                ls                 - List remote server files
                cat <file_name>    - Read file contents
                dl <file_name>     - Download file to Gateway disk
                rm <file_name>     - Erase file from target system
                nuke               - Trigger Gateway thermal self-destruct
                balance / credits  - Check Uplink agent account balance
                missions           - List all contracts and mission statuses
                accept <id>        - Accept a contract by ID
                clear              - Clear terminal display buffer
            """.trimIndent()
            "balance", "credits" -> {
                val agent = _uiState.value.agent
                "UPLINK FINANCIAL LEDGER:\nAgent: ${agent.alias}\nRating: ${agent.rating.title} (${agent.ratingPoints} pts)\nCurrent Balance: ${agent.credits} Credits\nAccounts Hacked: ${agent.accountsHackedCount}\nSuccessful Contracts: ${agent.successfulMissionsCount}"
            }
            "missions", "mission" -> {
                val list = _uiState.value.missions
                if (list.isEmpty()) "No contracts currently available on SubEther bulletin."
                else {
                    "ACTIVE & AVAILABLE CONTRACTS:\n" + list.joinToString("\n---\n") { m ->
                        "[${m.id}] ${m.title} (${m.status.name})\nEmployer: ${m.employer} | Reward: ${m.rewardCredits}c | Target: ${m.targetNodeId}\nObjective: ${m.description}"
                    }
                }
            }
            "accept" -> {
                if (args.isEmpty()) "Usage: accept <mission_id>"
                else {
                    val m = _uiState.value.missions.find { it.id.equals(args[0], ignoreCase = true) }
                    if (m == null) "Contract ID not found: ${args[0]}"
                    else if (m.status != MissionStatus.AVAILABLE) "Contract is already ${m.status.name}."
                    else {
                        acceptMission(m.id)
                        "Contract '${m.title}' ACCEPTED. Payout: ${m.rewardCredits} Credits."
                    }
                }
            }
            "status" -> {
                val gw = _uiState.value.gateway
                "GATEWAY STATUS:\nCPU: ${gw.cpuName} (${gw.cpuSpeedMhz}MHz)\nRAM: ${gw.totalRamMb}MB\nStorage: ${gw.totalStorageGb}GB\nModem: ${gw.modemName}\nNuke Armed: ${gw.nukeArmed}"
            }
            "scan" -> {
                _uiState.value.nodes.joinToString("\n") { "[${it.ip}] ${it.name} (Sec Lv.${it.securityLevel})" }
            }
            "connect" -> {
                if (args.isEmpty()) "Usage: connect <ip or id>"
                else {
                    val target = _uiState.value.nodes.find { it.ip == args[0] || it.id.equals(args[0], ignoreCase = true) }
                    if (target != null) {
                        connectToNode(target.id)
                        "Establishing uplink to ${target.name} [${target.ip}]..."
                    } else "Host not found on network grid."
                }
            }
            "disconnect" -> {
                disconnect()
                "Disconnected."
            }
            "crack" -> {
                val conn = _uiState.value.connectedNodeId
                if (conn != null) {
                    startPasswordCracking(conn)
                    "Initializing Password Breaker algorithm..."
                } else "Error: Not connected to any remote host."
            }
            "bypass" -> {
                val conn = _uiState.value.connectedNodeId
                if (conn == null) "Error: Not connected."
                else if (args.isEmpty()) "Usage: bypass <fw | prx | mon>"
                else when (args[0].lowercase()) {
                    "fw", "firewall" -> {
                        startFirewallBypass(conn)
                        "Bypassing firewall..."
                    }
                    "prx", "proxy" -> {
                        startProxyBypass(conn)
                        "Bypassing proxy..."
                    }
                    "mon", "monitor" -> {
                        startMonitorBypass(conn)
                        "Bypassing monitor..."
                    }
                    else -> "Unknown subsystem: ${args[0]}"
                }
            }
            "ls" -> {
                val conn = _uiState.value.connectedNodeId
                val node = _uiState.value.nodes.find { it.id == conn }
                if (node == null) "Error: Not connected to any host."
                else if (node.files.isEmpty()) "Directory empty."
                else node.files.joinToString("\n") { "${it.name} \t${it.sizeGb}GB \t${if (it.isEncrypted) "[ENCRYPTED v${it.encryptionLevel}]" else "[CLEARTEXT]"}" }
            }
            "cat" -> {
                val conn = _uiState.value.connectedNodeId
                val node = _uiState.value.nodes.find { it.id == conn }
                if (node == null) "Error: Not connected."
                else if (args.isEmpty()) "Usage: cat <filename>"
                else {
                    val f = node.files.find { it.name.equals(args[0], ignoreCase = true) }
                    if (f == null) "File not found: ${args[0]}"
                    else if (f.isEncrypted) "ERROR: File is encrypted with Cipher v${f.encryptionLevel}. Decrypt first."
                    else f.content.ifEmpty { "[Binary file stream - size ${f.sizeGb}GB]" }
                }
            }
            "dl" -> {
                val conn = _uiState.value.connectedNodeId
                val node = _uiState.value.nodes.find { it.id == conn }
                if (node == null) "Error: Not connected."
                else if (args.isEmpty()) "Usage: dl <filename>"
                else {
                    val f = node.files.find { it.name.equals(args[0], ignoreCase = true) }
                    if (f != null) {
                        copyFileToGateway(node.id, f)
                        "Downloading ${f.name}..."
                    } else "File not found."
                }
            }
            "rm" -> {
                val conn = _uiState.value.connectedNodeId
                val node = _uiState.value.nodes.find { it.id == conn }
                if (node == null) "Error: Not connected."
                else if (args.isEmpty()) "Usage: rm <filename>"
                else {
                    val f = node.files.find { it.name.equals(args[0], ignoreCase = true) }
                    if (f != null) {
                        deleteRemoteFile(node.id, f.id)
                        "File purged."
                    } else "File not found."
                }
            }
            "nuke" -> {
                if (_uiState.value.gateway.nukeArmed) {
                    _uiState.update {
                        it.copy(
                            isGameOver = true,
                            gameOverReason = "GATEWAY THERMAL OVERLOAD: Manual detonation sequence triggered. All hardware and memory vaporized."
                        )
                    }
                    "SELF DESTRUCT ACTIVATED."
                } else "Nuke hardware charge not installed."
            }
            "clear" -> {
                _uiState.update { it.copy(terminalHistory = emptyList()) }
                return
            }
            else -> "Command not recognized: '$cmd'. Type 'help' for options."
        }

        _uiState.update { current ->
            val entry = CommandLineEntry(trimmed, output, isError = output.startsWith("ERROR") || output.startsWith("Error"))
            current.copy(terminalHistory = current.terminalHistory + entry)
        }
    }

    // EXPLICIT STATE MANAGEMENT: CREDITS, MISSIONS, TERMINAL LOG HISTORY
    fun addCredits(amount: Long) {
        if (amount <= 0) return
        SoundSynth.playCreditTransfer()
        _uiState.update { current ->
            current.copy(
                agent = current.agent.copy(credits = current.agent.credits + amount),
                statusMessage = "+$amount Credits credited to Uplink account."
            )
        }
        checkMissions()
    }

    fun deductCredits(amount: Long): Boolean {
        if (amount <= 0) return true
        if (_uiState.value.agent.credits < amount) {
            _uiState.update { it.copy(statusMessage = "INSUFFICIENT FUNDS: Required $amount Credits.") }
            SoundSynth.playAccessDenied()
            return false
        }
        SoundSynth.playCreditTransfer()
        _uiState.update { current ->
            current.copy(
                agent = current.agent.copy(credits = current.agent.credits - amount),
                statusMessage = "-$amount Credits debited from Uplink account."
            )
        }
        return true
    }

    fun setCredits(amount: Long) {
        _uiState.update { current ->
            current.copy(agent = current.agent.copy(credits = amount.coerceAtLeast(0L)))
        }
        checkMissions()
    }

    fun addMission(mission: Mission) {
        _uiState.update { current ->
            current.copy(missions = current.missions + mission)
        }
    }

    fun updateMissionStatus(missionId: String, newStatus: MissionStatus) {
        _uiState.update { current ->
            val updated = current.missions.map { m ->
                if (m.id == missionId) m.copy(status = newStatus) else m
            }
            current.copy(missions = updated)
        }
    }

    fun cancelMission(missionId: String) {
        _uiState.update { current ->
            val updated = current.missions.map { m ->
                if (m.id == missionId && m.status == MissionStatus.ACCEPTED) m.copy(status = MissionStatus.AVAILABLE) else m
            }
            current.copy(missions = updated, statusMessage = "Contract canceled.")
        }
    }

    fun addTerminalLog(command: String, output: String, isError: Boolean = false) {
        val entry = CommandLineEntry(command = command, output = output, isError = isError)
        _uiState.update { current ->
            current.copy(terminalHistory = current.terminalHistory + entry)
        }
    }

    fun clearTerminalHistory() {
        _uiState.update { current ->
            current.copy(terminalHistory = emptyList())
        }
    }

    fun restartGame() {
        SoundSynth.playConnect()
        crackingJob?.cancel()
        _uiState.value = GameUiState()
        initializeInitialWorld()
        startGameLoop()
    }
}
