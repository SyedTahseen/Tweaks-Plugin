package com.forge.tweaks

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

internal object Vectors {
    private const val FRAME =
        "M3,5h2V3C3.9,3 3,3.9 3,5zM3,13h2v-2H3V13zM7,21h2v-2H7V21zM3,9h2V7H3V9zM13,3h-2v2h2V3zM19,3v2h2C21,3.9 20.1,3 19,3zM5,21v-2H3C3,20.1 3.9,21 5,21zM3,17h2v-2H3V17zM9,3H7v2h2V3zM11,21h2v-2h-2V21zM19,13h2v-2h-2V13zM19,21c1.1,0 2,-0.9 2,-2h-2V21zM19,9h2V7h-2V9zM19,17h2v-2h-2V17zM15,21h2v-2h-2V21zM15,5h2V3h-2V5z"

    private const val TARGET = 20f

    private fun icon(
        name: String,
        pathData: String,
        scale: Float = 1f,
        pivotX: Float = 12f,
        pivotY: Float = 12f,
        translateY: Float = 0f,
    ): ImageVector =
        ImageVector.Builder(
                name = name,
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
            .apply {
                addGroup(
                    pivotX = pivotX,
                    pivotY = pivotY,
                    scaleX = scale,
                    scaleY = scale,
                    translationY = translateY,
                )
                addPath(pathData = addPathNodes(pathData), fill = SolidColor(Color.Black))
                clearGroup()
            }
            .build()

    private const val FRAME_SCALE = TARGET / 18f

    val SelectAll: ImageVector by lazy { icon("select_all", FRAME + "M7,17h10V7H7V17zM9,9h6v6H9V9z", FRAME_SCALE) }

    val DeselectAll: ImageVector by lazy { icon("deselect_all", FRAME, FRAME_SCALE) }

    val Paste: ImageVector by lazy {
        icon(
            name = "paste",
            pathData =
                "M19,2h-4.18C14.4,0.84 13.3,0 12,0c-1.3,0 -2.4,0.84 -2.82,2L5,2c-1.1,0 -2,0.9 -2,2v16c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2L21,4c0,-1.1 -0.9,-2 -2,-2zM12,2c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM19,20L5,20L5,4h2v3h10L17,4h2v16z",
            scale = TARGET / 22f,
            pivotY = 11f,
            translateY = 1f,
        )
    }

    val Delete: ImageVector by lazy {
        icon(
            name = "delete",
            pathData =
                "M6,19c0,1.1 0.9,2 2,2h8c1.1,0 2,-0.9 2,-2V7H6V19zM8,9h8v10H8V9zM15.5,4l-1,-1h-5l-1,1H5v2h14V4H15.5z",
            scale = TARGET / 18f,
        )
    }
}
