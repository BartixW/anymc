/*
 * Copyright (C) 2026 BartixW
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.bartixw.anymc.screens.settings.v2.sections

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import anymc.shared.generated.resources.*
import com.bartixw.anymc.ANYMC_VERSION
import com.bartixw.anymc.core.system.SystemRegistryManager
import com.bartixw.anymc.core.updater.UpdateExecutor
import com.bartixw.anymc.core.updater.UpdateInfo
import com.bartixw.anymc.core.updater.UpdateManager
import com.bartixw.anymc.core.utils.PlatformUtils
import com.bartixw.anymc.managers.ConfigManager
import com.bartixw.anymc.screens.settings.v2.SettingsItemV2
import com.bartixw.anymc.ui.components.v2.Button
import com.bartixw.anymc.ui.components.v2.ButtonType
import com.bartixw.anymc.ui.components.v2.Checkbox
import com.bartixw.anymc.ui.components.v2.Dialog
import com.bartixw.anymc.ui.components.v2.Icon
import com.bartixw.anymc.ui.components.v2.Text
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource
import java.io.File
import kotlin.system.exitProcess

@Composable
fun AboutSectionV2(navController: NavController) {
    val imageBitmap = imageResource(Res.drawable.app_icon)
    val coroutineScope = rememberCoroutineScope()

    val config by ConfigManager.data.collectAsState(ConfigManager.data.value)
    var isChecking by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var noUpdateFound by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var updateCompleted by remember { mutableStateOf(false) }
    var preparedExtractedDir by remember { mutableStateOf<File?>(null) }
    var showUninstallDialog by remember { mutableStateOf(false) }
    var lastManualCheckTime by remember { mutableStateOf(0L) }
    var rateLimitHit by remember { mutableStateOf(false) }
    var buttonClickAmount by remember { mutableStateOf(0) }

    LazyColumn {
        item {
            SettingsItemV2(
                title = stringResource(Res.string.settings_section_about_title),
                icon = {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = null,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier
                            .size(32.dp)
                            .clickable {
                                if (buttonClickAmount <= 7) {
                                    buttonClickAmount++
                                } else {
                                    navController.navigate("debug")
                                }
                            }
                    )
                },
                description = stringResource(Res.string.settings_about_launcher_desc, ANYMC_VERSION)
            )
        }
        item {
            SettingsItemV2(
                title = stringResource(Res.string.settings_about_check_updates),
                description = if (isChecking) stringResource(Res.string.updater_checking) else stringResource(Res.string.updater_click_to_check),
                onClick = {
                    val now = System.currentTimeMillis()
                    if (now - lastManualCheckTime < 600_000L) {
                        rateLimitHit = true
                        return@SettingsItemV2
                    }
                    if (!isChecking && !isDownloading) {
                        lastManualCheckTime = now
                        coroutineScope.launch {
                            isChecking = true
                            noUpdateFound = false
                            try {
                                val client = HttpClient(CIO) {
                                    install(ContentNegotiation) {
                                        json(Json { ignoreUnknownKeys = true })
                                    }
                                }
                                val manager = UpdateManager(client, currentVersion = ANYMC_VERSION, apiHost = config.updateApiHost)
                                val info = manager.checkForUpdate()
                                if (info != null) {
                                    updateInfo = info
                                } else {
                                    noUpdateFound = true
                                }
                                client.close()
                            } catch (e: Exception) {
                                e.printStackTrace()
                                noUpdateFound = true
                            } finally {
                                isChecking = false
                            }
                        }
                    }
                }
            )
        }
        item {
            SettingsItemV2(
                title = stringResource(Res.string.settings_about_licenses),
                trailingContent = {
                    Icon(
                        resource = Res.drawable.ic_external,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                onClick = {
                    navController.navigate("settings/licenses")
                }
            )
        }
        item {
            SettingsItemV2(
                title = stringResource(Res.string.settings_about_credits),
                trailingContent = {
                    Icon(
                        resource = Res.drawable.ic_external,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                onClick = {
                    navController.navigate("settings/credits")
                }
            )
        }
        //item {
        //    SettingsItemV2(
        //        title = "State Simulation",
        //        description = "Simulate Minecraft and Download statuses",
        //        onClick = {
        //            navController.navigate("debug/simulation")
        //        }
        //    )
        //}
        item {
            SettingsItemV2(
                title = stringResource(Res.string.settings_uninstall_title),
                description = stringResource(Res.string.settings_uninstall_desc),
                trailingContent = {
                    Button(
                        content = { Text(stringResource(Res.string.settings_uninstall_confirm_btn)) },
                        type = ButtonType.Destructive,
                        onClick = { showUninstallDialog = true }
                    )
                }
            )
        }
    }

    if (showUninstallDialog) {
        var deleteUserData by remember { mutableStateOf(false) }
        var deleteSharedStorage by remember { mutableStateOf(false) }
        Dialog(
            onDismissRequest = { showUninstallDialog = false },
            title = { Text(stringResource(Res.string.settings_uninstall_dialog_title)) },
            buttons = {
                Button(
                    content = { Text(stringResource(Res.string.common_cancel)) },
                    type = ButtonType.Secondary,
                    onClick = { showUninstallDialog = false }
                )
                Button(
                    content = { Text(stringResource(Res.string.settings_uninstall_confirm_btn)) },
                    type = ButtonType.Destructive,
                    onClick = {
                        SystemRegistryManager.uninstallLauncher(
                            deleteUserData = deleteUserData,
                            deleteSharedStorage = deleteSharedStorage
                        )
                        exitProcess(0)
                    }
                )
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(Res.string.settings_uninstall_dialog_desc))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = deleteUserData,
                        onCheckedChange = { deleteUserData = it }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.settings_uninstall_delete_data))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = deleteSharedStorage,
                        onCheckedChange = { deleteSharedStorage = it }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.settings_uninstall_delete_storage))
                }
            }
        }
    }

    if (rateLimitHit) {
        Dialog(
            onDismissRequest = { rateLimitHit = false },
            title = { Text(stringResource(Res.string.updater_rate_limit_title)) },
            buttons = {
                Button(
                    content = { Text(stringResource(Res.string.common_ok)) },
                    onClick = { rateLimitHit = false },
                    type = ButtonType.Primary
                )
            }
        ) {
            Text(stringResource(Res.string.updater_rate_limit_desc))
        }
    }

    if (noUpdateFound) {
        Dialog(
            onDismissRequest = { noUpdateFound = false },
            title = { Text(stringResource(Res.string.updater_no_found_title)) },
            buttons = {
                Button(
                    content = { Text(stringResource(Res.string.common_ok)) },
                    onClick = { noUpdateFound = false },
                    type = ButtonType.Primary
                )
            }
        ) {
            Text(stringResource(Res.string.updater_no_found_desc))
        }
    }

    updateInfo?.let { info ->
        Dialog(
            onDismissRequest = { if (!isDownloading) updateInfo = null },
            title = { Text(stringResource(Res.string.updater_title, info.latestVersion)) },
            buttons = {
                if (!isDownloading && !updateCompleted) {
                    Button(
                        content = { Text(stringResource(Res.string.updater_download_and_update)) },
                        onClick = {
                            coroutineScope.launch {
                                isDownloading = true
                                try {
                                    val client = HttpClient(CIO) {
                                        install(ContentNegotiation) {
                                            json(Json { ignoreUnknownKeys = true })
                                        }
                                    }
                                    val executor = UpdateExecutor()
                                    val extracted = executor.downloadAndPrepareUpdate(client, info) { progress ->
                                        downloadProgress = progress
                                    }
                                    preparedExtractedDir = extracted
                                    updateCompleted = true
                                    client.close()
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                } finally {
                                    isDownloading = false
                                }
                            }
                        },
                        type = ButtonType.Primary
                    )
                }
                if (updateCompleted) {
                    Button(
                        content = { Text(stringResource(Res.string.updater_restart_and_apply)) },
                        onClick = {
                            preparedExtractedDir?.let {
                                UpdateExecutor().applyUpdateAndRestart(it)
                            } ?: exitProcess(0)
                        },
                        type = ButtonType.Primary
                    )
                }
                Button(
                    content = { Text(stringResource(if (updateCompleted) Res.string.common_close else Res.string.common_cancel)) },
                    onClick = {
                        if (updateCompleted) {
                            exitProcess(0)
                        } else {
                            updateInfo = null
                        }
                    },
                    type = ButtonType.Secondary
                )
            }
        ) {
            Column {
                Text(stringResource(Res.string.updater_message, info.latestVersion))
                Spacer(Modifier.size(8.dp))
                if (isDownloading) {
                    Text(stringResource(Res.string.updater_downloading, (downloadProgress * 100).toInt()))
                } else if (updateCompleted) {
                    Text(stringResource(Res.string.updater_installed_success))
                } else {
                    info.releaseNotes?.let {
                        Spacer(Modifier.size(8.dp))
                        Text(stringResource(Res.string.updater_release_notes))
                        Text(it)
                    }
                }
            }
        }
    }
}
