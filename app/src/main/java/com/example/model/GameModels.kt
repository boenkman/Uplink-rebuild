package com.example.model

/**
 * Core domain data models representing Uplink Cyberpunk Hacking Simulation.
 */

enum class AgentRating(val title: String, val minPoints: Int) {
    REGISTERED("Registered Agent", 0),
    BEGINNER("Beginner", 50),
    NOVICE("Novice", 150),
    CONFIDENT("Confident", 350),
    SKILLED("Skilled", 650),
    EXPERIENCED("Experienced", 1100),
    VETERAN("Veteran", 1800),
    EXPERT("Expert", 2800),
    MASTER("Master", 4200),
    UPLINK_ELITE("Uplink Elite", 6000)
}

enum class NeuromancerRating(val title: String) {
    SPECIAL_AGENT("Special Agent"),
    NEUTRAL("Freelance Mercenary"),
    REPUTABLE("Cyber Whitehat"),
    NOTORIOUS("Blackhat Anarchist"),
    CYBER_TERRORIST("Most Wanted Cyber Terrorist")
}

enum class ThemeMode(val title: String) {
    CYBER_CYAN("Cyber Cyan"),
    PHOSPHOR_AMBER("Phosphor Amber"),
    MATRIX_GREEN("Matrix Green"),
    CRIMSON_ALERT("Crimson Alert"),
    ICE_WHITE("Ice White")
}

data class AgentProfile(
    val alias: String = "C0ldZero",
    val rating: AgentRating = AgentRating.REGISTERED,
    val ratingPoints: Int = 0,
    val neuromancer: NeuromancerRating = NeuromancerRating.NEUTRAL,
    val credits: Long = 3000L,
    val inGameSeconds: Long = 1289730000L, // Nov 14, 2010
    val passiveTraceHeat: Float = 0.0f, // 0.0 to 1.0 (police investigation)
    val gatewayName: String = "Alpha-1 Personal Terminal",
    val successfulMissionsCount: Int = 0,
    val accountsHackedCount: Int = 0
)

data class HardwareSpec(
    val id: String,
    val name: String,
    val type: HardwareType,
    val price: Long,
    val speedMhz: Int = 0,
    val capacityMb: Int = 0,
    val capacityGb: Int = 0,
    val speedGbps: Double = 0.0,
    val description: String
)

enum class HardwareType {
    CPU, RAM, STORAGE, MODEM, SECURITY
}

data class GatewaySystem(
    val cpuName: String = "Cyberdyne 100MHz",
    val cpuSpeedMhz: Int = 100,
    val cpuCores: Int = 1,
    val totalRamMb: Int = 16,
    val totalStorageGb: Int = 40,
    val modemName: String = "56k Dialup Relay",
    val modemSpeedGbps: Double = 0.05,
    val motionSensorArmed: Boolean = false,
    val nukeArmed: Boolean = false
)

enum class SoftwareType(val displayName: String, val category: String) {
    PASSWORD_BREAKER("Password Breaker", "Cracker"),
    DICTIONARY_HACKER("Dictionary Hacker", "Cracker"),
    DECRYPTER("Decrypter", "Cracker"),
    FIREWALL_BYPASSER("Firewall Bypasser", "Bypasser"),
    PROXY_BYPASSER("Proxy Bypasser", "Bypasser"),
    MONITOR_BYPASSER("Monitor Bypasser", "Bypasser"),
    LOG_DELETER("Log Deleter", "Stealth"),
    LOG_UNDELETER("Log Undeleter", "Utility"),
    TRACE_TRACKER("Trace Tracker", "Utility"),
    VOICE_ANALYZER("Voice Analyzer", "Special"),
    FILE_COPIER("File Copier", "File Tools"),
    FILE_DELETER("File Deleter", "File Tools"),
    FILE_ENCRYPTER("File Encrypter", "File Tools")
}

data class SoftwareItem(
    val id: String,
    val type: SoftwareType,
    val version: Int,
    val ramRequiredMb: Int,
    val diskRequiredGb: Int,
    val price: Long,
    val isRunning: Boolean = false,
    val progress: Float = 0.0f,
    val targetDetail: String = ""
)

data class VirtualFile(
    val id: String,
    val name: String,
    val sizeGb: Int,
    val isEncrypted: Boolean = false,
    val encryptionLevel: Int = 1,
    val content: String = "",
    val isClassified: Boolean = false
)

data class AccessLog(
    val id: String,
    val timestamp: String,
    val sourceIp: String,
    val action: String,
    val isDeleted: Boolean = false,
    val isInternalScrubbed: Boolean = false // If scrubbed by v4 deleter, cannot be undeleted
)

data class BankAccount(
    val accountNumber: String,
    val ownerName: String,
    val balance: Long,
    val pin: String,
    val loanBalance: Long = 0L
)

data class AcademicRecord(
    val personName: String,
    val ssn: String,
    val degree: String,
    val gpa: Double,
    val graduationStatus: String
)

data class CriminalRecord(
    val personName: String,
    val ssn: String,
    val convictions: List<String>,
    val wantedLevel: String
)

enum class NodeCategory(val label: String) {
    UPLINK("Uplink Corporation"),
    PUBLIC("Public Access"),
    ACADEMIC("Academic Institution"),
    CRIMINAL("Law Enforcement"),
    CORPORATE("Corporate Research"),
    BANKING("Financial Institution"),
    GOVERNMENT("Federal Government")
}

data class TargetNode(
    val id: String,
    val name: String,
    val ip: String,
    val category: NodeCategory,
    val mapX: Float, // 0.0 to 1.0
    val mapY: Float, // 0.0 to 1.0
    val securityLevel: Int, // 1 to 10
    val adminPassword: String,
    val isPasswordCracked: Boolean = false,
    val hasFirewall: Boolean = false,
    val firewallLevel: Int = 0,
    val firewallBypassed: Boolean = false,
    val hasProxy: Boolean = false,
    val proxyLevel: Int = 0,
    val proxyBypassed: Boolean = false,
    val hasMonitor: Boolean = false,
    val monitorBypassed: Boolean = false,
    val isConnected: Boolean = false,
    val baseTraceSeconds: Int = 45,
    val files: List<VirtualFile> = emptyList(),
    val logs: List<AccessLog> = emptyList(),
    val bankAccounts: List<BankAccount> = emptyList(),
    val academicRecords: List<AcademicRecord> = emptyList(),
    val criminalRecords: List<CriminalRecord> = emptyList(),
    val voiceAuthRequired: Boolean = false,
    val voicePatternRecognized: Boolean = false
)

enum class MissionType {
    STEAL_FILE,
    DELETE_FILE,
    MODIFY_ACADEMIC,
    CLEAR_CRIMINAL,
    FRAME_CRIMINAL,
    BANK_TRANSFER,
    DESTROY_SYSTEM
}

enum class MissionStatus {
    AVAILABLE,
    ACCEPTED,
    COMPLETED,
    FAILED
}

data class Mission(
    val id: String,
    val title: String,
    val employer: String,
    val targetNodeId: String,
    val type: MissionType,
    val rewardCredits: Long,
    val requiredRating: AgentRating,
    val ratingReward: Int,
    val description: String,
    val targetFileName: String = "",
    val targetPersonName: String = "",
    val targetDegree: String = "",
    val targetCrime: String = "",
    val targetTransferAmount: Long = 0L,
    val targetAccount: String = "",
    val status: MissionStatus = MissionStatus.AVAILABLE
)

data class SubEtherNews(
    val id: String,
    val date: String,
    val title: String,
    val body: String,
    val category: String
)
