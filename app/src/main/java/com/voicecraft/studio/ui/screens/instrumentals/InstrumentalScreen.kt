package com.voicecraft.studio.ui.screens.instrumentals

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voicecraft.studio.data.model.Instrumental
import com.voicecraft.studio.data.model.MusicGenre
import com.voicecraft.studio.ui.theme.NeonCyan
import com.voicecraft.studio.ui.theme.NeonPurple
import com.voicecraft.studio.ui.theme.StudioCard
import com.voicecraft.studio.ui.theme.StudioDarkBg
import com.voicecraft.studio.ui.theme.TextMuted
import com.voicecraft.studio.ui.theme.TextPrimary
import com.voicecraft.studio.ui.theme.TextSecondary

@Composable
fun InstrumentalScreen(
    viewModel: InstrumentalViewModel,
    onRecordOnBeat: (Instrumental) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedGenre by viewModel.selectedGenreFilter.collectAsState()
    val playingBeatId by viewModel.currentPlayingBeatId.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()

    val filteredList = if (selectedGenre == null) {
        viewModel.allInstrumentals
    } else {
        viewModel.allInstrumentals.filter { it.genre == selectedGenre }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioDarkBg)
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Multi-Genre Instrumentals",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "Studio-grade backing beats across 8 musical genres • 100% Offline",
            fontSize = 12.sp,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Genre Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedGenre == null,
                    onClick = { viewModel.setGenreFilter(null) },
                    label = { Text("All Genres") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                        selectedLabelColor = NeonCyan
                    )
                )
            }
            items(MusicGenre.values()) { genre ->
                FilterChip(
                    selected = selectedGenre == genre,
                    onClick = { viewModel.setGenreFilter(genre) },
                    label = { Text(genre.title) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                        selectedLabelColor = NeonCyan
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Instrumental Beats List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredList) { beat ->
                val isThisPlaying = playingBeatId == beat.id && isPlaying

                InstrumentalCard(
                    beat = beat,
                    isPlaying = isThisPlaying,
                    onPlayToggle = { viewModel.togglePlayBeat(beat) },
                    onRecordClick = {
                        viewModel.stop()
                        onRecordOnBeat(beat)
                    }
                )
            }
        }
    }
}

@Composable
fun InstrumentalCard(
    beat: Instrumental,
    isPlaying: Boolean,
    onPlayToggle: () -> Unit,
    onRecordClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        StudioCard,
                        beat.genre.gradientColors.first().copy(alpha = 0.35f)
                    )
                )
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Play / Pause Circle
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (isPlaying) NeonCyan else Color(0xFF242C3C))
                    .clickable { onPlayToggle() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = if (isPlaying) Color.Black else Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Beat Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = beat.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${beat.genre.title} • ${beat.bpm} BPM • ${beat.musicalKey}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = NeonCyan
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = beat.description,
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // "Record On Beat" Action
            Button(
                onClick = onRecordClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonPurple
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Sing", fontSize = 12.sp)
            }
        }
    }
}
