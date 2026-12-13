package com.callmateai

import android.telecom.Call
import android.telecom.CallScreeningService

class CallMateScreeningService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        val number = details.handle?.schemeSpecificPart.orEmpty()
        val prefs = getSharedPreferences("callmate", MODE_PRIVATE)
        val enabled = prefs.getBoolean("spam", true)
        val blocked = prefs.getStringSet("blocked", emptySet()).orEmpty()
        val normalized = normalize(number)
        val shouldBlock = enabled && normalized.isNotBlank() && blocked.any { normalize(it) == normalized }
        val response = CallResponse.Builder()
            .setDisallowCall(shouldBlock).setRejectCall(shouldBlock)
            .setSkipCallLog(false).setSkipNotification(false).build()
        respondToCall(details, response)
    }
    private fun normalize(value: String) = value.filter { it.isDigit() }.takeLast(10)
}
