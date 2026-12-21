package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private enum class ClockTurn { NONE, WHITE, BLACK }

@Composable
fun ChessClockScreen(
    onTickSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var baseMinutes by remember { mutableIntStateOf(5) }
    var incrementSec by remember { mutableIntStateOf(3) }
    var whiteMs by remember { mutableLongStateOf(baseMinutes * 60_000L) }
    var blackMs by remember { mutableLongStateOf(baseMinutes * 60_000L) }
    var activeTurn by remember { mutableStateOf(ClockTurn.NONE) }
    var isPaused by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var whiteMoves by remember { mutableIntStateOf(0) }
    var blackMoves by remember { mutableIntStateOf(0) }

    val flagged = whiteMs <= 0L || blackMs <= 0L

    fun resetClock(mins: Int = baseMinutes, inc: Int = incrementSec) {
        baseMinutes = mins
        incrementSec = inc
        whiteMs = mins * 60_000L
        blackMs = mins * 60_000L
        activeTurn = ClockTurn.NONE
        isPaused = false
        whiteMoves = 0
        blackMoves = 0
    }

    LaunchedEffect(activeTurn, isPaused, flagged) {
        if (activeTurn == ClockTurn.NONE || isPaused || flagged) return@LaunchedEffect
        var lastTick = System.currentTimeMillis()
        while (true) {
            delay(50L)
            val now = System.currentTimeMillis()
            val dt = (now - lastTick).coerceAtMost(200L)
            lastTick = now
            if (activeTurn == ClockTurn.WHITE) {
                whiteMs = (whiteMs - dt).coerceAtLeast(0L)
            } else if (activeTurn == ClockTurn.BLACK) {
                blackMs = (blackMs - dt).coerceAtLeast(0L)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Black (Top) Player Half — rotated 180° for over-the-board play
        ClockPad(
            label = "BLACK",
            timeMs = blackMs,
            moves = blackMoves,
            isActive = activeTurn == ClockTurn.BLACK && !isPaused,
            isFlagged = blackMs <= 0L,
            rotated = true,
            testTag = "clock_black_pad",
            onTap = {
                if (flagged) return@ClockPad
                if (activeTurn == ClockTurn.BLACK || activeTurn == ClockTurn.NONE) {
                    if (activeTurn == ClockTurn.BLACK) {
                        blackMs += incrementSec * 1_000L
                        blackMoves++
                    }
                    activeTurn = ClockTurn.WHITE
                    isPaused = false
                    onTickSound()
                }
            },
            modifier = Modifier.weight(1f)
        )

        // Center Slim Control Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0D0D10))
                .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "${baseMinutes}+${incrementSec}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFF34D399)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { if (activeTurn != ClockTurn.NONE && !flagged) isPaused = !isPaused },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = if (isPaused) "Resume" else "Pause",
                        tint = if (activeTurn == ClockTurn.NONE) Color(0xFF52525B) else Color.White
                    )
                }
                IconButton(onClick = { resetClock() }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset clock", tint = Color.White)
                }
                IconButton(onClick = { showSettings = true }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Tune, contentDescription = "Clock settings", tint = Color.White)
                }
            }
        }

        // White (Bottom) Player Half
        ClockPad(
            label = "WHITE",
            timeMs = whiteMs,
            moves = whiteMoves,
            isActive = activeTurn == ClockTurn.WHITE && !isPaused,
            isFlagged = whiteMs <= 0L,
            rotated = false,
            testTag = "clock_white_pad",
            onTap = {
                if (flagged) return@ClockPad
                if (activeTurn == ClockTurn.WHITE || activeTurn == ClockTurn.NONE) {
                    if (activeTurn == ClockTurn.WHITE) {
                        whiteMs += incrementSec * 1_000L
                        whiteMoves++
                    }
                    activeTurn = ClockTurn.BLACK
                    isPaused = false
                    onTickSound()
                }
            },
            modifier = Modifier.weight(1f)
        )
    }

    if (showSettings) {
        var tempMin by remember { mutableIntStateOf(baseMinutes) }
        var tempInc by remember { mutableIntStateOf(incrementSec) }
        AlertDialog(
            onDismissRequest = { showSettings = false },
            containerColor = Color(0xFF111114),
            title = { Text("Clock Settings", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1 to 0, 3 to 2, 5 to 0, 10 to 0, 15 to 10).forEach { (m, i) ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (tempMin == m && tempInc == i) Color(0xFF34D399) else Color(0xFF1F1F23),
                                modifier = Modifier.clickable {
                                    tempMin = m
                                    tempInc = i
                                }
                            ) {
                                Text(
                                    "$m+$i",
                                    color = if (tempMin == m && tempInc == i) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                    Text("Minutes: $tempMin", color = Color(0xFFE4E4E7))
                    Slider(
                        value = tempMin.toFloat(),
                        onValueChange = { tempMin = it.toInt().coerceIn(1, 30) },
                        valueRange = 1f..30f
                    )
                    Text("Increment: +${tempInc}s", color = Color(0xFFE4E4E7))
                    Slider(
                        value = tempInc.toFloat(),
                        onValueChange = { tempInc = it.toInt().coerceIn(0, 30) },
                        valueRange = 0f..30f
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    resetClock(tempMin, tempInc)
                    showSettings = false
                }) {
                    Text("Apply", color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettings = false }) {
                    Text("Cancel", color = Color(0xFFA1A1AA))
                }
            }
        )
    }
}

@Composable
private fun ClockPad(
    label: String,
    timeMs: Long,
    moves: Int,
    isActive: Boolean,
    isFlagged: Boolean,
    rotated: Boolean,
    testTag: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lowTime = timeMs in 1L..15_000L
    val bg by animateColorAsState(
        targetValue = when {
            isFlagged -> Color(0xFF7F1D1D)
            isActive && lowTime -> Color(0xFF450A0A)
            isActive -> Color(0xFF064E3B)
            else -> Color(0xFF111114)
        },
        label = "clockBg"
    )
    val borderColor = when {
        isFlagged -> Color(0xFFEF4444)
        isActive && lowTime -> Color(0xFFF87171)
        isActive -> Color(0xFF34D399)
        else -> Color(0xFF27272A)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .border(if (isActive || isFlagged) 2.5.dp else 1.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable(onClick = onTap)
            .testTag(testTag)
            .graphicsLayer { rotationZ = if (rotated) 180f else 0f },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatClockMs(timeMs),
                fontSize = 64.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = when {
                    isFlagged -> Color(0xFFFCA5A5)
                    isActive -> Color.White
                    else -> Color(0xFFA1A1AA)
                }
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isFlagged) "TIME OUT!" else "$label  ·  $moves moves",
                style = MaterialTheme.typography.labelLarge,
                color = if (isFlagged) Color(0xFFFECACA) else if (isActive) Color(0xFFA7F3D0) else Color(0xFF71717A),
                letterSpacing = 1.4.sp
            )
        }
    }
}

private fun formatClockMs(ms: Long): String {
    val clamped = ms.coerceAtLeast(0L)
    val totalSec = clamped / 1000L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return if (clamped < 10_000L) {
        val tenths = (clamped % 1000L) / 100L
        "%d:%02d.%d".format(mins, secs, tenths)
    } else {
        "%d:%02d".format(mins, secs)
    }
}
