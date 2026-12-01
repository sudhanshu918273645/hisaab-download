package com.hisaab.app.feature.reminders

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Hands a composed reminder message to the shopkeeper's **own** WhatsApp or SMS app.
 *
 * This is an Intent hand-off, not an API integration: Hisaab never sends a message on the
 * user's behalf. The returned [Boolean] means only "the system opened an app for review" —
 * it never means the message was delivered. The UI must never claim delivery.
 */
class ReminderSender @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    /**
     * Opens a `wa.me` deep link in WhatsApp. If WhatsApp is not installed, the same link is
     * handed to the chooser/browser so the flow still works without a fallback integration.
     *
     * @return true when an app was launched for the user to review (not a delivery receipt).
     */
    fun sendWhatsApp(phone: String, message: String): Boolean {
        val link = "https://wa.me/${whatsappPhone(phone)}?text=${Uri.encode(message)}"
        val direct = Intent(Intent.ACTION_VIEW, Uri.parse(link)).apply {
            setPackage("com.whatsapp")
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return try {
            context.startActivity(direct)
            true
        } catch (e: ActivityNotFoundException) {
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(link))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }.isSuccess
        }
    }

    /**
     * Opens the device's SMS composer with the number and body pre-filled. The user still
     * presses send in their own app; carrier charges, if any, are the user's own.
     *
     * @return true when an SMS app was launched for review (not a delivery receipt).
     */
    fun sendSms(phone: String, message: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$phone")).apply {
            putExtra("sms_body", message)
        }
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess

    companion object {
        /**
         * WhatsApp expects a country-code number: a bare 10-digit Indian number becomes
         * `91...`; anything else is used as typed (digits only).
         */
        internal fun whatsappPhone(phone: String): String {
            val digits = phone.filter { it.isDigit() }
            return if (digits.length == 10) "91$digits" else digits
        }
    }
}
