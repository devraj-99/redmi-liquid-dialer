package com.redmi.liquiddialer.feature.contextmenu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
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
import com.redmi.liquiddialer.core.telecom.CallLogItem
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassBox
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassConfig
import dev.chrisbanes.haze.HazeState

/**
 * Long-Press Liquid Glass Action Modal
 * Features:
 * - Smooth spring physics animation (scale + alpha)
 * - Background Haze blur
 * - 5 Actions with high quality vector icons (No emojis)
 *   1. Send a message
 *   2. Edit
 *   3. Copy
 *   4. Delete
 *   5. Select
 */
@Composable
fun LiquidGlassCallActionModal(
    visible: Boolean,
    item: CallLogItem?,
    hazeState: HazeState?,
    onDismiss: () -> Unit,
    onSendMessage: (CallLogItem) -> Unit,
    onEditNumber: (CallLogItem) -> Unit,
    onCopyNumber: (CallLogItem) -> Unit,
    onDeleteCall: (CallLogItem) -> Unit,
    onSelectMode: (CallLogItem) -> Unit
) {
    AnimatedVisibility(
        visible = visible && item != null,
        enter = fadeIn() + scaleIn(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            initialScale = 0.88f
        ),
        exit = fadeOut() + scaleOut(targetScale = 0.92f)
    ) {
        if (item == null) return@AnimatedVisibility

        // Modal backdrop overlay (clickable to dismiss)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            // Liquid Glass Context Card
            LiquidGlassBox(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .clip(RoundedCornerShape(26.dp)),
                shape = RoundedCornerShape(26.dp),
                config = LiquidGlassConfig(
                    blur = 16.dp,
                    refractionHeight = 40f,
                    refractionAmount = -28f,
                    chromaticAberration = 5f,
                    tintOpacity = 0.18f,
                    rimIntensity = 0.9f
                ),
                hazeState = hazeState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    // Header info
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = item.name ?: item.number,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                        if (item.name != null) {
                            Text(
                                text = item.number,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 13.sp
                            )
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.12f),
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    // 1. Send a message
                    ModalActionRow(
                        iconRes = R.drawable.ic_message,
                        title = "Send a message",
                        onClick = {
                            onDismiss()
                            onSendMessage(item)
                        }
                    )

                    // 2. Edit
                    ModalActionRow(
                        iconRes = R.drawable.ic_edit,
                        title = "Edit number before call",
                        onClick = {
                            onDismiss()
                            onEditNumber(item)
                        }
                    )

                    // 3. Copy
                    ModalActionRow(
                        iconRes = R.drawable.ic_copy,
                        title = "Copy number",
                        onClick = {
                            onDismiss()
                            onCopyNumber(item)
                        }
                    )

                    // 4. Delete
                    ModalActionRow(
                        iconRes = R.drawable.ic_delete,
                        title = "Delete from call log",
                        tint = Color(0xFFFF453A),
                        onClick = {
                            onDismiss()
                            onDeleteCall(item)
                        }
                    )

                    // 5. Select
                    ModalActionRow(
                        iconRes = R.drawable.ic_select,
                        title = "Select (Multi-select)",
                        onClick = {
                            onDismiss()
                            onSelectMode(item)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModalActionRow(
    iconRes: Int,
    title: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = tint,
            fontSize = 15.sp
        )
    }
}
