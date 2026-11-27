package com.redmi.liquiddialer.core.telecom

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.widget.Toast

class XiaomiTelephonyManager(private val context: Context) {

    private val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
    private val subscriptionManager = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager

    @SuppressLint("MissingPermission")
    fun getActiveSimAccounts(): List<SimAccount> {
        val list = mutableListOf<SimAccount>()
        try {
            val subInfos: List<SubscriptionInfo>? = subscriptionManager?.activeSubscriptionInfoList
            subInfos?.forEach { info ->
                list.add(
                    SimAccount(
                        slotIndex = info.simSlotIndex,
                        displayName = info.displayName?.toString() ?: "SIM ${info.simSlotIndex + 1}",
                        carrierName = info.carrierName?.toString() ?: "Carrier",
                        phoneNumber = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            try { subscriptionManager?.getPhoneNumber(info.subscriptionId) } catch (e: Exception) { null }
                        } else {
                            @Suppress("DEPRECATION")
                            info.number
                        },
                        subscriptionId = info.subscriptionId
                    )
                )
            }
        } catch (e: Exception) {
            // Default fallback if permissions not yet granted
            list.add(SimAccount(0, "SIM 1", "Default", null, 1))
        }
        if (list.isEmpty()) {
            list.add(SimAccount(0, "SIM 1", "Default", null, 1))
        }
        return list
    }

    /**
     * Direct Call Execution optimized for Redmi / Xiaomi HyperOS / MIUI
     * Bypasses the system chooser dialog by providing the direct Telecom PhoneAccountHandle
     */
    @SuppressLint("MissingPermission")
    fun placeCall(phoneNumber: String, simSlot: Int = 0) {
        val cleanNumber = phoneNumber.replace(" ", "").replace("-", "")
        if (cleanNumber.isBlank()) return

        val uri = Uri.parse("tel:$cleanNumber")
        val callIntent = Intent(Intent.ACTION_CALL, uri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK

            // Bind specific PhoneAccount for Dual SIM without delay
            try {
                val callCapableAccounts = telecomManager?.callCapablePhoneAccounts
                if (!callCapableAccounts.isNullOrEmpty()) {
                    val targetAccount: PhoneAccountHandle? = if (simSlot < callCapableAccounts.size) {
                        callCapableAccounts[simSlot]
                    } else {
                        callCapableAccounts.firstOrNull()
                    }
                    targetAccount?.let {
                        putExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, it)
                    }
                }
            } catch (e: Exception) {
                // TelecomManager permission check fallback
            }
        }

        try {
            context.startActivity(callIntent)
        } catch (e: Exception) {
            // Fallback to ACTION_DIAL if CALL_PHONE is denied
            val dialIntent = Intent(Intent.ACTION_DIAL, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(dialIntent)
        }
    }

    fun sendSms(phoneNumber: String) {
        val cleanNumber = phoneNumber.replace(" ", "").replace("-", "")
        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$cleanNumber")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(smsIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open messaging app", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copied $text", Toast.LENGTH_SHORT).show()
    }
}
