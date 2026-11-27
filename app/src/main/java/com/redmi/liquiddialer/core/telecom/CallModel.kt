package com.redmi.liquiddialer.core.telecom

enum class CallType {
    INCOMING,
    OUTGOING,
    MISSED,
    REJECTED,
    BLOCKED
}

data class CallLogItem(
    val id: Long,
    val name: String?,
    val number: String,
    val type: CallType,
    val timestamp: Long,
    val durationSeconds: Long,
    val simSlot: Int = 0,               // 0 = SIM 1, 1 = SIM 2
    val simName: String = "SIM 1",       // e.g. "Jio 5G", "Airtel"
    val photoUri: String? = null
)

data class SimAccount(
    val slotIndex: Int,                 // 0 or 1
    val displayName: String,            // "Jio", "Airtel"
    val carrierName: String,
    val phoneNumber: String? = null,
    val subscriptionId: Int
)

data class ContactItem(
    val id: Long,
    val name: String,
    val number: String,
    val photoUri: String? = null
)
