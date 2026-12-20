package com.freetime.app.servis

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.freetime.app.veri.VeriDeposu
import com.freetime.app.veri.KuralDegerlendirici
import com.freetime.app.arayuz.engel.EngelEkraniAktivitesi
import java.lang.ref.WeakReference

class GizliSekmeBildirimDinleyici : NotificationListenerService() {

    private var lastHandledMs: Long = 0L

    override fun onListenerConnected() {
        super.onListenerConnected()
        activeInstance = WeakReference(this)
    }

    override fun onListenerDisconnected() {
        activeInstance = null
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        activeInstance = null
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (!isChromeIncognitoNotification(sbn)) return

        latestCloseIntent = sbn.notification?.contentIntent
            ?: sbn.notification?.actions?.firstOrNull()?.actionIntent

        val repo = VeriDeposu.getInstance(this)
        if (!repo.currentState.settings.incognitoBlockEnabled) return

        // Layer 1: Fire Chrome's own close-all-incognito PendingIntent immediately
        triggerPendingIntent(sbn)

        val now = System.currentTimeMillis()
        if (now - lastHandledMs < 2_500L) return
        lastHandledMs = now

        val decision = KuralDegerlendirici.evaluate(
            input = KuralDegerlendirici.ContextInput(
                packageName = sbn.packageName,
                isIncognito = true,
                nowMillis = now
            ),
            state = repo.currentState
        ) ?: return

        if (ErisilebilirlikServisi.activeBlockTargetKey == decision.targetKey) return
        EngelEkraniAktivitesi.launch(this, decision)
    }

    companion object {
        private val chromePackages = setOf(
            "com.android.chrome",
            "com.chrome.beta",
            "com.chrome.dev",
            "com.chrome.canary"
        )

        @Volatile
        private var activeInstance: WeakReference<GizliSekmeBildirimDinleyici>? = null

        @Volatile
        private var latestCloseIntent: PendingIntent? = null

        private fun isChromeIncognitoNotification(sbn: StatusBarNotification): Boolean {
            if (sbn.packageName !in chromePackages) return false
            val notification = sbn.notification ?: return false

            val channelId = notification.channelId?.lowercase().orEmpty()
            if (channelId.contains("incognito")) return true

            val extras = notification.extras ?: return false
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.lowercase().orEmpty()
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.lowercase().orEmpty()
            val combined = "$title $text"
            val isOngoing = sbn.isOngoing || (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0

            return isOngoing && (
                combined.contains("gizli sekme") ||
                    combined.contains("tüm gizli") ||
                    combined.contains("incognito tab") ||
                    combined.contains("close all incognito")
                )
        }

        private fun sendSafe(pi: PendingIntent): Boolean {
            return runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    val opts = ActivityOptions.makeBasic()
                        .setPendingIntentBackgroundActivityStartMode(
                            ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                        )
                        .toBundle()
                    pi.send(null, 0, null, null, null, null, opts)
                } else {
                    pi.send()
                }
                true
            }.getOrDefault(false)
        }

        private fun triggerPendingIntent(sbn: StatusBarNotification): Boolean {
            val notif = sbn.notification ?: return false
            notif.contentIntent?.let { if (sendSafe(it)) return true }
            notif.actions?.forEach { action ->
                action.actionIntent?.let { if (sendSafe(it)) return true }
            }
            return false
        }

        fun closeAllChromeIncognitoTabs(): Boolean {
            var closed = false
            val listener = activeInstance?.get()
            if (listener != null) {
                runCatching {
                    val active = listener.activeNotifications ?: emptyArray()
                    for (sbn in active) {
                        if (isChromeIncognitoNotification(sbn)) {
                            if (triggerPendingIntent(sbn)) {
                                closed = true
                            }
                        }
                    }
                }
            }
            if (!closed) {
                latestCloseIntent?.let { pi ->
                    if (sendSafe(pi)) closed = true
                }
            }
            return closed
        }
    }
}
