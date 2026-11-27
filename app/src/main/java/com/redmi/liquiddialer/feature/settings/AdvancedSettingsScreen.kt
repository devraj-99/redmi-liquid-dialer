package com.redmi.liquiddialer.feature.settings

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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

@Composable
fun AdvancedSettingsScreen(
    visible: Boolean,
    isAmoled: Boolean,
    isDarkTheme: Boolean,
    hazeState: HazeState?,
    onAmoledToggle: (Boolean) -> Unit,
    onDarkThemeToggle: (Boolean) -> Unit,
    onOpenSpamBlocklist: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenRecordings: () -> Unit,
    onOpenAiIntelligence: () -> Unit,
    onOpenAppLock: () -> Unit,
    onDismiss: () -> Unit
) {
    // Glass shader parameters sliders
    var blurValue by remember { mutableFloatStateOf(10f) }
    var refractionHeightValue by remember { mutableFloatStateOf(36f) }
    var chromaticValue by remember { mutableFloatStateOf(4.5f) }

    // Telephony settings
    var autoSimSelect by remember { mutableStateOf(false) }
    var defaultSimSlot by remember { mutableStateOf(0) }

    // Recording settings
    var autoRecordCalls by remember { mutableStateOf(false) }

    AnimatedVisibility(visible = visible) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AmoledBlack.copy(alpha = 0.96f))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Settings & Features",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 24.sp
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(text = "Close", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // SECTION 1: QUICK SMART TOOLS
                    item {
                        SettingsCategoryTitle(title = "Smart Hub & Tools")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickToolTile(
                                iconRes = R.drawable.ic_ai_sparkle,
                                label = "AI Intelligence",
                                accent = Color(0xFF64D2FF),
                                hazeState = hazeState,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenAiIntelligence
                            )
                            QuickToolTile(
                                iconRes = R.drawable.ic_analytics,
                                label = "Call Analytics",
                                accent = Color(0xFF007AFF),
                                hazeState = hazeState,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenAnalytics
                            )
                            QuickToolTile(
                                iconRes = R.drawable.ic_shield,
                                label = "Blocklist & Spam",
                                accent = Color(0xFFFF9500),
                                hazeState = hazeState,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenSpamBlocklist
                            )
                            QuickToolTile(
                                iconRes = R.drawable.ic_mic,
                                label = "Recordings",
                                accent = Color(0xFFFF3B30),
                                hazeState = hazeState,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenRecordings
                            )
                        }
                    }

                    // SECTION 2: LIQUID GLASS & DISPLAY
                    item {
                        SettingsCategoryTitle(title = "Liquid Glass Shader Tuning")
                        LiquidGlassBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp)),
                            shape = RoundedCornerShape(20.dp),
                            config = LiquidGlassConfig(blur = 12.dp, tintOpacity = 0.15f),
                            hazeState = hazeState
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                SettingsSwitchRow(
                                    title = "AMOLED True Black",
                                    subtitle = "Pure #000000 surface for maximum glass optical refraction",
                                    checked = isAmoled,
                                    onCheckedChange = onAmoledToggle
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 12.dp))

                                SettingsSwitchRow(
                                    title = "Dark Theme",
                                    subtitle = "Toggle dark / light crystal glass",
                                    checked = isDarkTheme,
                                    onCheckedChange = onDarkThemeToggle
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 12.dp))

                                Text(text = "Lens Blur: ${blurValue.toInt()} dp", color = Color.White, fontSize = 14.sp)
                                Slider(
                                    value = blurValue,
                                    onValueChange = { blurValue = it },
                                    valueRange = 4f..24f,
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFF34C759), activeTrackColor = Color(0xFF34C759))
                                )

                                Text(text = "Refraction Stripe Width: ${refractionHeightValue.toInt()} px", color = Color.White, fontSize = 14.sp)
                                Slider(
                                    value = refractionHeightValue,
                                    onValueChange = { refractionHeightValue = it },
                                    valueRange = 10f..60f,
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFF007AFF), activeTrackColor = Color(0xFF007AFF))
                                )

                                Text(text = "Chromatic Aberration: ${"%.1f".format(chromaticValue)} (7-Sample Dispersion)", color = Color.White, fontSize = 14.sp)
                                Slider(
                                    value = chromaticValue,
                                    onValueChange = { chromaticValue = it },
                                    valueRange = 0f..10f,
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFFFF9500), activeTrackColor = Color(0xFFFF9500))
                                )
                            }
                        }
                    }

                    // SECTION 3: DUAL SIM & TELEPHONY
                    item {
                        SettingsCategoryTitle(title = "Redmi Dual SIM & Telecom")
                        LiquidGlassBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp)),
                            shape = RoundedCornerShape(20.dp),
                            config = LiquidGlassConfig(blur = 12.dp, tintOpacity = 0.15f),
                            hazeState = hazeState
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                SettingsSwitchRow(
                                    title = "Auto-Remember Last Used SIM",
                                    subtitle = "Automatically select the SIM last used with each contact",
                                    checked = autoSimSelect,
                                    onCheckedChange = { autoSimSelect = it }
                                )

                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = "Preferred Primary Calling SIM", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                        Text(text = if (defaultSimSlot == 0) "SIM 1 (Slot 0)" else "SIM 2 (Slot 1)", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF007AFF))
                                            .clickable { defaultSimSlot = if (defaultSimSlot == 0) 1 else 0 }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(text = "Switch SIM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    // SECTION 4: PRIVACY & APP LOCK
                    item {
                        SettingsCategoryTitle(title = "Privacy & Security")
                        LiquidGlassBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp)),
                            shape = RoundedCornerShape(20.dp),
                            config = LiquidGlassConfig(blur = 12.dp, tintOpacity = 0.15f),
                            hazeState = hazeState
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onOpenAppLock),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(painter = painterResource(id = R.drawable.ic_lock), contentDescription = null, tint = Color(0xFF64D2FF), modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(text = "Private Vault & Hidden Contacts", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                            Text(text = "Protected with 4-digit PIN / Biometrics", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
                                        }
                                    }
                                    Text(text = "Open", color = Color(0xFF64D2FF), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(40.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryTitle(title: String) {
    Text(
        text = title,
        color = Color.White.copy(alpha = 0.6f),
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(text = subtitle, color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF34C759))
        )
    }
}

@Composable
private fun QuickToolTile(
    iconRes: Int,
    label: String,
    accent: Color,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassBox(
        modifier = modifier
            .height(88.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        config = LiquidGlassConfig(
            blur = 8.dp,
            tintColor = accent,
            tintOpacity = 0.16f,
            borderColor = accent.copy(alpha = 0.35f),
            rimIntensity = 0.85f
        ),
        hazeState = hazeState
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(painter = painterResource(id = iconRes), contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}
