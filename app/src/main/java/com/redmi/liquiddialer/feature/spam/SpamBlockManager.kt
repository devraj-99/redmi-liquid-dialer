package com.redmi.liquiddialer.feature.spam

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

object SpamDetector {
    // Known spam prefixes & heuristic patterns (e.g. 140 series telemarketing in India)
    private val spamPrefixes = listOf("+91140", "140", "+1800", "1800", "+919000000000")

    fun isSpam(number: String): Boolean {
        val clean = number.filter { it.isDigit() }
        return spamPrefixes.any { clean.startsWith(it.filter { c -> c.isDigit() }) }
    }

    fun getSpamLabel(number: String): String? {
        if (isSpam(number)) return "Telemarketer / Robocall (High Spam Risk)"
        return null
    }
}

@Composable
fun BlocklistSheet(
    visible: Boolean,
    hazeState: HazeState?,
    onDismiss: () -> Unit
) {
    val blockedNumbers = remember {
        mutableStateListOf(
            "+91 14099 88776" to "Telemarketer",
            "+91 80000 12345" to "Courier Scam",
            "+1 800 555 0199" to "Unknown Robocall"
        )
    }

    var blockUnknown by remember { mutableStateOf(true) }
    var blockSpamAuto by remember { mutableStateOf(true) }

    AnimatedVisibility(visible = visible) {
        LiquidGlassBox(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            config = LiquidGlassConfig(
                blur = 16.dp,
                refractionHeight = 36f,
                refractionAmount = -24f,
                tintOpacity = 0.20f,
                rimIntensity = 0.9f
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
                        painter = painterResource(id = R.drawable.ic_shield),
                        contentDescription = "Spam Protection",
                        tint = Color(0xFFFF9500),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Spam Protection & Blocklist",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Auto block spam toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Auto-Block Known Spam", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(text = "Instantly silences fraud & telemarketing calls", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
                    }
                    Switch(
                        checked = blockSpamAuto,
                        onCheckedChange = { blockSpamAuto = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFFF9500))
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Block Unknown numbers toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Block Private / Unknown Numbers", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(text = "Reject calls with hidden caller ID", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
                    }
                    Switch(
                        checked = blockUnknown,
                        onCheckedChange = { blockUnknown = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFFF3B30))
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 16.dp))

                Text(
                    text = "Blocked Numbers (${blockedNumbers.size})",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(modifier = Modifier.height(180.dp)) {
                    items(blockedNumbers) { (number, tag) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = number, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                Text(text = tag, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                            }
                            Text(
                                text = "Unblock",
                                color = Color(0xFF64D2FF),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { blockedNumbers.remove(number to tag) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
