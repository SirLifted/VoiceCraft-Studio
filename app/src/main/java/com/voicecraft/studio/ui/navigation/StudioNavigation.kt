package com.voicecraft.studio.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.graphics.vector.ImageVector

enum class StudioDestination(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    STUDIO("studio", "Record", Icons.Default.Mic),
    BEATS("beats", "Beats", Icons.Default.MusicNote),
    SOUNDS("sounds", "Sounds", Icons.Default.GraphicEq),
    COVER("cover", "Cover Art", Icons.Default.Album),
    MASTERING("mastering", "Mastering", Icons.Default.Tune)
}
