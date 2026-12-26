/*
 * Copyright (C) 2026 BartixW
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.bartixw.anymc.screens.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import anymc.shared.generated.resources.*
import com.bartixw.anymc.managers.ConfigManager
import com.bartixw.anymc.managers.TextureManager
import com.bartixw.anymc.mc3d.Mc3DController
import com.bartixw.anymc.ui.components.v2.Button
import com.bartixw.anymc.ui.components.v2.ButtonType
import com.bartixw.anymc.ui.components.v2.LoadingIndicator
import com.bartixw.anymc.ui.components.v2.Text
import com.bartixw.anymc.ui.theme.MinecraftTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun DownloadTexturesScreen(navController: NavController) {
    var progressStep by remember { mutableStateOf("") }
    var downloadFailed by remember { mutableStateOf(false) }
    var triggerDownload by remember { mutableStateOf(0) }

    fun proceedToNext() {
        Mc3DController.init()
        val targetRoute = if (ConfigManager.data.value.isNew) "welcome" else "main"
        navController.navigate(targetRoute) {
            popUpTo("welcome/download_textures") { inclusive = true }
            launchSingleTop = true
        }
    }

    LaunchedEffect(triggerDownload) {
        downloadFailed = false
        val success = TextureManager.ensureTexturesDownloaded { step ->
            progressStep = step
        }
        if (success) {
            proceedToNext()
        } else {
            downloadFailed = true
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (!downloadFailed) {
            LoadingIndicator()
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(Res.string.texture_download_message),
                style = MinecraftTheme.typographyPixel.copy(textAlign = TextAlign.Center),
            )
            if (progressStep.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = progressStep,
                    style = MinecraftTheme.typographyPixel.copy(textAlign = TextAlign.Center),
                )
            }
        } else {
            Text(
                text = stringResource(Res.string.texture_download_failed),
                style = MinecraftTheme.typographyPixel.copy(textAlign = TextAlign.Center),
            )
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.Center) {
                Button(
                    content = { Text(stringResource(Res.string.texture_download_retry)) },
                    type = ButtonType.Primary,
                    onClick = { triggerDownload++ }
                )
                Spacer(Modifier.width(16.dp))
                Button(
                    content = { Text(stringResource(Res.string.texture_download_skip)) },
                    type = ButtonType.Secondary,
                    onClick = { proceedToNext() }
                )
            }
        }
    }
}
