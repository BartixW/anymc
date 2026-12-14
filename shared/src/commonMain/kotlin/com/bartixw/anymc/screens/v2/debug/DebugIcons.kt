package com.bartixw.anymc.screens.v2.debug

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import anymc.shared.generated.resources.Res
import anymc.shared.generated.resources.allDrawableResources
import anymc.shared.generated.resources.allStringResources
import com.bartixw.anymc.ui.components.v2.Icon
import com.bartixw.anymc.ui.components.v2.Text
import com.bartixw.anymc.ui.components.v2.TopAppBar
import com.jme3.opencl.Image
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DebugIcons(navController: NavController) {
    Column {
        TopAppBar(
            navController = navController,
            title = { Text("Debug menu - Images") },
            actions = {}
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 200.dp),
            modifier = Modifier.weight(1f).fillMaxHeight(),
        ) {
            items(Res.allDrawableResources.toList()) { (name, icon) ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            bitmap = imageResource(icon),
                            contentDescription = null,
                            modifier = Modifier.size(8.dp),
                            filterQuality = FilterQuality.None
                        )
                        Image(
                            bitmap = imageResource(icon),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            filterQuality = FilterQuality.None
                        )
                        Image(
                            bitmap = imageResource(icon),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                            filterQuality = FilterQuality.None
                        )
                        Image(
                            bitmap = imageResource(icon),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            filterQuality = FilterQuality.None
                        )
                    }
                    Text(name)
                }
            }
        }
    }
}