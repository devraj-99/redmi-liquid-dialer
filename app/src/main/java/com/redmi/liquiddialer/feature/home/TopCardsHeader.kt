package com.redmi.liquiddialer.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.redmi.liquiddialer.R
import com.redmi.liquiddialer.core.telecom.CallType
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassBox
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassConfig
import dev.chrisbanes.haze.HazeState

enum class CallFilter {
    ALL,
    MISSED,
    BLOCKED
}

/**
 * Top Bar & Collapsible Filter Cards
 * Features:
 * - Liquid glass three-dots button on top right
 * - 3 rounded-corner cards: All Calls, Missed Calls, Blocked Calls
 * - Smoothly collapses on list scroll
 */
@Composable
fun TopCardsHeader(
    selectedFilter: CallFilter,
    allCount: Int,
    missedCount: Int,
    blockedCount: Int,
    isScrolled: Boolean,
    hazeState: HazeState?,
    onFilterSelect: (CallFilter) -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Top Title + Three Dots Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Phone",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 28.sp
            )

            // Three Dots Liquid Glass Button
            LiquidGlassBox(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.25f)),
                        onClick = onMenuClick
                    ),
                shape = CircleShape,
                config = LiquidGlassConfig(
                    blur = 10.dp,
                    refractionHeight = 20f,
                    refractionAmount = -14f,
                    tintOpacity = 0.16f,
                    rimIntensity = 0.85f
                ),
                hazeState = hazeState
            ) {
                Box(
                    modifier = Modifier.size(42.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_more_vert),
                        contentDescription = "Menu",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Collapsible 3 Filter Cards (Hide on scroll)
        AnimatedVisibility(
            visible = !isScrolled,
            enter = fadeIn() + expandVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut() + shrinkVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Card 1: All Calls
                FilterCard(
                    title = "All Calls",
                    count = allCount.toString(),
                    isSelected = selectedFilter == CallFilter.ALL,
                    accentColor = Color(0xFF007AFF),
                    hazeState = hazeState,
                    modifier = Modifier.weight(1f),
                    onClick = { onFilterSelect(CallFilter.ALL) }
                )

                // Card 2: Missed
                FilterCard(
                    title = "Missed",
                    count = missedCount.toString(),
                    isSelected = selectedFilter == CallFilter.MISSED,
                    accentColor = Color(0xFFFF3B30),
                    hazeState = hazeState,
                    modifier = Modifier.weight(1f),
                    onClick = { onFilterSelect(CallFilter.MISSED) }
                )

                // Card 3: Blocked / Spam
                FilterCard(
                    title = "Blocked",
                    count = blockedCount.toString(),
                    isSelected = selectedFilter == CallFilter.BLOCKED,
                    accentColor = Color(0xFFFF9500),
                    hazeState = hazeState,
                    modifier = Modifier.weight(1f),
                    onClick = { onFilterSelect(CallFilter.BLOCKED) }
                )
            }
        }
    }
}

@Composable
private fun FilterCard(
    title: String,
    count: String,
    isSelected: Boolean,
    accentColor: Color,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cardConfig = LiquidGlassConfig(
        blur = 10.dp,
        refractionHeight = 24f,
        refractionAmount = -18f,
        tintColor = if (isSelected) accentColor else Color.White,
        tintOpacity = if (isSelected) 0.22f else 0.08f,
        borderColor = if (isSelected) accentColor.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.16f),
        rimIntensity = if (isSelected) 0.95f else 0.7f
    )

    LiquidGlassBox(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor.copy(alpha = 0.3f)),
                onClick = onClick
            ),
        shape = RoundedCornerShape(18.dp),
        config = cardConfig,
        hazeState = hazeState
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .align(Alignment.CenterStart)
        ) {
            Text(
                text = count,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = if (isSelected) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.5f),
                maxLines = 1
            )
        }
    }
}
