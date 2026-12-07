package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.utils.CyberUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class LiveClassAlertService : Service() {

    private var liveListener: ListenerRegistration? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundSafe()
        attachLiveListener()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForegroundSafe()
        if (liveListener == null) {
            attachLiveListener()
        }
        return START_STICKY
    }

    private fun startForegroundSafe() {
        try {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_GUARD_ID,
                    "Cyber Mind Live Call Listener",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Keeps incoming Live Class call alerts active in the background"
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
            val openAppIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val pendingIntent = PendingIntent.getActivity(this, 1001, openAppIntent, pendingFlags)
            val notification: Notification = NotificationCompat.Builder(this, CHANNEL_GUARD_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Cyber Mind Live Call Guard Active")
                .setContentText("Ready to ring immediately when Mentor starts a Live Class")
                .setOngoing(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setContentIntent(pendingIntent)
                .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIF_GUARD_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(NOTIF_GUARD_ID, notification)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unable to start foreground service", e)
            stopSelf()
        }
    }

    private fun attachLiveListener() {
        val currentUser = Firebase.auth.currentUser
        if (currentUser == null) {
            stopSelf()
            return
        }
        try {
            val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val dbId = applicationContext.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(dbId)
            liveListener = db.collection("live_state").document("current")
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        Log.w(TAG, "Live listener error", error)
                        return@addSnapshotListener
                    }
                    if (snap == null || !snap.exists()) return@addSnapshotListener
                    val liveActive = snap.getBoolean("liveActive") == true
                    val sessionId = snap.getString("sessionId").orEmpty()
                    val broadcastId = snap.getString("broadcastId").orEmpty()
                    val title = snap.getString("title").orEmpty().ifBlank { "Cyber Mind Live Masterclass" }
                    val hostName = snap.getString("hostName").orEmpty().ifBlank { "Ravinder Shrma" }

                    if (liveActive && sessionId.isNotBlank()) {
                        // Ring key includes broadcastId when it's a ring trigger so "Re-Ring All Students"
                        // reliably alerts every connected student phone again on demand!
                        val ringToken = if (broadcastId.startsWith("ring_")) broadcastId else "init"
                        val ringKey = "$sessionId|$ringToken"
                        val lastSaved = prefs.getString(KEY_LAST_RING, "").orEmpty()
                        if (ringKey != lastSaved) {
                            prefs.edit().putString(KEY_LAST_RING, ringKey).apply()
                            CyberUtils.showHighPriorityNotification(
                                context = applicationContext,
                                notificationId = 9001,
                                title = "INCOMING LIVE CLASS: $title",
                                body = "$hostName is calling all students! Tap now to join Live Class.",
                                isLiveClassCall = true
                            )
                        }
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Failed attaching live listener", e)
        }
    }

    override fun onDestroy() {
        liveListener?.remove()
        liveListener = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "LiveClassAlertService"
        private const val PREFS_NAME = "cm_live_call_guard_prefs"
        private const val KEY_LAST_RING = "last_alerted_ring_key"
        private const val CHANNEL_GUARD_ID = "cyber_mind_bg_live_guard"
        private const val NOTIF_GUARD_ID = 7701
        private const val ACTION_STOP = "com.example.service.ACTION_STOP_LIVE_GUARD"

        fun start(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val notifGranted = ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                if (!notifGranted) {
                    Log.d(TAG, "Skipping LiveClassAlertService start: POST_NOTIFICATIONS not granted.")
                    return
                }
            }
            try {
                val intent = Intent(context, LiveClassAlertService::class.java)
                ContextCompat.startForegroundService(context, intent)
            } catch (e: Exception) {
                Log.w(TAG, "Could not start background LiveClassAlertService", e)
            }
        }

        fun stop(context: Context) {
            try {
                val intent = Intent(context, LiveClassAlertService::class.java).apply {
                    action = ACTION_STOP
                }
                context.stopService(intent)
            } catch (e: Exception) {
                Log.w(TAG, "Could not stop LiveClassAlertService", e)
            }
        }
    }
}
