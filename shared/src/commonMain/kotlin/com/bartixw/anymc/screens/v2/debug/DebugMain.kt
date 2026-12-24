package com.bartixw.anymc.screens.v2.debug

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import anymc.shared.generated.resources.Res
import anymc.shared.generated.resources.settings_adv_refreshed_ui_desc
import anymc.shared.generated.resources.settings_adv_refreshed_ui_title
import com.bartixw.anymc.managers.ConfigManager
import com.bartixw.anymc.screens.settings.v2.SettingsItemV2
import com.bartixw.anymc.state.RewindState
import com.bartixw.anymc.ui.components.v2.Button
import com.bartixw.anymc.ui.components.v2.Checkbox
import com.bartixw.anymc.ui.components.v2.Text
import com.bartixw.anymc.ui.components.v2.TopAppBar
import org.jetbrains.compose.resources.stringResource

@Composable
fun DebugMainScreen(navController: NavController) {
    val config by ConfigManager.data.collectAsState()

    Column {
        TopAppBar(
            navController = navController,
            title = { Text("Debug menu") },
            actions = {}
        )

        Button(
            content = { Text("Localization") },
            onClick = { navController.navigate("debug/localization") }
        )
        Button(
            content = { Text("State Simulation") },
            onClick = { navController.navigate("debug/state_simulation") }
        )
        Button(
            content = { Text("UI v2 Test") },
            onClick = { navController.navigate("debug/component_test") }
        )
        Button(
            content = { Text("Icons") },
            onClick = { navController.navigate("debug/icons") }
        )
        Button(
            content = { Text("Open Rewind screen") },
            onClick = { RewindState.launchRewind() }
        )
        Text("Deprecated features:")
        SettingsItemV2(
            title = stringResource(Res.string.settings_adv_refreshed_ui_title),
            description = stringResource(Res.string.settings_adv_refreshed_ui_desc),
            trailingContent = {
                Checkbox(
                    checked = config.refreshedUI,
                    onCheckedChange = { checked ->
                        ConfigManager.update {
                            it.copy(
                                refreshedUI = checked
                            )
                        }
                    }
                )
            }
        )
        SettingsItemV2(
            title = "Disable pixel styled UI (beta)",
            description = "Disables pixel styled UI",
            trailingContent = {
                Checkbox(
                    checked = config.nonPixelUI,
                    onCheckedChange = { checked ->
                        ConfigManager.update {
                            it.copy(
                                nonPixelUI = checked
                            )
                        }
                    }
                )
            }
        )
    }
}