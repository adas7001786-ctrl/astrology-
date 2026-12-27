package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class CosmicEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CosmicEventNotifier.ensureChannel(context)
            CosmicEventNotifier.rescheduleSavedTransitAlertsOnBoot(context)
            return
        }
        val title = intent.getStringExtra(CosmicEventNotifier.EXTRA_TITLE)
            ?: "Planetary Transit Alert"
        val body = intent.getStringExtra(CosmicEventNotifier.EXTRA_BODY)
            ?: "A planet just entered a new sign. Open JyotishVeda to inspect its effect on your Lagna and Moon chart."
        val id = intent.getIntExtra(CosmicEventNotifier.EXTRA_NOTIFICATION_ID, 1001)
        val openTransit = intent.getBooleanExtra(CosmicEventNotifier.EXTRA_OPEN_TRANSIT, false)
        CosmicEventNotifier.sendCosmicAlert(context, title, body, id, openTransitChart = openTransit)
    }
}
