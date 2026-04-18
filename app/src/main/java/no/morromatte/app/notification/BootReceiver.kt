package no.morromatte.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Gjenopptar daglig varsel etter at telefonen er startet på nytt.
 * WorkManager planlegger seg selv på nytt automatisk fra Android 12+,
 * men denne sikrer bakoverkompatibilitet ned til Android 8 (API 26).
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            DailyReminderWorker.schedule(context)
        }
    }
}
