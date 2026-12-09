package com.voicecraft.studio.ui.screens.mastering

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voicecraft.studio.ui.components.StudioFader
import com.voicecraft.studio.ui.theme.MeterGreen
import com.voicecraft.studio.ui.theme.MeterRed
import com.voicecraft.studio.ui.theme.MeterYellow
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
import java.io.File

@Composable
fun MasteringScreen(
    viewModel: MasteringViewModel,
    onNavigateToCoverStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val vocalPath by viewModel.currentVocalPath.collectAsState()
    val selectedBeat by viewModel.selectedInstrumental.collectAsState()
    val isRendering by viewModel.isRendering.collectAsState()
    val renderProgress by viewModel.renderProgress.collectAsState()
    val lastMastered by viewModel.lastMasteredProject.collectAsState()
    val isPlayingMaster by viewModel.isPlayingMaster.collectAsState()

    val availableBeats = viewModel.instrumentalRepository.availableInstrumentals

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioDarkBg)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Mastering Header & 3-Min Ceiling Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Mastering Suite",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Pitch correction • Beats mixing • DSP Limiter",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            // 3-Minute Limit Badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(StudioCard)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = StudioGold,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "3:00 MAX",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioGold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Vocal Source Status
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (vocalPath != null) StudioSurface else Color(0xFF261919))
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (vocalPath != null) Icons.Default.RecordVoiceOver else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (vocalPath != null) NeonCyan else MeterRed,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (vocalPath != null) "Vocal Take Loaded: ${File(vocalPath!!).name}" else "No Vocal Track loaded. Record a vocal in Studio tab first!",
                    fontSize = 12.sp,
                    color = if (vocalPath != null) TextPrimary else MeterRed,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Pitch & Auto-Tune Rack
        SectionTitle(title = "1. Pitch Shifter & Auto-Tune", icon = Icons.Default.GraphicEq)

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(StudioCard)
                .padding(14.dp)
        ) {
            // Semitone Pitch Slider (-12 to +12)
            StudioFader(
                title = "Vocal Pitch Shift",
                value = settings.pitchShiftSemitones.toFloat(),
                onValueChange = { viewModel.setPitchShiftSemitones(it.toInt()) },
                valueRange = -12f..12f,
                unit = "semitones",
                accentColor = NeonCyan
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Auto-Tune Toggle Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Vocal Auto-Tune",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Real-time scale snapping & pitch quantizer",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Switch(
                    checked = settings.autoTuneEnabled,
                    onCheckedChange = { viewModel.toggleAutoTune() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NeonPurple,
                        checkedTrackColor = Color(0xFF3F1960)
                    )
                )
            }

            AnimatedVisibility(visible = settings.autoTuneEnabled) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    // Musical Key Row
                    Text("Musical Key", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(viewModel.musicalKeys) { key ->
                            FilterChip(
                                selected = settings.autoTuneKey == key,
                                onClick = { viewModel.setAutoTuneKey(key) },
                                label = { Text(key, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.25f),
                                    selectedLabelColor = NeonCyan
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Scale Row
                    Text("Scale Type", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(viewModel.musicalScales) { scale ->
                            FilterChip(
                                selected = settings.autoTuneScale == scale,
                                onClick = { viewModel.setAutoTuneScale(scale) },
                                label = { Text(scale, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                    selectedLabelColor = NeonPurple
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Correction Speed Slider
                    StudioFader(
                        title = "AutoTune Speed (Natural to Hard T-Pain)",
                        value = settings.autoTuneSpeed,
                        onValueChange = { viewModel.setAutoTuneSpeed(it) },
                        valueRange = 0.1f..1.0f,
                        unit = "%",
                        accentColor = NeonPurple
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2. Multi-Track Balance Rack
        SectionTitle(title = "2. Multi-Track Mixing", icon = Icons.Default.Tune)

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(StudioCard)
                .padding(14.dp)
        ) {
            StudioFader(
                title = "Vocal Track Volume",
                value = settings.vocalVolume,
                onValueChange = { viewModel.setVocalVolume(it) },
                valueRange = 0f..1.5f,
                unit = "%",
                accentColor = NeonCyan
            )

            Spacer(modifier = Modifier.height(10.dp))

            StudioFader(
                title = "Instrumental Beat Volume",
                value = settings.beatVolume,
                onValueChange = { viewModel.setBeatVolume(it) },
                valueRange = 0f..1.5f,
                unit = "%",
                accentColor = NeonPurple
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text("Selected Instrumental Beat", fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableBeats) { beat ->
                    FilterChip(
                        selected = selectedBeat?.id == beat.id,
                        onClick = { viewModel.selectInstrumental(beat) },
                        label = { Text("${beat.title} (${beat.bpm} BPM)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                            selectedLabelColor = NeonCyan
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 3. Studio DSP Rack (EQ & Reverb)
        SectionTitle(title = "3. Studio EQ & Reverb", icon = Icons.Default.Equalizer)

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(StudioCard)
                .padding(14.dp)
        ) {
            // 3-Band Parametric EQ
            Text("3-Band Vocal EQ", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))

            StudioFader(
                title = "Low (150Hz Warmth)",
                value = settings.eqLowGainDb,
                onValueChange = { viewModel.setEqLow(it) },
                valueRange = -10f..10f,
                unit = "dB"
            )

            Spacer(modifier = Modifier.height(6.dp))

            StudioFader(
                title = "Mid (2.5kHz Vocal Presence)",
                value = settings.eqMidGainDb,
                onValueChange = { viewModel.setEqMid(it) },
                valueRange = -10f..10f,
                unit = "dB"
            )

            Spacer(modifier = Modifier.height(6.dp))

            StudioFader(
                title = "High (8kHz Air & Sparkle)",
                value = settings.eqHighGainDb,
                onValueChange = { viewModel.setEqHigh(it) },
                valueRange = -10f..10f,
                unit = "dB"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Studio Freeverb
            Text("Studio Spatial Reverb", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))

            StudioFader(
                title = "Reverb Wet / Dry Mix",
                value = settings.reverbMix,
                onValueChange = { viewModel.setReverbMix(it) },
                valueRange = 0f..0.8f,
                unit = "%",
                accentColor = NeonPink
            )

            Spacer(modifier = Modifier.height(6.dp))

            StudioFader(
                title = "Reverb Room Scale",
                value = settings.reverbRoomSize,
                onValueChange = { viewModel.setReverbRoomSize(it) },
                valueRange = 0.1f..0.95f,
                unit = "%",
                accentColor = NeonPink
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Master Peak Limiter Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0F141F))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Broadcast Limiter & Auto-Maximizer",
                    fontSize = 11.sp,
                    color = TextPrimary
                )
                Text(
                    text = "-0.3 dB True Peak",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MeterGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Render & Master Button
        if (isRendering) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Mastering & Pitch Processing... ${(renderProgress * 100).toInt()}%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { renderProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = NeonCyan,
                    trackColor = StudioCard
                )
            }
        } else {
            Button(
                onClick = {
                    if (vocalPath == null) {
                        Toast.makeText(context, "Please record a vocal take in the Studio tab first!", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.masterAndExport { project ->
                            Toast.makeText(context, "Mastering Complete! 3-Min Release Ready.", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Album,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Render 3-Min Mastered Production",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Completed Master Player Card
        AnimatedVisibility(visible = lastMastered != null) {
            lastMastered?.let { project ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(StudioCard, Color(0xFF131E2A))
                            )
                        )
                        .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Master Release Ready",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan
                            )
                            Text(
                                text = "${project.genre.title} • 3:00 Max Mastered • 16-bit 44.1kHz",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }

                        // Share Action
                        IconButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "audio/wav"
                                    putExtra(Intent.EXTRA_STREAM, Uri.fromFile(File(project.masteredAudioPath!!)))
                                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Mastered Track"))
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = NeonCyan)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Play Master Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(NeonCyan)
                                .clickable {
                                    if (isPlayingMaster) viewModel.stopMasterPlayback() else viewModel.playMasteredAudio()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlayingMaster) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPlayingMaster) "Playing Master Production" else "Listen to Mastered Audio",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = File(project.masteredAudioPath!!).name,
                                fontSize = 11.sp,
                                color = TextMuted,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // "Attach Custom Cover Art" Button
                    OutlinedButton(
                        onClick = onNavigateToCoverStudio,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StudioGold)
                    ) {
                        Icon(imageVector = Icons.Default.Album, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Cover Art Studio for this Release")
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
}
