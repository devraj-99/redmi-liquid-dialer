package com.redmi.liquiddialer.feature.keypad

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.redmi.liquiddialer.R
import com.redmi.liquiddialer.core.telecom.ContactItem
import com.redmi.liquiddialer.core.telecom.SimAccount
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassBox
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassConfig
import dev.chrisbanes.haze.HazeState

@Composable
fun LiquidGlassDialerSheet(
    visible: Boolean,
    dialedNumber: String,
    matchedContacts: List<ContactItem>,
    simAccounts: List<SimAccount>,
    hazeState: HazeState?,
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onContactSelect: (ContactItem) -> Unit,
    onCallClick: (simSlot: Int) -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it })
    ) {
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
                rimIntensity = 0.9f
            ),
            hazeState = hazeState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag handle bar
                Box(
                    modifier = Modifier
                        .size(width = 38.dp, height = 4.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 38.dp, height = 4.dp)
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // T9 Matched Contact preview
                if (matchedContacts.isNotEmpty() && dialedNumber.isNotEmpty()) {
                    val topMatch = matchedContacts.first()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onContactSelect(topMatch) }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = topMatch.name,
                            color = Color(0xFF64D2FF),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = topMatch.number,
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 13.sp
                        )
                    }
                }

                // Dialed Number Display
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = dialedNumber.ifEmpty { "Enter Number" },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (dialedNumber.isEmpty()) Color.White.copy(alpha = 0.35f) else Color.White,
                        fontSize = if (dialedNumber.length > 12) 24.sp else 32.sp,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    if (dialedNumber.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true),
                                    onClick = onBackspaceClick
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_backspace),
                                contentDescription = "Backspace",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 12-Key Pad Grid (0-9, *, #) with real Liquid Glass keys
                val keyRows = listOf(
                    listOf("1" to "", "2" to "ABC", "3" to "DEF"),
                    listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
                    listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
                    listOf("*" to "", "0" to "+", "#" to "")
                )

                keyRows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { (digit, letters) ->
                            LiquidGlassKey(
                                digit = digit,
                                letters = letters,
                                hazeState = hazeState,
                                onClick = { onDigitClick(digit) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Dual SIM Call Action Buttons (Redmi Slot 1 & Slot 2)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // SIM 1 Call Button
                    val sim1 = simAccounts.getOrNull(0)
                    DualSimCallButton(
                        simSlot = 0,
                        label = sim1?.displayName ?: "SIM 1",
                        carrier = sim1?.carrierName ?: "Primary",
                        accentColor = Color(0xFF007AFF),
                        hazeState = hazeState,
                        onClick = { onCallClick(0) }
                    )

                    // SIM 2 Call Button
                    val sim2 = simAccounts.getOrNull(1)
                    DualSimCallButton(
                        simSlot = 1,
                        label = sim2?.displayName ?: "SIM 2",
                        carrier = sim2?.carrierName ?: "Secondary",
                        accentColor = Color(0xFF34C759),
                        hazeState = hazeState,
                        onClick = { onCallClick(1) }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun LiquidGlassKey(
    digit: String,
    letters: String,
    hazeState: HazeState?,
    onClick: () -> Unit
) {
    LiquidGlassBox(
        modifier = Modifier
            .size(width = 96.dp, height = 58.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White.copy(alpha = 0.3f)),
                onClick = onClick
            ),
        shape = RoundedCornerShape(22.dp),
        config = LiquidGlassConfig(
            blur = 8.dp,
            refractionHeight = 22f,
            refractionAmount = -16f,
            tintOpacity = 0.12f,
            rimIntensity = 0.8f
        ),
        hazeState = hazeState
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = digit,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 26.sp
            )
            if (letters.isNotEmpty()) {
                Text(
                    text = letters,
                    color = Color.White.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}

@Composable
private fun DualSimCallButton(
    simSlot: Int,
    label: String,
    carrier: String,
    accentColor: Color,
    hazeState: HazeState?,
    onClick: () -> Unit
) {
    LiquidGlassBox(
        modifier = Modifier
            .width(155.dp)
            .height(54.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor.copy(alpha = 0.35f)),
                onClick = onClick
            ),
        shape = RoundedCornerShape(26.dp),
        config = LiquidGlassConfig(
            blur = 12.dp,
            refractionHeight = 24f,
            refractionAmount = -18f,
            tintColor = accentColor,
            tintOpacity = 0.22f,
            borderColor = accentColor.copy(alpha = 0.45f),
            rimIntensity = 0.95f
        ),
        hazeState = hazeState
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_call),
                contentDescription = "Call $label",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = label,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = carrier,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }
    }
}
