package com.redmi.liquiddialer.feature.ai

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.redmi.liquiddialer.R
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassBox
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassConfig
import dev.chrisbanes.haze.HazeState

data class AiCallSummary(
    val contactName: String,
    val date: String,
    val summaryBullets: List<String>,
    val actionItems: List<String>
)

@Composable
fun AiIntelligenceSheet(
    visible: Boolean,
    hazeState: HazeState?,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val sampleSummaries = remember {
        listOf(
            AiCallSummary(
                contactName = "Ramesh Sharma",
                date = "Today, 10:42 AM",
                summaryBullets = listOf(
                    "Discussed final delivery timeline for project phase 2.",
                    "Confirmed price quote: ₹5,000 advance payment agreed.",
                    "Client requested email confirmation before Friday."
                ),
                actionItems = listOf(
                    "Send invoice of ₹5,000 via email",
                    "Schedule follow-up call on Thursday 3 PM"
                )
            ),
            AiCallSummary(
                contactName = "Pooja Verma",
                date = "Yesterday, 4:15 PM",
                summaryBullets = listOf(
                    "Reviewed interview schedule for design intern.",
                    "Shared Google Meet link for tomorrow morning."
                ),
                actionItems = listOf(
                    "Prepare portfolio evaluation checklist"
                )
            )
        )
    }

    val filtered = remember(searchQuery) {
        if (searchQuery.isBlank()) sampleSummaries
        else sampleSummaries.filter { summary ->
            summary.contactName.contains(searchQuery, ignoreCase = true) ||
            summary.summaryBullets.any { it.contains(searchQuery, ignoreCase = true) } ||
            summary.actionItems.any { it.contains(searchQuery, ignoreCase = true) }
        }
    }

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
                tintColor = Color(0xFF64D2FF),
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
                        painter = painterResource(id = R.drawable.ic_ai_sparkle),
                        contentDescription = "AI Call Intelligence",
                        tint = Color(0xFF64D2FF),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "AI Call Intelligence",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Natural Language Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search: '₹5,000', 'Meeting', or contact...",
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 13.sp
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF64D2FF).copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedContainerColor = Color.White.copy(alpha = 0.08f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.05f)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                filtered.forEach { summary ->
                    SummaryCard(summary = summary, hazeState = hazeState)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    summary: AiCallSummary,
    hazeState: HazeState?
) {
    LiquidGlassBox(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        config = LiquidGlassConfig(
            blur = 10.dp,
            refractionHeight = 22f,
            refractionAmount = -16f,
            tintOpacity = 0.12f,
            rimIntensity = 0.85f
        ),
        hazeState = hazeState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = summary.contactName, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                Text(text = summary.date, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            summary.summaryBullets.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }

            if (summary.actionItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF34C759).copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Action: ${summary.actionItems.first()}",
                        color = Color(0xFF30D158),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
