package com.redmi.liquiddialer.feature.analytics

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
fun CallAnalyticsSheet(
    visible: Boolean,
    totalCalls: Int,
    missedCount: Int,
    hazeState: HazeState?,
    onDismiss: () -> Unit
) {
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
                tintColor = Color(0xFF0A84FF),
                tintOpacity = 0.18f,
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
                        painter = painterResource(id = R.drawable.ic_analytics),
                        contentDescription = "Analytics",
                        tint = Color(0xFF0A84FF),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Call Analytics & Activity",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Stats 2x2 grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatMetricCard(
                        title = "Total Calls",
                        value = totalCalls.toString(),
                        accent = Color(0xFF007AFF),
                        hazeState = hazeState,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        title = "Talk Time",
                        value = "3h 48m",
                        accent = Color(0xFF34C759),
                        hazeState = hazeState,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatMetricCard(
                        title = "Missed Rate",
                        value = "${if (totalCalls > 0) (missedCount * 100 / totalCalls) else 0}%",
                        accent = Color(0xFFFF3B30),
                        hazeState = hazeState,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        title = "Active SIM Ratio",
                        value = "64% SIM 1",
                        accent = Color(0xFFFF9500),
                        hazeState = hazeState,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Most Frequent Contact",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Ramesh Sharma", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                        Text(text = "18 calls this week", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                    }
                    Text(text = "1h 12m", color = Color(0xFF30D158), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun StatMetricCard(
    title: String,
    value: String,
    accent: Color,
    hazeState: HazeState?,
    modifier: Modifier = Modifier
) {
    LiquidGlassBox(
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        config = LiquidGlassConfig(
            blur = 10.dp,
            refractionHeight = 22f,
            refractionAmount = -16f,
            tintColor = accent,
            tintOpacity = 0.15f,
            borderColor = accent.copy(alpha = 0.35f),
            rimIntensity = 0.85f
        ),
        hazeState = hazeState
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .align(Alignment.CenterStart)
        ) {
            Text(text = value, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = title, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
        }
    }
}
