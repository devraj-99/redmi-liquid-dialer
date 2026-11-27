package com.redmi.liquiddialer.feature.incall

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.redmi.liquiddialer.R
import com.redmi.liquiddialer.core.theme.AmoledBlack
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassBox
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassConfig
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay

@Composable
fun ActiveCallOverlay(
    visible: Boolean,
    callerName: String,
    phoneNumber: String,
    simName: String,
    hazeState: HazeState?,
    onEndCall: () -> Unit,
    onAddNote: (String) -> Unit
) {
    var seconds by remember { mutableIntStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(false) }
    var isBluetoothOn by remember { mutableStateOf(false) }
    var isHeld by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            seconds = 0
            while (true) {
                delay(1000)
                seconds++
            }
        }
    }

    val formattedDuration = remember(seconds) {
        val m = seconds / 60
        val s = seconds % 60
        String.format("%02d:%02d", m, s)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AmoledBlack.copy(alpha = 0.94f))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Caller Profile Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Contact Avatar
                    LiquidGlassBox(
                        modifier = Modifier
                            .size(108.dp)
                            .clip(CircleShape),
                        shape = CircleShape,
                        config = LiquidGlassConfig(
                            blur = 16.dp,
                            refractionHeight = 32f,
                            refractionAmount = -22f,
                            tintOpacity = 0.25f,
                            rimIntensity = 0.95f
                        ),
                        hazeState = hazeState
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = callerName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 42.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = callerName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 26.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = phoneNumber,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Call status / duration pill
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF007AFF).copy(alpha = 0.25f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(text = simName, color = Color(0xFF64D2FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = if (isHeld) "Call on Hold" else formattedDuration,
                            color = if (isHeld) Color(0xFFFF9500) else Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )

                        if (isRecording) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFFF3B30).copy(alpha = 0.3f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(text = "REC", color = Color(0xFFFF453A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Middle 6-Button In-Call Control Grid
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Row 1: Mute, Keypad, Speaker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        InCallActionButton(
                            iconRes = if (isMuted) R.drawable.ic_mic_off else R.drawable.ic_mic,
                            label = if (isMuted) "Unmute" else "Mute",
                            isActive = isMuted,
                            activeColor = Color(0xFFFF453A),
                            hazeState = hazeState,
                            onClick = { isMuted = !isMuted }
                        )

                        InCallActionButton(
                            iconRes = R.drawable.ic_keypad,
                            label = "Keypad",
                            isActive = false,
                            hazeState = hazeState,
                            onClick = { /* Open DTMF dialpad */ }
                        )

                        InCallActionButton(
                            iconRes = R.drawable.ic_speaker,
                            label = "Speaker",
                            isActive = isSpeakerOn,
                            activeColor = Color(0xFF34C759),
                            hazeState = hazeState,
                            onClick = { isSpeakerOn = !isSpeakerOn }
                        )
                    }

                    // Row 2: Hold, Record, Note
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        InCallActionButton(
                            iconRes = R.drawable.ic_bluetooth,
                            label = "Bluetooth",
                            isActive = isBluetoothOn,
                            activeColor = Color(0xFF0A84FF),
                            hazeState = hazeState,
                            onClick = { isBluetoothOn = !isBluetoothOn }
                        )

                        InCallActionButton(
                            iconRes = R.drawable.ic_mic,
                            label = if (isRecording) "Recording" else "Record",
                            isActive = isRecording,
                            activeColor = Color(0xFFFF3B30),
                            hazeState = hazeState,
                            onClick = { isRecording = !isRecording }
                        )

                        InCallActionButton(
                            iconRes = R.drawable.ic_note,
                            label = "Add Note",
                            isActive = false,
                            hazeState = hazeState,
                            onClick = { showNoteDialog = true }
                        )
                    }
                }

                // Bottom End Call Button
                Box(
                    modifier = Modifier
                        .padding(bottom = 36.dp)
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.4f)),
                            onClick = onEndCall
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassBox(
                        modifier = Modifier.fillMaxSize(),
                        shape = CircleShape,
                        config = LiquidGlassConfig(
                            blur = 12.dp,
                            refractionHeight = 24f,
                            refractionAmount = -20f,
                            tintColor = Color(0xFFFF3B30),
                            tintOpacity = 0.85f,
                            borderColor = Color(0xFFFF6961).copy(alpha = 0.5f),
                            rimIntensity = 1.0f
                        ),
                        hazeState = hazeState
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_call_end),
                                contentDescription = "End Call",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InCallActionButton(
    iconRes: Int,
    label: String,
    isActive: Boolean,
    activeColor: Color = Color(0xFF34C759),
    hazeState: HazeState?,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.2f)),
            onClick = onClick
        )
    ) {
        LiquidGlassBox(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape),
            shape = CircleShape,
            config = LiquidGlassConfig(
                blur = 10.dp,
                refractionHeight = 22f,
                refractionAmount = -16f,
                tintColor = if (isActive) activeColor else Color.White,
                tintOpacity = if (isActive) 0.35f else 0.12f,
                borderColor = if (isActive) activeColor.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.2f),
                rimIntensity = if (isActive) 0.95f else 0.75f
            ),
            hazeState = hazeState
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    tint = if (isActive) activeColor else Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = if (isActive) activeColor else Color.White.copy(alpha = 0.75f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
