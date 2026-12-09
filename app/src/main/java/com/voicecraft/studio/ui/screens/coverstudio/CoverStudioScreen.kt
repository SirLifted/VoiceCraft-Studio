package com.voicecraft.studio.ui.screens.coverstudio

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voicecraft.studio.data.model.CoverArtFont
import com.voicecraft.studio.data.model.CoverTexture
import com.voicecraft.studio.ui.components.CoverArtCanvas
import com.voicecraft.studio.ui.theme.NeonCyan
import com.voicecraft.studio.ui.theme.NeonPink
import com.voicecraft.studio.ui.theme.NeonPurple
import com.voicecraft.studio.ui.theme.StudioBorder
import com.voicecraft.studio.ui.theme.StudioCard
import com.voicecraft.studio.ui.theme.StudioDarkBg
import com.voicecraft.studio.ui.theme.StudioGold
import com.voicecraft.studio.ui.theme.StudioSurface
import com.voicecraft.studio.ui.theme.TextMuted
import com.voicecraft.studio.ui.theme.TextPrimary
import com.voicecraft.studio.ui.theme.TextSecondary

@Composable
fun CoverStudioScreen(
    viewModel: CoverStudioViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coverData by viewModel.coverData.collectAsState()
    val lastExportedFile by viewModel.lastExportedFile.collectAsState()

    val accentPalette = listOf(
        NeonCyan,
        NeonPurple,
        NeonPink,
        StudioGold,
        Color(0xFF00E676),
        Color.White
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioDarkBg)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Title Header
        Text(
            text = "Cover Art Studio",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "Design 1:1 square album art for your song releases",
            fontSize = 12.sp,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 1:1 Live Preview Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            CoverArtCanvas(
                coverData = coverData,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Song Title & Artist Inputs
        OutlinedTextField(
            value = coverData.title,
            onValueChange = { viewModel.updateTitle(it) },
            label = { Text("Song Title") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = StudioSurface,
                unfocusedContainerColor = StudioSurface,
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = StudioBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = coverData.artist,
                onValueChange = { viewModel.updateArtist(it) },
                label = { Text("Artist Name") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = StudioSurface,
                    unfocusedContainerColor = StudioSurface,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            OutlinedTextField(
                value = coverData.genreText,
                onValueChange = { viewModel.updateGenreText(it) },
                label = { Text("Genre Tag") },
                modifier = Modifier.weight(0.7f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = StudioSurface,
                    unfocusedContainerColor = StudioSurface,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Gradient Preset Palettes
        Text(
            text = "Background Preset",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(viewModel.gradientPresets) { (name, colors) ->
                val isSelected = coverData.gradientColors == colors

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { viewModel.setGradient(colors) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(colors))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) NeonCyan else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(name, fontSize = 10.sp, color = if (isSelected) NeonCyan else TextMuted)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Typography Font Style
        Text(
            text = "Typography Style",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CoverArtFont.values()) { font ->
                FilterChip(
                    selected = coverData.font == font,
                    onClick = { viewModel.setFont(font) },
                    label = { Text(font.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                        selectedLabelColor = NeonCyan
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Texture Overlay & Badges
        Text(
            text = "Texture & Studio Badges",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = coverData.showParentalAdvisory,
                    onClick = { viewModel.toggleParentalAdvisory() },
                    label = { Text("Parental Advisory") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                        selectedLabelColor = NeonCyan
                    )
                )
            }
            item {
                FilterChip(
                    selected = coverData.showHiResAudio,
                    onClick = { viewModel.toggleHiResAudio() },
                    label = { Text("Hi-Res Audio") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StudioGold.copy(alpha = 0.2f),
                        selectedLabelColor = StudioGold
                    )
                )
            }
            item {
                FilterChip(
                    selected = coverData.showWaveformSticker,
                    onClick = { viewModel.toggleWaveformSticker() },
                    label = { Text("Waveform Art") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonPink.copy(alpha = 0.2f),
                        selectedLabelColor = NeonPink
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Texture Selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CoverTexture.values()) { texture ->
                FilterChip(
                    selected = coverData.texture == texture,
                    onClick = { viewModel.setTexture(texture) },
                    label = { Text(texture.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF283244),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Export Button
        Button(
            onClick = {
                viewModel.exportCoverArt { file ->
                    Toast.makeText(context, "Cover Art Exported: ${file.name}", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FileDownload,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Export High-Res Cover (1000x1000)",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
