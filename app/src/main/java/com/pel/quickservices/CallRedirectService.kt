package com.pel.quickservices

import android.net.Uri
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle

/**
 * Modifica automaticamente le chiamate in uscita:
 * - toglie il prefisso internazionale (+39 / 0039) se presente
 * - antepone il codice 41460039
 * - esclude i numeri verdi (800...) e i numeri di emergenza
 * - se il numero e' gia' nel formato finale (inizia con 4146) lo lascia invariato
 *
 * NB: Android impedisce a livello di sistema il reindirizzamento dei numeri
 * di emergenza, quindi quel controllo qui e' solo una sicurezza aggiuntiva.
 */
class CallRedirectService : CallRedirectionService() {

    private val TARGET_PREFIX = "41460039"
    private val EMERGENCY_NUMBERS = setOf("112", "113", "115", "117", "118")

    override fun onPlaceCall(
        handle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean
    ) {
        val originalNumber = handle.schemeSpecificPart ?: ""
        val newNumber = transform(originalNumber)

        if (newNumber == originalNumber) {
            placeCallUnmodified()
        } else {
            val newUri = Uri.fromParts("tel", newNumber, null)
            redirectCall(newUri, initialPhoneAccount, false)
        }
    }

    private fun transform(original: String): String {
        val cleaned = original.replace(Regex("[\\s\\-()]"), "")

        // Numero di emergenza: mai toccare
        val digitsOnly = cleaned.replace(Regex("[^0-9]"), "")
        if (EMERGENCY_NUMBERS.contains(digitsOnly)) return original

        // Gia' processato (inizia gia' con 4146): lascia com'e'
        if (cleaned.startsWith("4146")) return original

        // Ricava la parte nazionale togliendo un eventuale prefisso internazionale
        val national = when {
            cleaned.startsWith("+39") -> cleaned.substring(3)
            cleaned.startsWith("0039") -> cleaned.substring(4)
            else -> cleaned
        }

        // Numero verde: mai toccare
        if (national.startsWith("800")) return original

        return TARGET_PREFIX + national
    }
}
