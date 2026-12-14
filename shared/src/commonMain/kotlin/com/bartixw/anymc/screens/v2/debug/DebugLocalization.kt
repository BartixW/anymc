package com.bartixw.anymc.screens.v2.debug

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import anymc.shared.generated.resources.Res
import anymc.shared.generated.resources.allStringResources
import com.bartixw.anymc.ui.components.v2.Button
import com.bartixw.anymc.ui.components.v2.Text
import com.bartixw.anymc.ui.components.v2.TopAppBar
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DebugLocalization(navController: NavController) {
    Column {
        TopAppBar(
            navController = navController,
            title = { Text("Debug menu - Localization") },
            actions = {}
        )

        LazyColumn {
            items(Res.allStringResources.toList()) { (name, value) ->
                Text("$name: ${stringResource(value)}")
            }
        }
    }
}