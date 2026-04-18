package no.morromatte.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import no.morromatte.app.MainActivity

private const val CHANNEL_ID   = "mattemorro_daily"
private const val CHANNEL_NAME = "Daglig påminnelse"
private const val NOTIF_ID     = 1001

object NotificationHelper {

    /** Oppretter notification channel (må kalles ved oppstart, trygt å kalle flere ganger). */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daglig påminnelse om å løse matteoppgaven"
            enableVibration(true)
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    /** Sender daglig påminnelsesvarsling. Kalles fra WorkManager. */
    fun sendDailyReminder(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val messages = listOf(
            "🧮 Klar for dagens matteutfordring?" to "Du har ikke løst dagens oppgave ennå!",
            "⭐ Ny dag, ny utfordring!" to "Kom og løs dagens matteoppgave!",
            "🔥 Hold rekken i gang!" to "Løs dagens oppgave og hold rekken gående!",
            "🏆 Bli en mattemester!" to "Dagens utfordring venter på deg!"
        ).random()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(messages.first)
            .setContentText(messages.second)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // NotificationManagerCompat respekterer at brukeren kan slå av varsler
        with(NotificationManagerCompat.from(context)) {
            notify(NOTIF_ID, notification)
        }
    }
}
