package com.redmi.liquiddialer.feature.recording

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassBox
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassConfig
import dev.chrisbanes.haze.HazeState

data class CallRecording(
    val id: Long,
    val contactName: String,
    val number: String,
    val date: String,
    val durationText: String,
    val durationSeconds: Float
)

@Composable
fun RecordingsSheet(
    visible: Boolean,
    hazeState: HazeState?,
    onDismiss: () -> Unit
) {
    val recordings = remember {
        mutableStateListOf(
            CallRecording(1, "Ramesh Sharma", "+91 98765 43210", "Today, 10:42 AM", "02:22", 142f),
            CallRecording(2, "Pooja Verma", "+91 99887 76655", "Yesterday, 04:15 PM", "00:48", 48f),
            CallRecording(3, "Deepak Joshi", "+91 97654 32109", "25 Nov, 01:30 PM", "05:12", 312f)
        )
    }

    var currentPlayingId by remember { mutableStateOf<Long?>(null) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }

    AnimatedVisibility(visible = visible) {
        LiquidGlassBox(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            config = LiquidGlassConfig(
                blur = 18.dp,
                refractionHeight = 36f,
                refractionAmount = -24f,
                tintColor = Color(0xFFFF3B30),
                tintOpacity = 0.16f,
                rimIntensity = 0.95f
            ),
            hazeState = hazeState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterHorizontally)
                        .clickable(onClick = onDismiss)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_mic),
                        contentDescription = "Recordings",
                        tint = Color(0xFFFF453A),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Call Recordings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(recordings) { item ->
                        val isPlaying = currentPlayingId == item.id
                        LiquidGlassBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            config = LiquidGlassConfig(
                                blur = 8.dp,
                                refractionHeight = 18f,
                                refractionAmount = -12f,
                                tintOpacity = if (isPlaying) 0.22f else 0.08f,
                                borderColor = if (isPlaying) Color(0xFFFF453A).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.15f)
                            ),
                            hazeState = hazeState
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = item.contactName, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                                        Text(text = "${item.number} • ${item.date}", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                                    }

                                    // Play / Pause Button
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(if (isPlaying) Color(0xFFFF3B30) else Color.White.copy(alpha = 0.15f))
                                            .clickable {
                                                if (isPlaying) {
                                                    currentPlayingId = null
                                                } else {
                                                    currentPlayingId = item.id
                                                    playbackProgress = 0.35f
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isPlaying) "❚❚" else "▶",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }

                                if (isPlaying) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Slider(
                                        value = playbackProgress,
                                        onValueChange = { playbackProgress = it },
                                        colors = SliderDefaults.colors(
                                            thumbColor = Color(0xFFFF453A),
                                            activeTrackColor = Color(0xFFFF453A)
                                        )
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "00:52", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                                        Text(text = item.durationText, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
