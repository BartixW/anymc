/*
 * Copyright (C) 2026 BartixW
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.bartixw.anymc.managers

import com.bartixw.anymc.core.utils.PlatformUtils
import com.bartixw.anymc.helpers.parseMinecraftWorld
import kotlinx.coroutines.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import java.io.File
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlin.time.Duration.Companion.minutes

@Serializable
data class LauncherStartRecord(
    val timestamp: String,
    val os: String,
    val launcherVersion: String = "1.0"
)

@Serializable
data class UsernameHistoryEntry(
    val username: String,
    val firstSeenAt: String,
    val lastSeenAt: String,
    val durationSeconds: Long
)

@Serializable
data class AccountRewindRecord(
    val uuid: String,
    val currentUsername: String,
    val accountType: String,
    val usernameHistory: List<UsernameHistoryEntry> = emptyList(),
    val totalPlayTimeSeconds: Long = 0
)

@Serializable
data class ModHistoryEntry(
    val modName: String,
    val addedAt: String,
    val removedAt: String? = null
)

@Serializable
data class InstanceRewindRecord(
    val id: String,
    val name: String,
    val createdAt: String,
    val modsHistory: List<ModHistoryEntry> = emptyList(),
    val texturePacks: List<String> = emptyList(),
    val shaders: List<String> = emptyList(),
    val activeShader: String? = null
)

@Serializable
data class SessionHeartbeat(
    val timestamp: String,
    val elapsedSeconds: Long
)

@Serializable
data class GameSessionRecord(
    val sessionId: String,
    val instanceId: String,
    val instanceName: String,
    val accountUuid: String,
    val username: String,
    val startTime: String,
    var endTime: String? = null,
    var durationSeconds: Long = 0,
    var exitStatus: String = "RUNNING", // RUNNING, NORMAL, CRASHED, KILLED
    val mods: List<String> = emptyList(),
    val enabledModsCount: Int = 0,
    val disabledModsCount: Int = 0,
    val texturePacks: List<String> = emptyList(),
    val activeShader: String? = null,
    val heartbeats: List<SessionHeartbeat> = emptyList()
)

@Serializable
data class ParsedStats(
    val playTime: Long = 0,
    val deaths: Int = 0,
    val leaveGame: Int = 0,
    val totalDist: Long = 0,
    val crouchDist: Long = 0,
    val sprintDist: Long = 0,
    val minedBlocks: Map<String, Int> = emptyMap()
)

@Serializable
data class RewindData(
    val version: Int = 4,
    val baselineStats: Map<String, ParsedStats> = emptyMap(),
    val launcherStarts: List<LauncherStartRecord> = emptyList(),
    val accounts: Map<String, AccountRewindRecord> = emptyMap(),
    val instances: Map<String, InstanceRewindRecord> = emptyMap(),
    val sessions: List<GameSessionRecord> = emptyList(),
    val totalPlayTimeSeconds: Long = 0,
    val totalDeaths: Int = 0,
    val totalDistanceBlocks: Long = 0,
    val totalSessions: Int = 0,
    val crouchDistanceBlocks: Long = 0,
    val sprintDistanceBlocks: Long = 0,
    val mostCollectedBlockName: String = "None",
    val longestPlayedWorldName: String = "None",
    val blocksMined: Map<String, Int> = emptyMap()
)

object RewindManager : BasePersistentDataManager<RewindData>(
    fileName = "anymc_rewind_${java.time.LocalDate.now().year}.json",
    defaultValue = RewindData(),
    serializer = RewindData.serializer()
) {
    private val rewindScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json { ignoreUnknownKeys = true }
    private val targetYear = java.time.LocalDate.now().year

    init {
        loadBlocking()
        refreshStats()
    }

    private fun getYear(timestamp: String): Int {
        return try {
            Instant.parse(timestamp).atZone(ZoneId.systemDefault()).year
        } catch (_: Exception) {
            targetYear
        }
    }

    fun refreshStats() {
        rewindScope.launch {
            val activeAccount = AccountManager.activeAccount ?: return@launch
            val uuid = StatsManager.formatUuid(activeAccount.uuid)

            val installations = MinecraftManager.getVersions()
            val currentBaselines = data.value.baselineStats.toMutableMap()
            val isBaselineInitialized = data.value.version >= 4 && currentBaselines.isNotEmpty()

            val currentWorldStats = mutableMapOf<String, ParsedStats>()
            val worldNames = mutableMapOf<String, String>()

            for (inst in installations) {
                val instDir = MinecraftManager.getDirectory(inst.id)
                val savesDir = instDir.resolve("gameFiles").resolve("saves")
                if (!savesDir.exists()) continue

                val worlds = savesDir.listFiles { f -> f.isDirectory } ?: continue
                for (worldFolder in worlds) {
                    val statsFile = worldFolder.resolve("stats").resolve("$uuid.json")
                    if (!statsFile.exists()) continue

                    val worldInfo = parseMinecraftWorld(worldFolder)
                    val worldName = worldInfo?.name ?: worldFolder.name
                    worldNames[statsFile.absolutePath] = worldName

                    parseStats(statsFile)?.let { stats ->
                        currentWorldStats[statsFile.absolutePath] = stats
                    }
                }
            }

            if (!isBaselineInitialized) {
                currentBaselines.putAll(currentWorldStats)
            }

            var totalWorldTicks: Long = 0
            var totalDeaths = 0
            var totalLeaveGame = 0
            var totalDistCm: Long = 0
            var crouchDistCm: Long = 0
            var sprintDistCm: Long = 0
            val minedBlocks = mutableMapOf<String, Int>()
            var longestWorldName = "None"
            var longestWorldTicks: Long = 0

            currentWorldStats.forEach { (path, currentStats) ->
                val baseline = currentBaselines[path] ?: ParsedStats()

                // Calculate delta for this world in current year (subtracting prior year baseline)
                val deltaPlayTime = maxOf(0L, currentStats.playTime - baseline.playTime)
                val deltaDeaths = maxOf(0, currentStats.deaths - baseline.deaths)
                val deltaLeaveGame = maxOf(0, currentStats.leaveGame - baseline.leaveGame)
                val deltaTotalDist = maxOf(0L, currentStats.totalDist - baseline.totalDist)
                val deltaCrouchDist = maxOf(0L, currentStats.crouchDist - baseline.crouchDist)
                val deltaSprintDist = maxOf(0L, currentStats.sprintDist - baseline.sprintDist)

                totalWorldTicks += deltaPlayTime
                totalDeaths += deltaDeaths
                totalLeaveGame += deltaLeaveGame
                totalDistCm += deltaTotalDist
                crouchDistCm += deltaCrouchDist
                sprintDistCm += deltaSprintDist

                currentStats.minedBlocks.forEach { (blockId, currentCount) ->
                    val baseCount = baseline.minedBlocks[blockId] ?: 0
                    val diff = currentCount - baseCount
                    if (diff > 0) {
                        minedBlocks[blockId] = (minedBlocks[blockId] ?: 0) + diff
                    }
                }

                if (deltaPlayTime > longestWorldTicks) {
                    longestWorldTicks = deltaPlayTime
                    longestWorldName = worldNames[path] ?: "World"
                }
            }

            val currentYearSessions = data.value.sessions.filter { getYear(it.startTime) == targetYear }
            val sessionPlaytimeSeconds = currentYearSessions.sumOf { it.durationSeconds }

            val finalPlaytimeSeconds = maxOf(sessionPlaytimeSeconds, totalWorldTicks / 20)
            val mostMinedEntry = minedBlocks.maxByOrNull { it.value }
            val mostMinedBlockName = mostMinedEntry?.let {
                TranslationManager.getTranslatedBlockName(it.key)
            } ?: if (minedBlocks.isNotEmpty()) minedBlocks.keys.first() else "None"

            update { current ->
                current.copy(
                    version = 4,
                    baselineStats = currentBaselines,
                    totalPlayTimeSeconds = finalPlaytimeSeconds,
                    totalDeaths = totalDeaths,
                    totalDistanceBlocks = totalDistCm / 100,
                    totalSessions = maxOf(totalLeaveGame, currentYearSessions.size),
                    crouchDistanceBlocks = crouchDistCm / 100,
                    sprintDistanceBlocks = sprintDistCm / 100,
                    mostCollectedBlockName = mostMinedBlockName,
                    longestPlayedWorldName = longestWorldName,
                    blocksMined = minedBlocks
                )
            }
        }
    }

    private fun parseStats(file: File): ParsedStats? {
        return try {
            val content = file.readText()
            val root = json.parseToJsonElement(content).jsonObject

            if (root.containsKey("stats")) {
                val stats = root["stats"]?.jsonObject ?: return null
                val custom = stats["minecraft:custom"]?.jsonObject
                val mined = stats["minecraft:mined"]?.jsonObject

                val playTime = custom?.get("minecraft:play_time")?.jsonPrimitive?.long
                    ?: custom?.get("minecraft:play_one_minute")?.jsonPrimitive?.long
                    ?: 0L
                val deaths = custom?.get("minecraft:deaths")?.jsonPrimitive?.int ?: 0
                val leaveGame = custom?.get("minecraft:leave_game")?.jsonPrimitive?.int ?: 0

                var totalDist = 0L
                var crouchDist = 0L
                var sprintDist = 0L

                custom?.forEach { (key, value) ->
                    if (key.endsWith("_one_cm")) {
                        val dist = value.jsonPrimitive.long
                        totalDist += dist
                        if (key == "minecraft:crouch_one_cm") crouchDist = dist
                        if (key == "minecraft:sprint_one_cm") sprintDist = dist
                    }
                }

                val minedMap = mutableMapOf<String, Int>()
                mined?.forEach { (key, value) ->
                    minedMap[key] = value.jsonPrimitive.int
                }

                ParsedStats(playTime, deaths, leaveGame, totalDist, crouchDist, sprintDist, minedMap)
            } else {
                var playTime = 0L
                var deaths = 0
                var leaveGame = 0
                var totalDist = 0L
                var crouchDist = 0L
                var sprintDist = 0L
                val minedMap = mutableMapOf<String, Int>()

                root.forEach { (key, value) ->
                    val v = value.jsonPrimitive
                    when {
                        key == "stat.playOneMinute" -> playTime = v.long
                        key == "stat.deaths" -> deaths = v.int
                        key == "stat.leaveGame" -> leaveGame = v.int
                        key.startsWith("stat.mineBlock.") -> {
                            val id = key.substringAfter("stat.mineBlock.").replace(".", ":")
                            minedMap[id] = v.int
                        }
                        key.endsWith("OneCm") -> {
                            val dist = v.long
                            totalDist += dist
                            if (key == "stat.crouchOneCm") crouchDist = dist
                            if (key == "stat.sprintOneCm") sprintDist = dist
                        }
                    }
                }
                ParsedStats(playTime, deaths, leaveGame, totalDist, crouchDist, sprintDist, minedMap)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun recordLauncherStart() {
        val now = Instant.now().toString()
        update { current ->
            val startRecord = LauncherStartRecord(
                timestamp = now,
                os = PlatformUtils.getCurrentOS(),
                launcherVersion = "1.0"
            )
            current.copy(launcherStarts = current.launcherStarts + startRecord)
        }
    }

    fun recordAccountActivity(uuid: String, username: String, accountType: String) {
        update { current ->
            val accountsMap = current.accounts.toMutableMap()
            val existing = accountsMap[uuid]
            val now = Instant.now().toString()

            if (existing == null) {
                val newHistoryEntry = UsernameHistoryEntry(
                    username = username,
                    firstSeenAt = now,
                    lastSeenAt = now,
                    durationSeconds = 0
                )
                accountsMap[uuid] = AccountRewindRecord(
                    uuid = uuid,
                    currentUsername = username,
                    accountType = accountType,
                    usernameHistory = listOf(newHistoryEntry)
                )
            } else {
                val history = existing.usernameHistory.toMutableList()
                val lastEntry = history.lastOrNull()
                if (lastEntry != null && lastEntry.username.equals(username, ignoreCase = true)) {
                    val firstInstant = Instant.parse(lastEntry.firstSeenAt)
                    val duration = Duration.between(firstInstant, Instant.parse(now)).seconds
                    val updatedLast = lastEntry.copy(
                        lastSeenAt = now,
                        durationSeconds = duration
                    )
                    history[history.size - 1] = updatedLast
                    accountsMap[uuid] = existing.copy(currentUsername = username, usernameHistory = history)
                } else {
                    val newEntry = UsernameHistoryEntry(
                        username = username,
                        firstSeenAt = now,
                        lastSeenAt = now,
                        durationSeconds = 0
                    )
                    history.add(newEntry)
                    accountsMap[uuid] = existing.copy(currentUsername = username, usernameHistory = history)
                }
            }
            current.copy(accounts = accountsMap)
        }
    }

    fun recordInstanceActivity(id: String, name: String, instanceDir: File) {
        rewindScope.launch {
            val now = Instant.now().toString()
            val gameFilesDir = instanceDir.resolve("gameFiles")
            val modsDir = gameFilesDir.resolve("mods")
            val resourcePacksDir = gameFilesDir.resolve("resourcepacks")
            val shadersDir = gameFilesDir.resolve("shaderpacks")

            val mods = modsDir.listFiles()?.filter { it.isFile }?.map { it.name } ?: emptyList()
            val texturePacks = resourcePacksDir.listFiles()?.filter { it.isFile }?.map { it.name } ?: emptyList()
            val shaders = shadersDir.listFiles()?.filter { it.isFile && (it.name.endsWith(".zip") || it.name.endsWith(".zip.disabled")) }?.map { it.name } ?: emptyList()
            val activeShader = shaders.firstOrNull { !it.endsWith(".disabled") }

            update { current ->
                val instancesMap = current.instances.toMutableMap()
                val existing = instancesMap[id]

                val modHistory = existing?.modsHistory?.toMutableList() ?: mutableListOf()
                mods.forEach { modName ->
                    if (modHistory.none { it.modName == modName && it.removedAt == null }) {
                        modHistory.add(ModHistoryEntry(modName = modName, addedAt = now))
                    }
                }

                instancesMap[id] = InstanceRewindRecord(
                    id = id,
                    name = name,
                    createdAt = existing?.createdAt ?: now,
                    modsHistory = modHistory,
                    texturePacks = texturePacks,
                    shaders = shaders,
                    activeShader = activeShader
                )
                current.copy(instances = instancesMap)
            }
        }
    }

    fun startGameSession(sessionId: String, instanceId: String, instanceName: String, accountUuid: String, username: String, instanceDir: File): Job {
        val now = Instant.now().toString()

        val gameFiles = instanceDir.resolve("gameFiles")
        val modsDir = gameFiles.resolve("mods")
        val resourcePacksDir = gameFiles.resolve("resourcepacks")
        val shadersDir = gameFiles.resolve("shaderpacks")

        val mods = modsDir.listFiles()?.filter { it.isFile }?.map { it.name } ?: emptyList()
        val enabledMods = mods.count { !it.endsWith(".disabled") }
        val disabledMods = mods.count { it.endsWith(".disabled") }

        val texturePacks = resourcePacksDir.listFiles()?.filter { it.isFile }?.map { it.name } ?: emptyList()
        val shaders = shadersDir.listFiles()?.filter { it.isFile && (it.name.endsWith(".zip") || it.name.endsWith(".zip.disabled")) }?.map { it.name } ?: emptyList()
        val activeShader = shaders.firstOrNull { !it.endsWith(".disabled") }

        update { current ->
            val newSession = GameSessionRecord(
                sessionId = sessionId,
                instanceId = instanceId,
                instanceName = instanceName,
                accountUuid = accountUuid,
                username = username,
                startTime = now,
                exitStatus = "RUNNING",
                mods = mods,
                enabledModsCount = enabledMods,
                disabledModsCount = disabledMods,
                texturePacks = texturePacks,
                activeShader = activeShader
            )
            current.copy(sessions = current.sessions + newSession)
        }

        // Start 1-minute heartbeat ticker coroutine for crash-safe elapsed time tracking
        return rewindScope.launch {
            while (isActive) {
                delay(1.minutes)
                updateSessionHeartbeat(sessionId)
            }
        }
    }

    private fun updateSessionHeartbeat(sessionId: String) {
        val now = Instant.now().toString()
        update { current ->
            val sessionsList = current.sessions.map { session ->
                if (session.sessionId == sessionId) {
                    val startInstant = Instant.parse(session.startTime)
                    val elapsed = Duration.between(startInstant, Instant.now()).seconds

                    val instanceDir = MinecraftManager.getDirectory(session.instanceId)
                    val gameFiles = instanceDir.resolve("gameFiles")
                    val resourcePacksDir = gameFiles.resolve("resourcepacks")
                    val shadersDir = gameFiles.resolve("shaderpacks")

                    val texturePacks = resourcePacksDir.listFiles()?.filter { it.isFile }?.map { it.name } ?: session.texturePacks
                    val shaders = shadersDir.listFiles()?.filter { it.isFile && (it.name.endsWith(".zip") || it.name.endsWith(".zip.disabled")) }?.map { it.name } ?: emptyList()
                    val activeShader = shaders.firstOrNull { !it.endsWith(".disabled") }

                    val heartbeat = SessionHeartbeat(
                        timestamp = now,
                        elapsedSeconds = elapsed
                    )

                    session.copy(
                        durationSeconds = elapsed,
                        texturePacks = texturePacks,
                        activeShader = activeShader,
                        heartbeats = session.heartbeats + heartbeat
                    )
                } else {
                    session
                }
            }
            current.copy(sessions = sessionsList)
        }
    }

    fun endGameSession(sessionId: String, exitStatus: String, finalDurationSeconds: Long) {
        val now = Instant.now().toString()
        update { current ->
            val sessionsList = current.sessions.map { session ->
                if (session.sessionId == sessionId) {
                    session.copy(
                        endTime = now,
                        durationSeconds = finalDurationSeconds,
                        exitStatus = exitStatus
                    )
                } else {
                    session
                }
            }
            current.copy(sessions = sessionsList)
        }
        refreshStats()
    }
}
