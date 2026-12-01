package com.hisaab.app.feature.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.hisaab.app.MainActivity
import com.hisaab.app.R
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.Party
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Shows the local, inexact due-date reminder. No network, no silent message send. */
class ReminderNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = context.getString(R.string.reminder_channel_desc) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /**
     * Tapping the notification opens the app at that party. The amount uses [MoneyFormat]
     * but the string resource already carries the ₹ symbol, so only the digits are passed
     * in — otherwise the shopkeeper would see "₹₹5,000".
     */
    fun showDueReminder(party: Party, netPaise: Long) {
        ensureChannel()

        val deepLink = Uri.parse("hisaab://party/${party.id}")
        val openApp = Intent(Intent.ACTION_VIEW, deepLink, context, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            context,
            party.id.hashCode(),
            openApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val amount = MoneyFormat.rupees(netPaise).removePrefix(MoneyFormat.SYMBOL)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_hisaab)
            .setContentTitle(context.getString(R.string.reminder_notif_title, party.name))
            .setContentText(context.getString(R.string.reminder_notif_body, amount))
            // Never show a customer's name or dues on a locked phone.
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        // On denial the reminder is still stored and the worker still runs; only the
        // notification is skipped. Never crash for a permission the user declined.
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context).notify(party.id.hashCode(), notification)
        }
    }

    companion object {
        const val CHANNEL_ID = "reminders"
    }
}
