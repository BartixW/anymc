/*
 * Copyright (C) 2026 BartixW
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.bartixw.anymc.rewind

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import anymc.shared.generated.resources.Res
import anymc.shared.generated.resources.app_icon
import anymc.shared.generated.resources.ic_close
import anymc.shared.generated.resources.ic_compass
import anymc.shared.generated.resources.ic_globe
import anymc.shared.generated.resources.ic_hourglass
import anymc.shared.generated.resources.ic_maximize
import anymc.shared.generated.resources.ic_medal
import anymc.shared.generated.resources.ic_minimize
import anymc.shared.generated.resources.ic_plugin
import anymc.shared.generated.resources.ic_restore
import anymc.shared.generated.resources.ic_spark
import anymc.shared.generated.resources.ic_sword
import anymc.shared.generated.resources.ic_warning
import anymc.shared.generated.resources.rewind_badge
import anymc.shared.generated.resources.rewind_close_btn
import anymc.shared.generated.resources.rewind_collected_subtitle
import anymc.shared.generated.resources.rewind_complete
import anymc.shared.generated.resources.rewind_complete_desc
import anymc.shared.generated.resources.rewind_deaths_subtitle
import anymc.shared.generated.resources.rewind_distance_subtitle
import anymc.shared.generated.resources.rewind_exploration_journey
import anymc.shared.generated.resources.rewind_favorite_shader
import anymc.shared.generated.resources.rewind_finish
import anymc.shared.generated.resources.rewind_game_sessions
import anymc.shared.generated.resources.rewind_instance
import anymc.shared.generated.resources.rewind_intro_greeting
import anymc.shared.generated.resources.rewind_intro_subtitle
import anymc.shared.generated.resources.rewind_launcher_launches
import anymc.shared.generated.resources.rewind_launches_subtitle
import anymc.shared.generated.resources.rewind_longest_instance
import anymc.shared.generated.resources.rewind_mods_shaders
import anymc.shared.generated.resources.rewind_mods_subtitle
import anymc.shared.generated.resources.rewind_next
import anymc.shared.generated.resources.rewind_not_available
import anymc.shared.generated.resources.rewind_not_available_desc
import anymc.shared.generated.resources.rewind_playtime_subtitle
import anymc.shared.generated.resources.rewind_previous
import anymc.shared.generated.resources.rewind_sessions_subtitle
import anymc.shared.generated.resources.rewind_shader_subtitle
import anymc.shared.generated.resources.rewind_slide_counter
import anymc.shared.generated.resources.rewind_sneaking
import anymc.shared.generated.resources.rewind_sneaking_subtitle
import anymc.shared.generated.resources.rewind_sprinting
import anymc.shared.generated.resources.rewind_sprint_subtitle
import anymc.shared.generated.resources.rewind_survival_crafting
import anymc.shared.generated.resources.rewind_time_dedication
import anymc.shared.generated.resources.rewind_title
import anymc.shared.generated.resources.rewind_top_collected
import anymc.shared.generated.resources.rewind_total_deaths
import anymc.shared.generated.resources.rewind_total_distance
import anymc.shared.generated.resources.rewind_total_mods
import anymc.shared.generated.resources.rewind_total_playtime
import com.bartixw.anymc.managers.RewindManager
import com.bartixw.anymc.managers.StatsManager
import com.bartixw.anymc.ui.components.v2.Button
import com.bartixw.anymc.ui.components.v2.ButtonType
import com.bartixw.anymc.ui.components.v2.Icon
import com.bartixw.anymc.ui.components.v2.Text
import com.bartixw.anymc.ui.theme.MinecraftTheme
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RewindApp(
    isMaximized: Boolean = false,
    onMinimize: () -> Unit = {},
    onRestore: () -> Unit = {},
    onMaximize: () -> Unit = {},
    onClose: () -> Unit = {},
    windowDraggableArea: @Composable (Modifier, @Composable () -> Unit) -> Unit = { modifier, content ->
        Box(modifier) { content() }
    }
) {
    val primary = MinecraftTheme.colors.genericPrimary
    val textWhite = Color.White
    val textLightGray = Color.LightGray

    val rewindData by RewindManager.data.collectAsState()

    var currentSlide by remember { mutableStateOf(0) }

    val hasData = rewindData.launcherStarts.isNotEmpty() ||
            rewindData.sessions.isNotEmpty() ||
            rewindData.totalPlayTimeSeconds > 0 ||
            rewindData.instances.isNotEmpty() ||
            rewindData.totalSessions > 0

    val totalSlides = if (hasData) 7 else 1

    val totalSessionsCount = if (rewindData.totalSessions > 0) rewindData.totalSessions else rewindData.sessions.size
    val totalPlaytimeSeconds = if (rewindData.totalPlayTimeSeconds > 0) rewindData.totalPlayTimeSeconds else rewindData.sessions.sumOf { it.durationSeconds }
    val totalPlaytimeHours = totalPlaytimeSeconds / 3600

    val totalDistanceBlocks = rewindData.totalDistanceBlocks
    val totalDistanceKm = totalDistanceBlocks / 1000.0

    val totalDeaths = rewindData.totalDeaths
    val favoriteBlock = if (rewindData.mostCollectedBlockName.isNotBlank() && rewindData.mostCollectedBlockName != "None") {
        rewindData.mostCollectedBlockName
    } else {
        "None recorded"
    }

    val topInstance = rewindData.instances.values.maxByOrNull { it.modsHistory.size }
    val topInstanceName = topInstance?.name
        ?: if (rewindData.longestPlayedWorldName.isNotBlank() && rewindData.longestPlayedWorldName != "None") {
            rewindData.longestPlayedWorldName
        } else {
            "No worlds recorded yet"
        }

    val totalModsLoaded = topInstance?.modsHistory?.size ?: rewindData.instances.values.sumOf { it.modsHistory.size }
    val activeShaderName = topInstance?.activeShader ?: "None"

    val launcherStartsCount = rewindData.launcherStarts.size
    val username = rewindData.accounts.values.firstOrNull()?.currentUsername ?: "Player"

    MinecraftTheme {
        Column(
            modifier = Modifier
                .background(
                    Color.Black
                        .copy(alpha = 0.92f)
                        .compositeOver(primary.copy(alpha = 0.10f))
                )
                .fillMaxSize()
        ) {
            windowDraggableArea(
                Modifier.padding(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Image(
                            bitmap = imageResource(Res.drawable.app_icon),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            stringResource(Res.string.rewind_title),
                            style = MinecraftTheme.typographyAnyMC.merge(baselineShift = BaselineShift(0.3f))
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(5.dp)
                    ) {
                        WindowControlButton(Res.drawable.ic_minimize, primary, onClick = onMinimize)
                        WindowControlButton(
                            if (isMaximized) Res.drawable.ic_restore else Res.drawable.ic_maximize,
                            primary,
                            onClick = onMaximize
                        )
                        WindowControlButton(Res.drawable.ic_close, primary, onClick = onClose)
                    }
                }
            }

            if (!hasData) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    RewindCard(primary = primary) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    resource = Res.drawable.ic_warning,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    stringResource(Res.string.rewind_not_available),
                                    style = MinecraftTheme.typographyAnyMC.copy(fontSize = 22.sp, color = textWhite, textAlign = TextAlign.Center)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                stringResource(Res.string.rewind_not_available_desc),
                                style = MinecraftTheme.typographyPixel.copy(fontSize = 14.sp, color = textWhite, textAlign = TextAlign.Center)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                content = { Text(stringResource(Res.string.rewind_close_btn)) },
                                type = ButtonType.Primary,
                                onClick = onClose
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (i in 0 until totalSlides) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    color = if (i <= currentSlide) primary else primary.copy(alpha = 0.25f)
                                )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = currentSlide,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(250)) togetherWith
                                    fadeOut(animationSpec = tween(250))
                        }
                    ) { slide ->
                        when (slide) {
                            0 -> RewindIntroSlide(primary = primary, textWhite = textWhite, textLightGray = textLightGray, username = username)
                            1 -> RewindPlaytimeSlide(
                                hours = totalPlaytimeHours,
                                sessions = totalSessionsCount,
                                starts = launcherStartsCount,
                                primary = primary,
                                textWhite = textWhite,
                                textLightGray = textLightGray
                            )
                            2 -> RewindJourneySlide(
                                distanceKm = totalDistanceKm,
                                crouchKm = rewindData.crouchDistanceBlocks / 1000.0,
                                sprintKm = rewindData.sprintDistanceBlocks / 1000.0,
                                primary = primary,
                                textWhite = textWhite,
                                textLightGray = textLightGray
                            )
                            3 -> RewindSurvivalSlide(
                                deaths = totalDeaths,
                                favoriteBlock = favoriteBlock,
                                primary = primary,
                                textWhite = textWhite,
                                textLightGray = textLightGray
                            )
                            4 -> RewindInstanceSlide(
                                topInstance = topInstanceName,
                                primary = primary,
                                textWhite = textWhite,
                                textLightGray = textLightGray
                            )
                            5 -> RewindModsSlide(
                                modsCount = totalModsLoaded,
                                activeShader = activeShaderName,
                                primary = primary,
                                textWhite = textWhite,
                                textLightGray = textLightGray
                            )
                            6 -> RewindSummarySlide(
                                username = username,
                                hours = totalPlaytimeHours,
                                primary = primary,
                                textWhite = textWhite,
                                onClose = onClose
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        content = { Text(stringResource(Res.string.rewind_previous)) },
                        type = ButtonType.Secondary,
                        disabled = currentSlide == 0,
                        onClick = { if (currentSlide > 0) currentSlide-- }
                    )

                    Text(
                        text = stringResource(Res.string.rewind_slide_counter, currentSlide + 1, totalSlides),
                        style = MinecraftTheme.typographyPixel.copy(
                            color = textLightGray,
                            fontSize = 14.sp
                        )
                    )

                    Button(
                        content = { Text(if (currentSlide == totalSlides - 1) stringResource(Res.string.rewind_finish) else stringResource(Res.string.rewind_next)) },
                        type = ButtonType.Primary,
                        onClick = {
                            if (currentSlide < totalSlides - 1) {
                                currentSlide++
                            } else {
                                onClose()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WindowControlButton(resource: org.jetbrains.compose.resources.DrawableResource, primary: Color, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(28.dp)
            .drawBehind {
                val offsetPx = 2.dp.toPx()
                drawRect(
                    color = primary.copy(alpha = 0.45f),
                    topLeft = Offset(offsetPx, offsetPx),
                    size = size
                )
                drawRect(
                    color = Color.Black.copy(alpha = 0.7f)
                )
            }
            .border(width = 2.dp, color = primary)
            .clickable(onClick = onClick)
    ) {
        Icon(
            resource = resource,
            contentDescription = null,
            tint = primary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun RewindIntroSlide(primary: Color, textWhite: Color, textLightGray: Color, username: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                resource = Res.drawable.ic_spark,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = stringResource(Res.string.rewind_title),
                style = MinecraftTheme.typographyAnyMC.copy(
                    fontSize = 28.sp,
                    color = textWhite,
                    textAlign = TextAlign.Center
                )
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.rewind_intro_greeting, username),
            style = MinecraftTheme.typographyPixel.copy(
                fontSize = 16.sp,
                color = textWhite,
                textAlign = TextAlign.Center
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        RewindCard(primary = primary) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Real Tracked Stats • Worlds & Instances • Survival Records",
                    style = MinecraftTheme.typographyPixel.copy(fontSize = 12.sp, color = textWhite, textAlign = TextAlign.Center)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.rewind_intro_subtitle),
                    style = MinecraftTheme.typographyPixel.copy(fontSize = 14.sp, color = textLightGray, textAlign = TextAlign.Center)
                )
            }
        }
    }
}

@Composable
fun RewindPlaytimeSlide(hours: Long, sessions: Int, starts: Int, primary: Color, textWhite: Color, textLightGray: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                resource = Res.drawable.ic_hourglass,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = stringResource(Res.string.rewind_time_dedication),
                style = MinecraftTheme.typographyAnyMC.copy(
                    fontSize = 24.sp,
                    color = textWhite,
                    textAlign = TextAlign.Center
                )
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            RewindStatCard(
                title = stringResource(Res.string.rewind_total_playtime),
                value = "$hours h",
                subtitle = stringResource(Res.string.rewind_playtime_subtitle),
                primary = primary,
                textWhite = textWhite,
                textLightGray = textLightGray,
                modifier = Modifier.weight(1f)
            )
            RewindStatCard(
                title = stringResource(Res.string.rewind_game_sessions),
                value = "$sessions",
                subtitle = stringResource(Res.string.rewind_sessions_subtitle),
                primary = primary,
                textWhite = textWhite,
                textLightGray = textLightGray,
                modifier = Modifier.weight(1f)
            )
            RewindStatCard(
                title = stringResource(Res.string.rewind_launcher_launches),
                value = "$starts",
                subtitle = stringResource(Res.string.rewind_launches_subtitle),
                primary = primary,
                textWhite = textWhite,
                textLightGray = textLightGray,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RewindJourneySlide(distanceKm: Double, crouchKm: Double, sprintKm: Double, primary: Color, textWhite: Color, textLightGray: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                resource = Res.drawable.ic_compass,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = stringResource(Res.string.rewind_exploration_journey),
                style = MinecraftTheme.typographyAnyMC.copy(
                    fontSize = 24.sp,
                    color = textWhite,
                    textAlign = TextAlign.Center
                )
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            RewindStatCard(
                title = stringResource(Res.string.rewind_total_distance),
                value = "%.1f km".format(distanceKm),
                subtitle = stringResource(Res.string.rewind_distance_subtitle),
                primary = primary,
                textWhite = textWhite,
                textLightGray = textLightGray,
                modifier = Modifier.weight(1f)
            )
            RewindStatCard(
                title = stringResource(Res.string.rewind_sprinting),
                value = "%.1f km".format(sprintKm),
                subtitle = stringResource(Res.string.rewind_sprint_subtitle),
                primary = primary,
                textWhite = textWhite,
                textLightGray = textLightGray,
                modifier = Modifier.weight(1f)
            )
            RewindStatCard(
                title = stringResource(Res.string.rewind_sneaking),
                value = "%.1f km".format(crouchKm),
                subtitle = stringResource(Res.string.rewind_sneaking_subtitle),
                primary = primary,
                textWhite = textWhite,
                textLightGray = textLightGray,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RewindSurvivalSlide(deaths: Int, favoriteBlock: String, primary: Color, textWhite: Color, textLightGray: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                resource = Res.drawable.ic_sword,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = stringResource(Res.string.rewind_survival_crafting),
                style = MinecraftTheme.typographyAnyMC.copy(
                    fontSize = 24.sp,
                    color = textWhite,
                    textAlign = TextAlign.Center
                )
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            RewindStatCard(
                title = stringResource(Res.string.rewind_total_deaths),
                value = "$deaths",
                subtitle = stringResource(Res.string.rewind_deaths_subtitle),
                primary = primary,
                textWhite = textWhite,
                textLightGray = textLightGray,
                modifier = Modifier.weight(1f)
            )
            RewindStatCard(
                title = stringResource(Res.string.rewind_top_collected),
                value = favoriteBlock,
                subtitle = stringResource(Res.string.rewind_collected_subtitle),
                primary = primary,
                textWhite = textWhite,
                textLightGray = textLightGray,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RewindInstanceSlide(topInstance: String, primary: Color, textWhite: Color, textLightGray: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                resource = Res.drawable.ic_globe,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = stringResource(Res.string.rewind_instance),
                style = MinecraftTheme.typographyAnyMC.copy(
                    fontSize = 24.sp,
                    color = textWhite,
                    textAlign = TextAlign.Center
                )
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        RewindCard(primary = primary) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(Res.string.rewind_longest_instance),
                    style = MinecraftTheme.typographyPixel.copy(fontSize = 14.sp, color = textLightGray, textAlign = TextAlign.Center)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = topInstance.uppercase(),
                    style = MinecraftTheme.typographyAnyMC.copy(fontSize = 22.sp, color = textWhite, textAlign = TextAlign.Center)
                )
            }
        }
    }
}

@Composable
fun RewindModsSlide(modsCount: Int, activeShader: String, primary: Color, textWhite: Color, textLightGray: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                resource = Res.drawable.ic_plugin,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = stringResource(Res.string.rewind_mods_shaders),
                style = MinecraftTheme.typographyAnyMC.copy(
                    fontSize = 24.sp,
                    color = textWhite,
                    textAlign = TextAlign.Center
                )
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            RewindStatCard(
                title = stringResource(Res.string.rewind_total_mods),
                value = "$modsCount",
                subtitle = stringResource(Res.string.rewind_mods_subtitle),
                primary = primary,
                textWhite = textWhite,
                textLightGray = textLightGray,
                modifier = Modifier.weight(1f)
            )
            RewindStatCard(
                title = stringResource(Res.string.rewind_favorite_shader),
                value = activeShader,
                subtitle = stringResource(Res.string.rewind_shader_subtitle),
                primary = primary,
                textWhite = textWhite,
                textLightGray = textLightGray,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun RewindSummarySlide(username: String, hours: Long, primary: Color, textWhite: Color, onClose: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                resource = Res.drawable.ic_medal,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = stringResource(Res.string.rewind_complete),
                style = MinecraftTheme.typographyAnyMC.copy(
                    fontSize = 24.sp,
                    color = textWhite,
                    textAlign = TextAlign.Center
                )
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.rewind_complete_desc, username, hours),
            style = MinecraftTheme.typographyPixel.copy(
                fontSize = 16.sp,
                color = textWhite,
                textAlign = TextAlign.Center
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun RewindCard(primary: Color, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val offsetPx = 4.dp.toPx()
                drawRect(
                    color = primary.copy(alpha = 0.3f),
                    topLeft = Offset(offsetPx, offsetPx),
                    size = size
                )
                drawRect(
                    color = Color.Black.copy(alpha = 0.8f)
                )
            }
            .border(width = 2.dp, color = primary)
    ) {
        content()
    }
}

@Composable
fun RewindStatCard(title: String, value: String, subtitle: String, primary: Color, textWhite: Color, textLightGray: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .drawBehind {
                val offsetPx = 3.dp.toPx()
                drawRect(
                    color = primary.copy(alpha = 0.3f),
                    topLeft = Offset(offsetPx, offsetPx),
                    size = size
                )
                drawRect(
                    color = Color.Black.copy(alpha = 0.8f)
                )
            }
            .border(width = 2.dp, color = primary)
            .padding(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                title,
                style = MinecraftTheme.typographyPixel.copy(fontSize = 12.sp, color = textLightGray, textAlign = TextAlign.Center)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                style = MinecraftTheme.typographyPixel.copy(fontSize = 18.sp, color = textWhite, textAlign = TextAlign.Center)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                subtitle,
                style = MinecraftTheme.typographyPixel.copy(fontSize = 10.sp, color = textLightGray, textAlign = TextAlign.Center)
            )
        }
    }
}
