package com.freetime.app.servis

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.freetime.app.AnaAktivite
import com.freetime.app.R

object BildirimYardimcisi {

    private const val CHANNEL_ID = "freetime_local_alerts"
    private const val CHANNEL_NAME = "FreeTime Hatırlatıcıları"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Günlük limit ve acil durum süresi bildirimleri (%100 yerel)"
        }
        manager.createNotificationChannel(channel)
    }

    fun canPost(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    fun notify80PercentWarning(context: Context, appName: String, remainingMinutes: Int) {
        if (!canPost(context)) return
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_freetime)
            .setContentTitle("$appName limitine yaklaştın")
            .setContentText("Günlük limitinin dolmasına yaklaşık $remainingMinutes dk kaldı.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(appName.hashCode(), notification)
        }
    }

    fun notifyEmergencyExpiringSoon(context: Context, targetName: String) {
        if (!canPost(context)) return
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_freetime)
            .setContentTitle("Acil durum süresi bitiyor")
            .setContentText("$targetName için geçici izin 1 dakika içinde kapanacak.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(2001, notification)
        }
    }

    fun notifyEmergencyExpired(context: Context, targetName: String) {
        if (!canPost(context)) return
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_freetime)
            .setContentTitle("Acil durum süresi doldu")
            .setContentText("$targetName tekrar kilitlendi.")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(2002, notification)
        }
    }

    fun notifyEveningCheckIn(context: Context, pendingManualQuests: Int) {
        if (!canPost(context)) return
        ensureChannel(context)
        val openIntent = Intent(context, AnaAktivite::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            2100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = "Akşam 21:00 • Günün Verimliliği Hazır"
        val body = if (pendingManualQuests > 0) {
            "$pendingManualQuests bireysel görevin onay bekliyor. Bugün yaptın mı?"
        } else {
            "Günlük verimlilik puanın açıklandı, görmek için dokun."
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_freetime)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(2100, notification)
        }
    }

    fun notifyLaterBoxEveningReview(context: Context, todayCount: Int) {
        if (todayCount <= 0 || !canPost(context)) return
        ensureChannel(context)
        val openIntent = Intent(context, AnaAktivite::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_later_box", true)
        }
        val pi = PendingIntent.getActivity(
            context,
            2101,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Akşam 21:00 • Sonra Bak Mesajlarını Kontrol Et")
            .setContentText("Bugün park ettiğin $todayCount mesaj var. Hangisine hâlâ ihtiyacın var kontrol et!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(2101, notification)
        }
    }
}
