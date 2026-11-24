package com.sportandroid.timer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF4CAF50),
                    secondary = Color(0xFF81C784),
                    background = Color(0xFF121212),
                    surface = Color(0xFF1E1E1E)
                )
            ) {
                var showSplash by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(1800)
                    showSplash = false
                }

                if (showSplash) {
                    SplashScreen()
                } else {
                    TimerScreen()
                }
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.splash_image),
            contentDescription = "Sport Interval Timer splash screen",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(viewModel: IntervalTimerViewModel = viewModel()) {
    val context = LocalContext.current

    // Load system sounds once
    LaunchedEffect(Unit) {
        viewModel.loadSystemSounds(context)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Sport Interval Timer",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Current interval display
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${viewModel.intervalSeconds}",
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (viewModel.isRunning)
                                MaterialTheme.colorScheme.primary
                            else
                                Color.White
                        )
                        Text(
                            text = "seconds",
                            fontSize = 18.sp,
                            color = Color.Gray
                        )
                    }
                    Text(
                        text = "${viewModel.remainingSeconds}s",
                        fontSize = 24.sp,
                        color = Color.Yellow,
                        modifier = Modifier.align(Alignment.TopEnd)
                    )
                }
            }

            // Interval slider
            Text(
                text = "Interval (10 – 120 s)",
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = viewModel.intervalSeconds.toFloat(),
                onValueChange = { viewModel.setInterval(it.toInt()) },
                valueRange = 10f..120f,
                steps = 109, // 1-second steps
                enabled = !viewModel.isRunning,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Change position delay",
                color = Color.White,
                fontWeight = FontWeight.Medium
            )

            var delayExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = delayExpanded,
                onExpandedChange = { delayExpanded = !delayExpanded }
            ) {
                TextField(
                    value = "${viewModel.changePositionDelaySeconds} seconds",
                    onValueChange = {},
                    readOnly = true,
                    enabled = !viewModel.isRunning,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = delayExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    colors = ExposedDropdownMenuDefaults.textFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = delayExpanded,
                    onDismissRequest = { delayExpanded = false }
                ) {
                    (0..30).forEach { seconds ->
                        DropdownMenuItem(
                            text = { Text("$seconds seconds") },
                            onClick = {
                                viewModel.setChangePositionDelay(seconds)
                                delayExpanded = false
                            }
                        )
                    }
                }
            }

            // Sound selector
            Text(
                text = "Beep sound",
                color = Color.White,
                fontWeight = FontWeight.Medium
            )

            var expanded by remember { mutableStateOf(false) }
            val selectedTitle = viewModel.availableSounds
                .find { it.uri == viewModel.selectedSoundUri }
                ?.title ?: "Default notification"

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                TextField(
                    value = selectedTitle,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    colors = ExposedDropdownMenuDefaults.textFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    viewModel.availableSounds.forEach { sound ->
                        DropdownMenuItem(
                            text = { Text(sound.title) },
                            onClick = {
                                viewModel.selectSound(sound.uri)
                                viewModel.previewSound(context, sound.uri)
                                expanded = false
                            }
                        )
                    }
                }
            }

            // Start / Stop button
            Button(
                onClick = {
                    if (viewModel.isRunning) {
                        viewModel.stopTimer()
                    } else {
                        viewModel.startTimer(context)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewModel.isRunning)
                        Color(0xFFE53935)
                    else
                        MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = if (viewModel.isRunning) "STOP" else "START",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Status text
            Text(
                text = if (viewModel.isRunning)
                    "Timer running… will beep every ${viewModel.intervalSeconds}s"
                else
                    "Ready. Select interval & sound, then press START.",
                color = Color.Gray,
                textAlign = TextAlign.Center,
                fontSize = 13.sp
            )
        }
    }
}
