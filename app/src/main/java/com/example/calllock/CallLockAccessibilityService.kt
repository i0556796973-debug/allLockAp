package com.example.calllock

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.telephony.TelephonyManager
import android.view.accessibility.AccessibilityEvent

/**
 * שירות נגישות שתפקידו:
 * 1. להאזין למצב השיחות בטלפון (דרך שידור המערכת PHONE_STATE).
 * 2. ברגע שמתחילה שיחה פעילה (OFFHOOK) - בין אם יצאה ונענתה,
 *    ובין אם נכנסה ונענתה - לנעול את המסך אוטומטית.
 *    זה מונע נגיעות שוגות במסך כשהחיישן לא מזהה שהטלפון צמוד לאוזן.
 * 3. לאפשר נעילה ידנית דרך כפתור באפליקציה.
 */
class CallLockAccessibilityService : AccessibilityService() {

    companion object {
        var instance: CallLockAccessibilityService? = null
    }

    private val phoneStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val state = intent?.getStringExtra(TelephonyManager.EXTRA_STATE)
            if (state == TelephonyManager.EXTRA_STATE_OFFHOOK) {
                // שיחה הפכה לפעילה (נענתה) -> נועלים את המסך
                lockScreenNow()
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        val filter = IntentFilter("android.intent.action.PHONE_STATE")
        registerReceiver(phoneStateReceiver, filter)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        try {
            unregisterReceiver(phoneStateReceiver)
        } catch (_: Exception) {
        }
        instance = null
        return super.onUnbind(intent)
    }

    fun lockScreenNow() {
        performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // לא נדרש לוגיקה כאן - כל העבודה נעשית דרך ה-BroadcastReceiver
    }

    override fun onInterrupt() {
        // לא נדרש
    }
}
