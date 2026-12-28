package com.novabuild.ai.data.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class BuildCategory(val label: String, val description: String) {
    MINECRAFT_PLUGIN("Minecraft Plugin", "Paper, Spigot, Purpur with multi-Java version target"),
    MINECRAFT_MOD("Minecraft Mod", "Fabric, NeoForge, Forge, Quilt mod builder"),
    APP_GAME("Android App / Game", "Native Compose Apps & Godot 4 2D/3D Games"),
    PANEL_SCRIPT("Panel / Script", "MinxPanel, install.sh & server automation configs"),
    MINE_LAUNCHER("Minex Launcher", "Futuristic Minecraft Android Glass Launcher Edition")
}

enum class AppGameSubMode {
    ANDROID_APP,
    GODOT_GAME
}

enum class GodotDimension {
    TWO_D,
    THREE_D
}

enum class ColorIntensity(val displayName: String, val alphaFactor: Float, val borderFactor: Float) {
    LIGHT("Light / Soft", 0.08f, 0.18f),
    HEAVY("Heavy / Vibrant", 0.22f, 0.45f)
}

data class ThemePreset(
    val name: String,
    val startColor: Color,
    val endColor: Color
)

object ThemePresets {
    val presets = listOf(
        ThemePreset("Cyber Cyan", Color(0xFF00E5FF), Color(0xFF7000FF)),
        ThemePreset("Emerald Flux", Color(0xFF00F5A0), Color(0xFF00D9F5)),
        ThemePreset("Solar Flare", Color(0xFFFF9100), Color(0xFFFF1744)),
        ThemePreset("Neon Orchid", Color(0xFFE040FB), Color(0xFF651FFF)),
        ThemePreset("Arctic Pulse", Color(0xFF80D8FF), Color(0xFF0091EA)),
        ThemePreset("Crimson Core", Color(0xFFFF5252), Color(0xFFD50000))
    )
}

data class ProjectItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: BuildCategory,
    val targetSoftware: String,
    val javaVersion: String,
    val mcVersion: String,
    val repoName: String,
    val prompt: String,
    val status: String = "Completed",
    val lastUpdated: Long = System.currentTimeMillis(),
    val logs: List<String> = emptyList(),
    val generatedFilesSummary: String = "Code generated successfully"
)

data class LogEntry(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val level: LogLevel,
    val message: String,
    val model: String? = null
)

enum class LogLevel {
    INFO, SUCCESS, WARNING, ERROR, AI_SWITCH
}

data class BansosModelInfo(
    val id: String,
    val rank: Int,
    val isAvailable: Boolean = true
)
