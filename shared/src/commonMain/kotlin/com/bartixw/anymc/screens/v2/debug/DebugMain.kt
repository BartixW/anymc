package com.bartixw.anymc.screens.v2.debug

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.bartixw.anymc.ui.components.v2.Button
import com.bartixw.anymc.ui.components.v2.Text
import com.bartixw.anymc.ui.components.v2.TopAppBar

@Composable
fun DebugMainScreen(navController: NavController) {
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
    }
}