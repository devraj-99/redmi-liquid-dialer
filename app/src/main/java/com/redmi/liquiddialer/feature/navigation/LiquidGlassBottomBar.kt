package com.redmi.liquiddialer.feature.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassBox
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassConfig
import dev.chrisbanes.haze.HazeState

enum class DialerTab {
    RECENTS,
    CONTACTS
}

/**
 * Liquid Glass Floating Bottom Navigation Bar
 * Features:
 * 1. Left Segmented Glass Pill: [Recents] and [Contacts] joined together.
 * 2. Right Detached Glass Island: [Keypad] button.
 * 3. Dynamic Scroll Morphing: When user scrolls, [Contacts] smoothly collapses/hides,
 *    leaving a perfectly balanced 1-button on the left and 1-button on the right.
 */
@Composable
fun LiquidGlassBottomBar(
    currentTab: DialerTab,
    isScrolled: Boolean,
    hazeState: HazeState?,
    onTabSelected: (DialerTab) -> Unit,
    onKeypadToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barGlassConfig = LiquidGlassConfig(
        blur = 12.dp,
        refractionHeight = 28f,
        refractionAmount = -20f,
        chromaticAberration = 4f,
        tintOpacity = 0.16f,
        rimIntensity = 0.85f
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // LEFT SIDE: Connected Segmented Glass Pill (Recents + Contacts)
            LiquidGlassBox(
                modifier = Modifier.clip(RoundedCornerShape(32.dp)),
                shape = RoundedCornerShape(32.dp),
                config = barGlassConfig,
                hazeState = hazeState
            ) {
                Row(
                    modifier = Modifier
                        .height(56.dp)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Recents Tab Button
                    PillTabItem(
                        iconRes = R.drawable.ic_recents,
                        title = "Recents",
                        isSelected = currentTab == DialerTab.RECENTS,
                        onClick = { onTabSelected(DialerTab.RECENTS) }
                    )

                    // Contacts Tab Button (Smoothly hides on scroll)
                    AnimatedVisibility(
                        visible = !isScrolled,
                        enter = fadeIn() + expandHorizontally(
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        ),
                        exit = fadeOut() + shrinkHorizontally(
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        )
                    ) {
                        PillTabItem(
                            iconRes = R.drawable.ic_contacts,
                            title = "Contacts",
                            isSelected = currentTab == DialerTab.CONTACTS,
                            onClick = { onTabSelected(DialerTab.CONTACTS) }
                        )
                    }
                }
            }

            // RIGHT SIDE: Detached Liquid Glass Keypad Island Button
            LiquidGlassBox(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.3f)),
                        onClick = onKeypadToggle
                    ),
                shape = CircleShape,
                config = barGlassConfig.copy(
                    tintOpacity = 0.22f,
                    rimIntensity = 0.95f
                ),
                hazeState = hazeState
            ) {
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_keypad),
                        contentDescription = "Keypad",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PillTabItem(
    iconRes: Int,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val activeColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.55f),
        label = "tabColor"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(26.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = title,
            tint = activeColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 14.sp,
            color = activeColor
        )
    }
}
