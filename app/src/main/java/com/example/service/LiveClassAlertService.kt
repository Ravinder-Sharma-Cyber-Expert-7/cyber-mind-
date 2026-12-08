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
import com.example.data.PrefsStore
import com.example.utils.CyberUtils
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class LiveClassAlertService : Service() {

    private var liveListener: ListenerRegistration? = null
    private var announcementListener: ListenerRegistration? = null
    private var youtubeListener: ListenerRegistration? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundSafe()
        attachCloudListeners()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForegroundSafe()
        if (liveListener == null || announcementListener == null || youtubeListener == null) {
            attachCloudListeners()
        }
        return START_STICKY
    }

    private fun startForegroundSafe() {
        try {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_GUARD_ID,
                    "Cyber Mind Live Alerts",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Keeps incoming Live Class calls, broadcasts, and Admin updates active"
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
                .setContentTitle("Cyber Mind Live Guard Active")
                .setContentText("Instant alerts enabled for Live Classes, Videos & Updates")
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

    private fun attachCloudListeners() {
        if (!PrefsStore.hasActiveStudentSession(applicationContext)) {
            stopSelf()
            return
        }
        try {
            val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val dbId = applicationContext.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(dbId)

            // 1. Live Class Call + Global Broadcasts
            if (liveListener == null) {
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
                        val broadcastText = snap.getString("broadcastText").orEmpty()
                        val title = snap.getString("title").orEmpty().ifBlank { "Cyber Mind Live Masterclass" }
                        val hostName = snap.getString("hostName").orEmpty().ifBlank { "Ravinder Shrma" }

                        if (liveActive && sessionId.isNotBlank()) {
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

                        if (broadcastId.isNotBlank() &&
                            !broadcastId.startsWith("ring_") &&
                            broadcastText.isNotBlank()
                        ) {
                            val lastBroadcast = prefs.getString(KEY_LAST_BROADCAST, "").orEmpty()
                            if (lastBroadcast.isEmpty()) {
                                // Seed initial existing broadcast on first connect to avoid re-notifying old history
                                prefs.edit().putString(KEY_LAST_BROADCAST, broadcastId).apply()
                            } else if (broadcastId != lastBroadcast) {
                                prefs.edit().putString(KEY_LAST_BROADCAST, broadcastId).apply()
                                CyberUtils.showHighPriorityNotification(
                                    context = applicationContext,
                                    notificationId = 9002,
                                    title = "Cyber Mind Admin Broadcast",
                                    body = broadcastText,
                                    isLiveClassCall = false
                                )
                            }
                        }
                    }
            }

            // 2. Admin Announcements & New Batch Updates
            if (announcementListener == null) {
                announcementListener = db.collection("announcements")
                    .whereEqualTo("active", true)
                    .addSnapshotListener { snap, error ->
                        if (error != null || snap == null) return@addSnapshotListener
                        val newest = snap.documents
                            .maxByOrNull { it.getTimestamp("createdAt")?.seconds ?: 0L }
                            ?: return@addSnapshotListener
                        val newestId = newest.id
                        val lastAnnId = prefs.getString(KEY_LAST_ANNOUNCEMENT, "").orEmpty()
                        if (lastAnnId.isEmpty()) {
                            prefs.edit().putString(KEY_LAST_ANNOUNCEMENT, newestId).apply()
                        } else if (newestId != lastAnnId) {
                            prefs.edit().putString(KEY_LAST_ANNOUNCEMENT, newestId).apply()
                            val annTitle = newest.getString("title").orEmpty().ifBlank { "New Academy Update" }
                            val annMsg = newest.getString("message").orEmpty().ifBlank { "Open Cyber Mind to view the latest update." }
                            val annTag = newest.getString("tag").orEmpty().ifBlank { "UPDATE" }
                            CyberUtils.showHighPriorityNotification(
                                context = applicationContext,
                                notificationId = 9003,
                                title = "Cyber Mind [$annTag]: $annTitle",
                                body = annMsg,
                                isLiveClassCall = false
                            )
                        }
                    }
            }

            // 3. Founder YouTube Video Library Updates
            if (youtubeListener == null) {
                youtubeListener = db.collection("youtube_videos")
                    .whereEqualTo("active", true)
                    .addSnapshotListener { snap, error ->
                        if (error != null || snap == null) return@addSnapshotListener
                        val newest = snap.documents
                            .maxByOrNull { it.getTimestamp("createdAt")?.seconds ?: 0L }
                            ?: return@addSnapshotListener
                        val newestId = newest.id
                        val lastVideoId = prefs.getString(KEY_LAST_YOUTUBE, "").orEmpty()
                        if (lastVideoId.isEmpty()) {
                            prefs.edit().putString(KEY_LAST_YOUTUBE, newestId).apply()
                        } else if (newestId != lastVideoId) {
                            prefs.edit().putString(KEY_LAST_YOUTUBE, newestId).apply()
                            val vidTitle = newest.getString("title").orEmpty().ifBlank { "New Study Video" }
                            val vidCategory = newest.getString("category").orEmpty().ifBlank { "Video Lesson" }
                            CyberUtils.showHighPriorityNotification(
                                context = applicationContext,
                                notificationId = 9004,
                                title = "New Video ($vidCategory): $vidTitle",
                                body = "Ravinder Sir posted a new YouTube lesson. Tap to watch inside Cyber Mind!",
                                isLiveClassCall = false
                            )
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed attaching cloud alert listeners", e)
        }
    }

    override fun onDestroy() {
        liveListener?.remove()
        liveListener = null
        announcementListener?.remove()
        announcementListener = null
        youtubeListener?.remove()
        youtubeListener = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "LiveClassAlertService"
        private const val PREFS_NAME = "cm_live_call_guard_prefs"
        private const val KEY_LAST_RING = "last_alerted_ring_key"
        private const val KEY_LAST_BROADCAST = "last_alerted_broadcast_id"
        private const val KEY_LAST_ANNOUNCEMENT = "last_alerted_announcement_id"
        private const val KEY_LAST_YOUTUBE = "last_alerted_youtube_id"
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
