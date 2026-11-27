package com.redmi.liquiddialer.feature.contacts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.redmi.liquiddialer.core.telecom.ContactItem
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassBox
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassConfig
import dev.chrisbanes.haze.HazeState

@Composable
fun ContactDetailSheet(
    contact: ContactItem?,
    visible: Boolean,
    hazeState: HazeState?,
    onDismiss: () -> Unit,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    onDelete: (ContactItem) -> Unit
) {
    var showQrCode by remember { mutableStateOf(false) }

    AnimatedVisibility(visible = visible && contact != null) {
        if (contact == null) return@AnimatedVisibility

        LiquidGlassBox(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            config = LiquidGlassConfig(
                blur = 18.dp,
                refractionHeight = 36f,
                refractionAmount = -24f,
                tintOpacity = 0.20f,
                rimIntensity = 0.95f
            ),
            hazeState = hazeState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Avatar
                LiquidGlassBox(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape),
                    shape = CircleShape,
                    config = LiquidGlassConfig(
                        blur = 12.dp,
                        refractionHeight = 24f,
                        refractionAmount = -18f,
                        tintOpacity = 0.22f,
                        rimIntensity = 0.9f
                    ),
                    hazeState = hazeState
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = contact.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 32.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 22.sp
                )

                Text(
                    text = contact.number,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Pills (Call, Message, QR Code, Delete)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ContactActionPill(
                        iconRes = R.drawable.ic_call,
                        label = "Call",
                        accent = Color(0xFF34C759),
                        hazeState = hazeState,
                        onClick = { onCall(contact.number) }
                    )

                    ContactActionPill(
                        iconRes = R.drawable.ic_message,
                        label = "Message",
                        accent = Color(0xFF007AFF),
                        hazeState = hazeState,
                        onClick = { onMessage(contact.number) }
                    )

                    ContactActionPill(
                        iconRes = R.drawable.ic_qr_code,
                        label = if (showQrCode) "Hide QR" else "QR Share",
                        accent = Color(0xFFFF9500),
                        hazeState = hazeState,
                        onClick = { showQrCode = !showQrCode }
                    )

                    ContactActionPill(
                        iconRes = R.drawable.ic_delete,
                        label = "Delete",
                        accent = Color(0xFFFF3B30),
                        hazeState = hazeState,
                        onClick = {
                            onDelete(contact)
                            onDismiss()
                        }
                    )
                }

                if (showQrCode) {
                    Spacer(modifier = Modifier.height(20.dp))
                    LiquidGlassBox(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        config = LiquidGlassConfig(
                            blur = 8.dp,
                            tintOpacity = 0.3f,
                            rimIntensity = 0.8f
                        ),
                        hazeState = hazeState
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_qr_code),
                                contentDescription = "QR Code",
                                tint = Color.White,
                                modifier = Modifier.size(120.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Scan to add ${contact.name}",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun ContactActionPill(
    iconRes: Int,
    label: String,
    accent: Color,
    hazeState: HazeState?,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        LiquidGlassBox(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape),
            shape = CircleShape,
            config = LiquidGlassConfig(
                blur = 8.dp,
                refractionHeight = 20f,
                refractionAmount = -14f,
                tintColor = accent,
                tintOpacity = 0.22f,
                borderColor = accent.copy(alpha = 0.4f),
                rimIntensity = 0.85f
            ),
            hazeState = hazeState
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}
