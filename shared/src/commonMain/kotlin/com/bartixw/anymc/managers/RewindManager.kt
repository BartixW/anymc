/*
 * Copyright (C) 2026 BartixW
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.bartixw.anymc.managers

import com.bartixw.anymc.core.utils.PlatformUtils
import kotlinx.coroutines.*
import kotlinx.serialization.Serializable
import java.io.File
import java.time.Duration
import java.time.Instant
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
data class RewindData(
    val version: Int = 1,
    val launcherStarts: List<LauncherStartRecord> = emptyList(),
    val accounts: Map<String, AccountRewindRecord> = emptyMap(),
    val instances: Map<String, InstanceRewindRecord> = emptyMap(),
    val sessions: List<GameSessionRecord> = emptyList()
)

object RewindManager : BasePersistentDataManager<RewindData>(
    fileName = "anymc_rewind_${java.time.LocalDate.now().year}.json",
    defaultValue = RewindData(),
    serializer = RewindData.serializer()
) {
    private val rewindScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        loadBlocking()
    }

    fun recordLauncherStart() {
        update { current ->
            val startRecord = LauncherStartRecord(
                timestamp = Instant.now().toString(),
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

                    // Inspect instance directory for mid-game shader and resource pack updates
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
    }
}
