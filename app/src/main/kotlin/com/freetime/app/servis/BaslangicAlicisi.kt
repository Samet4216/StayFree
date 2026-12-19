package com.freetime.app.servis

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.freetime.app.veri.VeriDeposu

class BaslangicAlicisi : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            VeriDeposu.getInstance(context)
            BildirimYardimcisi.ensureChannel(context)
        }
    }
}
