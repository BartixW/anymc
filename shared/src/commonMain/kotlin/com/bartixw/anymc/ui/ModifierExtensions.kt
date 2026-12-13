/*
 * Copyright (C) 2026 BartixW
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.bartixw.anymc.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.leftBorder(
    leftWidth: Dp = 0.dp,
    leftColor: Color = Color.Transparent
): Modifier = this.drawWithContent {
    drawContent()

    val leftPx = leftWidth.toPx()

    if (leftPx > 0) {
        drawRect(
            color = leftColor,
            topLeft = Offset(0f, 0f),
            size = Size(leftPx, size.height)
        )
    }
}

fun Modifier.rightBorder(
    rightWidth: Dp = 0.dp,
    rightColor: Color = Color.Transparent,
): Modifier = this.drawWithContent {
    drawContent()

    val rightPx = rightWidth.toPx()

    if (rightPx > 0) {
        drawRect(
            color = rightColor,
            topLeft = Offset(size.width - rightPx, 0f),
            size = Size(rightPx, size.height)
        )
    }
}

fun Modifier.topBorder(
    topWidth: Dp = 0.dp,
    topColor: Color = Color.Transparent,
): Modifier = this.drawWithContent {
    drawContent()

    val topPx = topWidth.toPx()

    if (topPx > 0) {
        drawRect(
            color = topColor,
            topLeft = Offset(0f, 0f),
            size = Size(size.width, topPx)
        )
    }
}

fun Modifier.bottomBorder(
    bottomWidth: Dp = 0.dp,
    bottomColor: Color = Color.Transparent
): Modifier = this.drawWithContent {
    drawContent()

    val bottomPx = bottomWidth.toPx()

    if (bottomPx > 0) {
        drawRect(
            color = bottomColor,
            topLeft = Offset(0f, size.height - bottomPx),
            size = Size(size.width, bottomPx)
        )
    }
}