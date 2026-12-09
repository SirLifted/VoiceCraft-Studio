package com.voicecraft.studio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.voicecraft.studio.data.repository.InstrumentalRepository
import com.voicecraft.studio.data.repository.ProjectRepository
import com.voicecraft.studio.data.repository.SoundRepository
import com.voicecraft.studio.ui.navigation.StudioDestination
import com.voicecraft.studio.ui.screens.coverstudio.CoverStudioScreen
import com.voicecraft.studio.ui.screens.coverstudio.CoverStudioViewModel
import com.voicecraft.studio.ui.screens.instrumentals.InstrumentalScreen
import com.voicecraft.studio.ui.screens.instrumentals.InstrumentalViewModel
import com.voicecraft.studio.ui.screens.mastering.MasteringScreen
import com.voicecraft.studio.ui.screens.mastering.MasteringViewModel
import com.voicecraft.studio.ui.screens.recorder.RecorderScreen
import com.voicecraft.studio.ui.screens.recorder.RecorderViewModel
import com.voicecraft.studio.ui.screens.soundlibrary.SoundLibraryScreen
import com.voicecraft.studio.ui.screens.soundlibrary.SoundLibraryViewModel
import com.voicecraft.studio.ui.theme.NeonCyan
import com.voicecraft.studio.ui.theme.NeonPurple
import com.voicecraft.studio.ui.theme.StudioDarkBg
import com.voicecraft.studio.ui.theme.StudioSurface
import com.voicecraft.studio.ui.theme.TextMuted
import com.voicecraft.studio.ui.theme.TextPrimary
import com.voicecraft.studio.ui.theme.VoiceCraftTheme

class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Permissions granted
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkAndRequestPermissions()

        val projectRepository = ProjectRepository(applicationContext)
        val instrumentalRepository = InstrumentalRepository(applicationContext)
        val soundRepository = SoundRepository(applicationContext)

        val recorderViewModel = RecorderViewModel(application, projectRepository, instrumentalRepository)
        val instrumentalViewModel = InstrumentalViewModel(application, instrumentalRepository)
        val soundViewModel = SoundLibraryViewModel(application, soundRepository)
        val coverViewModel = CoverStudioViewModel(application, projectRepository)
        val masteringViewModel = MasteringViewModel(application, projectRepository, instrumentalRepository)

        setContent {
            VoiceCraftTheme {
                StudioApp(
                    recorderViewModel = recorderViewModel,
                    instrumentalViewModel = instrumentalViewModel,
                    soundViewModel = soundViewModel,
                    coverViewModel = coverViewModel,
                    masteringViewModel = masteringViewModel
                )
            }
        }
    }

    private fun checkAndRequestPermissions() {
        val permissionsToRequest = mutableListOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.MODIFY_AUDIO_SETTINGS
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.READ_MEDIA_AUDIO)
            permissionsToRequest.add(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        val missing = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }
}

@Composable
fun StudioApp(
    recorderViewModel: RecorderViewModel,
    instrumentalViewModel: InstrumentalViewModel,
    soundViewModel: SoundLibraryViewModel,
    coverViewModel: CoverStudioViewModel,
    masteringViewModel: MasteringViewModel
) {
    var currentTab by remember { mutableStateOf(StudioDestination.STUDIO) }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(StudioDarkBg),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .background(StudioSurface)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "VoiceCraft Studio Logo",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "VoiceCraft Studio",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Vocal Recording & Music Production",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = StudioSurface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                StudioDestination.values().forEach { destination ->
                    val isSelected = currentTab == destination
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = destination },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.title,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = destination.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted,
                            indicatorColor = NeonPurple.copy(alpha = 0.25f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)

        when (currentTab) {
            StudioDestination.STUDIO -> {
                RecorderScreen(
                    viewModel = recorderViewModel,
                    onNavigateToMastering = { vocalPath, beatId ->
                        masteringViewModel.loadVocalTrack(vocalPath, beatId)
                        currentTab = StudioDestination.MASTERING
                    },
                    modifier = modifier
                )
            }
            StudioDestination.BEATS -> {
                InstrumentalScreen(
                    viewModel = instrumentalViewModel,
                    onRecordOnBeat = { beat ->
                        recorderViewModel.selectInstrumental(beat)
                        currentTab = StudioDestination.STUDIO
                    },
                    modifier = modifier
                )
            }
            StudioDestination.SOUNDS -> {
                SoundLibraryScreen(
                    viewModel = soundViewModel,
                    modifier = modifier
                )
            }
            StudioDestination.COVER -> {
                CoverStudioScreen(
                    viewModel = coverViewModel,
                    modifier = modifier
                )
            }
            StudioDestination.MASTERING -> {
                MasteringScreen(
                    viewModel = masteringViewModel,
                    onNavigateToCoverStudio = {
                        currentTab = StudioDestination.COVER
                    },
                    modifier = modifier
                )
            }
        }
    }
}
