package com.redmi.liquiddialer.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.redmi.liquiddialer.R
import com.redmi.liquiddialer.core.telecom.CallLogItem
import com.redmi.liquiddialer.core.telecom.CallLogRepository
import com.redmi.liquiddialer.core.telecom.CallType
import com.redmi.liquiddialer.core.telecom.ContactItem
import com.redmi.liquiddialer.core.telecom.ContactsRepository
import com.redmi.liquiddialer.core.telecom.SimAccount
import com.redmi.liquiddialer.core.telecom.XiaomiTelephonyManager
import com.redmi.liquiddialer.core.theme.AmoledBlack
import com.redmi.liquiddialer.core.theme.GlassAccentGreen
import com.redmi.liquiddialer.core.theme.GlassAccentRed
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassBox
import com.redmi.liquiddialer.core.ui.glass.LiquidGlassConfig
import com.redmi.liquiddialer.feature.ai.AiIntelligenceSheet
import com.redmi.liquiddialer.feature.analytics.CallAnalyticsSheet
import com.redmi.liquiddialer.feature.contacts.AddContactDialog
import com.redmi.liquiddialer.feature.contacts.ContactDetailSheet
import com.redmi.liquiddialer.feature.contextmenu.LiquidGlassCallActionModal
import com.redmi.liquiddialer.feature.incall.ActiveCallOverlay
import com.redmi.liquiddialer.feature.keypad.LiquidGlassDialerSheet
import com.redmi.liquiddialer.feature.navigation.DialerTab
import com.redmi.liquiddialer.feature.navigation.LiquidGlassBottomBar
import com.redmi.liquiddialer.feature.recording.RecordingsSheet
import com.redmi.liquiddialer.feature.security.AppLockDialog
import com.redmi.liquiddialer.feature.settings.AdvancedSettingsScreen
import com.redmi.liquiddialer.feature.spam.BlocklistSheet
import dev.chrisbanes.haze.HazeState
import com.redmi.liquiddialer.core.ui.glass.glassSource
import com.redmi.liquiddialer.core.ui.glass.rememberGlassState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    isAmoled: Boolean,
    isDarkTheme: Boolean,
    onAmoledToggle: (Boolean) -> Unit,
    onDarkThemeToggle: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val telephonyManager = remember { XiaomiTelephonyManager(context) }
    val callLogRepository = remember { CallLogRepository(context) }
    val contactsRepository = remember { ContactsRepository(context) }

    // Haze backdrop state for glass sampling
    val hazeState = rememberGlassState()
    var headerHeightPx by remember { mutableStateOf(0) }
    val headerHeightDp = with(androidx.compose.ui.platform.LocalDensity.current) { headerHeightPx.toDp() }

    // Call and contact states
    var allCalls by remember { mutableStateOf<List<CallLogItem>>(emptyList()) }
    var contacts by remember { mutableStateOf<List<ContactItem>>(emptyList()) }
    var simAccounts by remember { mutableStateOf<List<SimAccount>>(emptyList()) }

    var selectedFilter by remember { mutableStateOf(CallFilter.ALL) }
    var currentTab by remember { mutableStateOf(DialerTab.RECENTS) }

    // Keypad state
    var isKeypadOpen by remember { mutableStateOf(false) }
    var dialedNumber by remember { mutableStateOf("") }
    var matchedContacts by remember { mutableStateOf<List<ContactItem>>(emptyList()) }

    // Active in-call simulation overlay state
    var activeCallSession by remember { mutableStateOf<Pair<String, String>?>(null) } // Name to Number

    // Modals & Sheets
    var selectedModalCall by remember { mutableStateOf<CallLogItem?>(null) }
    var isModalOpen by remember { mutableStateOf(false) }

    var selectedContactDetail by remember { mutableStateOf<ContactItem?>(null) }
    var isContactDetailOpen by remember { mutableStateOf(false) }

    var isAddContactOpen by remember { mutableStateOf(false) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var isSpamSheetOpen by remember { mutableStateOf(false) }
    var isAnalyticsOpen by remember { mutableStateOf(false) }
    var isRecordingsOpen by remember { mutableStateOf(false) }
    var isAiSheetOpen by remember { mutableStateOf(false) }
    var isAppLockOpen by remember { mutableStateOf(false) }

    // LazyList state for scroll detection
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 30
        }
    }

    // Load call logs and contacts
    LaunchedEffect(Unit) {
        allCalls = callLogRepository.getRecentCalls()
        contacts = contactsRepository.getContacts()
        simAccounts = telephonyManager.getActiveSimAccounts()
    }

    // Update T9 match on dialing
    LaunchedEffect(dialedNumber) {
        matchedContacts = contactsRepository.searchT9(contacts, dialedNumber)
    }

    // Filter calls
    val filteredCalls = remember(allCalls, selectedFilter) {
        when (selectedFilter) {
            CallFilter.ALL -> allCalls
            CallFilter.MISSED -> allCalls.filter { it.type == CallType.MISSED }
            CallFilter.BLOCKED -> allCalls.filter { it.type == CallType.BLOCKED || it.type == CallType.REJECTED }
        }
    }

    val missedCount = remember(allCalls) { allCalls.count { it.type == CallType.MISSED } }
    val blockedCount = remember(allCalls) { allCalls.count { it.type == CallType.BLOCKED || it.type == CallType.REJECTED } }

    // SIBLING ROOT HIERARCHY (Strict crash prevention rule)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isAmoled) AmoledBlack else MaterialTheme.colorScheme.background)
    ) {
        // LAYER 1: SAMPLED BACKDROP CONTENT LAYER
        Box(
            modifier = Modifier
                .fillMaxSize()
                .glassSource(state = hazeState)
                .background(if (isAmoled) AmoledBlack else MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                // Main Content List
                when (currentTab) {
                    DialerTab.RECENTS -> {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = headerHeightDp, bottom = 120.dp)
                        ) {
                            items(filteredCalls, key = { it.id }) { call ->
                                CallLogItemRow(
                                    item = call,
                                    onClick = {
                                        activeCallSession = (call.name ?: call.number) to call.number
                                        telephonyManager.placeCall(call.number, call.simSlot)
                                    },
                                    onLongClick = {
                                        selectedModalCall = call
                                        isModalOpen = true
                                    }
                                )
                            }
                        }
                    }
                    DialerTab.CONTACTS -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(top = headerHeightDp, bottom = 120.dp)
                            ) {
                                items(contacts, key = { it.id }) { contact ->
                                    ContactItemRow(
                                        item = contact,
                                        onClick = {
                                            selectedContactDetail = contact
                                            isContactDetailOpen = true
                                        }
                                    )
                                }
                            }

                            // Add Contact Floating Button
                            LiquidGlassBox(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 20.dp, bottom = 90.dp)
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .clickable { isAddContactOpen = true },
                                shape = CircleShape,
                                config = LiquidGlassConfig(
                                    blur = 10.dp,
                                    tintColor = Color(0xFF34C759),
                                    tintOpacity = 0.35f,
                                    borderColor = Color(0xFF34C759).copy(alpha = 0.5f),
                                    rimIntensity = 0.95f
                                ),
                                hazeState = null // inside source layer
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_person_add),
                                        contentDescription = "Add Contact",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // LAYER 2: TOP SUBTLE BLUR FADE (Smooth transition when list scrolls under)
        AnimatedVisibility(
            visible = isScrolled,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                (if (isAmoled) AmoledBlack else MaterialTheme.colorScheme.background).copy(alpha = 0.95f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // HEADER: real glass, sibling of the sampled list (list scrolls under it)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { headerHeightPx = it.height }
        ) {
            Box(modifier = Modifier.statusBarsPadding()) {
                // Header Cards (All / Missed / Blocked)
                TopCardsHeader(
                    selectedFilter = selectedFilter,
                    allCount = allCalls.size,
                    missedCount = missedCount,
                    blockedCount = blockedCount,
                    isScrolled = isScrolled,
                    hazeState = hazeState,
                    onFilterSelect = { filter ->
                        selectedFilter = filter
                        if (filter == CallFilter.BLOCKED) {
                            isSpamSheetOpen = true
                        }
                    },
                    onMenuClick = { isSettingsOpen = true }
                )

            }
        }

        // LAYER 3: FLOATING GLASS OVERLAYS (SIBLINGS OF BACKDROP, NEVER CHILDREN)

        // Bottom Bar (Left Pill: Recents+Contacts, Right Island: Keypad)
        LiquidGlassBottomBar(
            currentTab = currentTab,
            isScrolled = isScrolled,
            hazeState = hazeState,
            onTabSelected = { currentTab = it },
            onKeypadToggle = { isKeypadOpen = !isKeypadOpen },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )

        // Keypad Sheet
        LiquidGlassDialerSheet(
            visible = isKeypadOpen,
            dialedNumber = dialedNumber,
            matchedContacts = matchedContacts,
            simAccounts = simAccounts,
            hazeState = hazeState,
            onDigitClick = { digit -> dialedNumber += digit },
            onBackspaceClick = {
                if (dialedNumber.isNotEmpty()) {
                    dialedNumber = dialedNumber.dropLast(1)
                }
            },
            onContactSelect = { contact ->
                dialedNumber = contact.number
            },
            onCallClick = { simSlot ->
                if (dialedNumber.isNotEmpty()) {
                    activeCallSession = (matchedContacts.firstOrNull()?.name ?: dialedNumber) to dialedNumber
                    telephonyManager.placeCall(dialedNumber, simSlot)
                }
            },
            onDismiss = { isKeypadOpen = false }
        )

        // Long-Press Context Menu Modal
        LiquidGlassCallActionModal(
            visible = isModalOpen,
            item = selectedModalCall,
            hazeState = hazeState,
            onDismiss = { isModalOpen = false },
            onSendMessage = { call -> telephonyManager.sendSms(call.number) },
            onEditNumber = { call ->
                dialedNumber = call.number
                isKeypadOpen = true
            },
            onCopyNumber = { call -> telephonyManager.copyToClipboard("Phone Number", call.number) },
            onDeleteCall = { call ->
                coroutineScope.launch {
                    callLogRepository.deleteCall(call.id)
                    allCalls = allCalls.filter { it.id != call.id }
                }
            },
            onSelectMode = { /* Multi-select mode trigger */ }
        )

        // Contact Detail Sheet with QR Code
        ContactDetailSheet(
            contact = selectedContactDetail,
            visible = isContactDetailOpen,
            hazeState = hazeState,
            onDismiss = { isContactDetailOpen = false },
            onCall = { number ->
                activeCallSession = (selectedContactDetail?.name ?: number) to number
                telephonyManager.placeCall(number, 0)
            },
            onMessage = { number -> telephonyManager.sendSms(number) },
            onDelete = { contact ->
                contacts = contacts.filter { it.id != contact.id }
            }
        )

        // Add Contact Dialog
        AddContactDialog(
            visible = isAddContactOpen,
            hazeState = hazeState,
            onDismiss = { isAddContactOpen = false },
            onSave = { name, number, _, _ ->
                val newContact = ContactItem(System.currentTimeMillis(), name, number)
                contacts = listOf(newContact) + contacts
            }
        )

        // Spam & Blocklist Sheet
        BlocklistSheet(
            visible = isSpamSheetOpen,
            hazeState = hazeState,
            onDismiss = { isSpamSheetOpen = false }
        )

        // Call Analytics Sheet
        CallAnalyticsSheet(
            visible = isAnalyticsOpen,
            totalCalls = allCalls.size,
            missedCount = missedCount,
            hazeState = hazeState,
            onDismiss = { isAnalyticsOpen = false }
        )

        // Call Recordings Sheet
        RecordingsSheet(
            visible = isRecordingsOpen,
            hazeState = hazeState,
            onDismiss = { isRecordingsOpen = false }
        )

        // AI Intelligence Sheet
        AiIntelligenceSheet(
            visible = isAiSheetOpen,
            hazeState = hazeState,
            onDismiss = { isAiSheetOpen = false }
        )

        // Privacy Vault App Lock
        AppLockDialog(
            visible = isAppLockOpen,
            hazeState = hazeState,
            onUnlocked = { /* Unlocked hidden contacts */ },
            onDismiss = { isAppLockOpen = false }
        )

        // Master Settings Screen
        AdvancedSettingsScreen(
            visible = isSettingsOpen,
            isAmoled = isAmoled,
            isDarkTheme = isDarkTheme,
            hazeState = hazeState,
            onAmoledToggle = onAmoledToggle,
            onDarkThemeToggle = onDarkThemeToggle,
            onOpenSpamBlocklist = {
                isSettingsOpen = false
                isSpamSheetOpen = true
            },
            onOpenAnalytics = {
                isSettingsOpen = false
                isAnalyticsOpen = true
            },
            onOpenRecordings = {
                isSettingsOpen = false
                isRecordingsOpen = true
            },
            onOpenAiIntelligence = {
                isSettingsOpen = false
                isAiSheetOpen = true
            },
            onOpenAppLock = {
                isSettingsOpen = false
                isAppLockOpen = true
            },
            onDismiss = { isSettingsOpen = false }
        )

        // In-Call Active Screen Overlay
        activeCallSession?.let { (name, number) ->
            ActiveCallOverlay(
                visible = true,
                callerName = name,
                phoneNumber = number,
                simName = "SIM 1 (Jio 5G)",
                hazeState = hazeState,
                onEndCall = { activeCallSession = null },
                onAddNote = { /* Save in-call note */ }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CallLogItemRow(
    item: CallLogItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val dateFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val timeStr = remember(item.timestamp) { dateFormatter.format(Date(item.timestamp)) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White.copy(alpha = 0.15f)),
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar circle
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            val initial = (item.name ?: item.number).firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            Text(
                text = initial,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Call details
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name ?: item.number,
                color = if (item.type == CallType.MISSED) GlassAccentRed else Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val callTypeDesc = when (item.type) {
                    CallType.INCOMING -> "Incoming"
                    CallType.OUTGOING -> "Outgoing"
                    CallType.MISSED -> "Missed"
                    CallType.BLOCKED -> "Blocked"
                    CallType.REJECTED -> "Rejected"
                }
                Text(
                    text = callTypeDesc,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (item.simSlot == 0) Color(0xFF007AFF).copy(alpha = 0.25f) else Color(0xFF34C759).copy(alpha = 0.25f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (item.simSlot == 0) "SIM 1" else "SIM 2",
                        color = if (item.simSlot == 0) Color(0xFF64D2FF) else Color(0xFF30D158),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = timeStr,
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_call),
                contentDescription = "Call",
                tint = GlassAccentGreen,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ContactItemRow(
    item: ContactItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                maxLines = 1
            )
            Text(
                text = item.number,
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 13.sp
            )
        }

        Icon(
            painter = painterResource(id = R.drawable.ic_call),
            contentDescription = "Call",
            tint = GlassAccentGreen,
            modifier = Modifier.size(20.dp)
        )
    }
}
