package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.astro.TransitGocharEngine
import com.example.astro.TransitIngressEvent
import java.util.Calendar

object CosmicEventNotifier {

    const val CHANNEL_ID = "jyotishveda_cosmic_events"
    const val TRANSIT_CHANNEL_ID = "jyotishveda_planetary_transits"
    const val EXTRA_TITLE = "cosmic_title"
    const val EXTRA_BODY = "cosmic_body"
    const val EXTRA_NOTIFICATION_ID = "cosmic_notification_id"
    const val EXTRA_OPEN_TRANSIT = "open_transit_chart"

    private const val PREFS_NAME = "jyotishveda_transit_prefs"
    private const val KEY_AUTO_TRANSIT = "auto_transit_enabled"
    private const val KEY_LAGNA_SIGN = "lagna_sign_index"
    private const val KEY_MOON_SIGN = "moon_sign_index"
    private const val KEY_SCHEDULED_IDS = "scheduled_transit_ids"
    private const val DAILY_REQUEST_CODE = 1008

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val name = context.getString(R.string.channel_cosmic_name)
            val desc = context.getString(R.string.channel_cosmic_desc)
            val channel = NotificationChannel(
                CHANNEL_ID,
                name,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = desc
                enableVibration(true)
            }
            val transitChannel = NotificationChannel(
                TRANSIT_CHANNEL_ID,
                "Planetary Transit Alerts (Gochar)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts whenever a planet enters a new zodiac sign relative to your Lagna and Moon sign."
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
            manager.createNotificationChannel(transitChannel)
        }
    }

    fun isAutoTransitAlertsEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_AUTO_TRANSIT, true)
    }

    fun saveTransitPrefs(
        context: Context,
        enabled: Boolean,
        lagnaSignIndex: Int,
        moonSignIndex: Int
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_AUTO_TRANSIT, enabled)
            .putInt(KEY_LAGNA_SIGN, lagnaSignIndex.coerceIn(0, 11))
            .putInt(KEY_MOON_SIGN, moonSignIndex.coerceIn(0, 11))
            .apply()
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun sendCosmicAlert(
        context: Context,
        title: String,
        body: String,
        notificationId: Int = (System.currentTimeMillis() and 0x7FFF).toInt(),
        openTransitChart: Boolean = false
    ): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) {
            Log.w("CosmicNotifier", "POST_NOTIFICATIONS permission not granted.")
            return false
        }
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TRANSIT, openTransitChart)
        }
        val pendingTap = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (openTransitChart) TRANSIT_CHANNEL_ID else CHANNEL_ID
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (openTransitChart) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingTap)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (e: SecurityException) {
            Log.e("CosmicNotifier", "SecurityException posting cosmic notification", e)
            false
        }
    }

    fun scheduleDailyTransitReminder(
        context: Context,
        zodiacSign: String,
        hourOfDay: Int,
        enabled: Boolean
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, CosmicEventReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, "$zodiacSign Daily Transit & Panchang")
            putExtra(
                EXTRA_BODY,
                "Open JyotishVeda to inspect today's Lagna & Moon Gochar chart, Tithi, and Rahu Kaal."
            )
            putExtra(EXTRA_NOTIFICATION_ID, DAILY_REQUEST_CODE)
            putExtra(EXTRA_OPEN_TRANSIT, true)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            DAILY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) {
            alarmManager.cancel(pending)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay.coerceIn(0, 23))
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        try {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pending
            )
        } catch (e: Exception) {
            Log.e("CosmicNotifier", "Failed to schedule daily alarm", e)
        }
    }

    fun scheduleEventAlert(
        context: Context,
        eventId: Int,
        triggerTimeMs: Long,
        title: String,
        body: String,
        openTransitChart: Boolean = false
    ) {
        if (triggerTimeMs <= System.currentTimeMillis()) return
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val requestCode = 2000 + eventId
        val intent = Intent(context, CosmicEventReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIFICATION_ID, requestCode)
            putExtra(EXTRA_OPEN_TRANSIT, openTransitChart)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTimeMs, pending)
        } catch (e: Exception) {
            Log.e("CosmicNotifier", "Failed to schedule cosmic event alert", e)
        }
    }

    fun scheduleTransitIngressAlert(context: Context, event: TransitIngressEvent) {
        val triggerMs = if (event.timestampMs > System.currentTimeMillis()) {
            event.timestampMs
        } else {
            System.currentTimeMillis() + 60_000L
        }
        scheduleEventAlert(
            context = context,
            eventId = 1000 + event.id,
            triggerTimeMs = triggerMs,
            title = event.headline,
            body = event.notificationBody,
            openTransitChart = true
        )
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ids = prefs.getStringSet(KEY_SCHEDULED_IDS, emptySet()).orEmpty().toMutableSet()
        ids.add((3000 + event.id).toString())
        prefs.edit().putStringSet(KEY_SCHEDULED_IDS, ids).apply()
    }

    /**
     * Schedules automatic local push alerts for every upcoming planetary sign transit
     * (Sun, Moon, Mars, Mercury, Jupiter, Venus, Saturn, Rahu, Ketu) based on saved Lagna & Moon sign.
     */
    fun syncAllUpcomingTransitAlerts(
        context: Context,
        lagnaSignIndex: Int,
        moonSignIndex: Int,
        enabled: Boolean
    ): Int {
        ensureChannel(context)
        saveTransitPrefs(context, enabled, lagnaSignIndex, moonSignIndex)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return 0
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Cancel previously scheduled transit ingress alarms first
        val oldIds = prefs.getStringSet(KEY_SCHEDULED_IDS, emptySet()).orEmpty()
        for (idStr in oldIds) {
            val req = idStr.toIntOrNull() ?: continue
            val cancelIntent = Intent(context, CosmicEventReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                req,
                cancelIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pending)
        }

        if (!enabled) {
            prefs.edit().remove(KEY_SCHEDULED_IDS).apply()
            return 0
        }

        val upcoming = TransitGocharEngine.computeUpcomingIngresses(lagnaSignIndex, moonSignIndex)
        val newIds = mutableSetOf<String>()
        var scheduledCount = 0
        for (ev in upcoming) {
            if (ev.timestampMs <= System.currentTimeMillis()) continue
            val reqCode = 3000 + ev.id
            val intent = Intent(context, CosmicEventReceiver::class.java).apply {
                putExtra(EXTRA_TITLE, ev.headline)
                putExtra(EXTRA_BODY, ev.notificationBody)
                putExtra(EXTRA_NOTIFICATION_ID, reqCode)
                putExtra(EXTRA_OPEN_TRANSIT, true)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                alarmManager.set(AlarmManager.RTC_WAKEUP, ev.timestampMs, pending)
                newIds.add(reqCode.toString())
                scheduledCount++
            } catch (e: Exception) {
                Log.e("CosmicNotifier", "Failed to schedule transit ingress ${ev.headline}", e)
            }
        }
        prefs.edit().putStringSet(KEY_SCHEDULED_IDS, newIds).apply()
        return scheduledCount
    }

    /** Re-registers all upcoming transit alerts after device reboot (BOOT_COMPLETED). */
    fun rescheduleSavedTransitAlertsOnBoot(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_AUTO_TRANSIT, false)) return
        val lagna = prefs.getInt(KEY_LAGNA_SIGN, 0)
        val moon = prefs.getInt(KEY_MOON_SIGN, 0)
        syncAllUpcomingTransitAlerts(context, lagna, moon, enabled = true)
    }
}
