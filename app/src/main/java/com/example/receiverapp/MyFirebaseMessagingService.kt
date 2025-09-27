//package com.example.receiverapp
//
//// MyFirebaseMessagingService.kt
//import android.app.NotificationChannel
//import android.app.NotificationManager
//import android.app.PendingIntent
//import android.content.BroadcastReceiver
//import android.content.Context
//import android.content.Intent
//import android.media.AudioAttributes
//import android.media.RingtoneManager
//import android.os.Build
//import android.util.Log
//import androidx.core.app.NotificationCompat
//import com.google.firebase.firestore.FirebaseFirestore
//import com.google.firebase.messaging.FirebaseMessagingService
//import com.google.firebase.messaging.RemoteMessage
//
//class MyFirebaseMessagingService : FirebaseMessagingService() {
//
//    override fun onMessageReceived(remoteMessage: RemoteMessage) {
//        super.onMessageReceived(remoteMessage)
//
//        Log.d("FCM", "Message received: ${remoteMessage.data}")
//
//        if (remoteMessage.data.isNotEmpty()) {
//            val messageType = remoteMessage.data["type"]
//
//            when (messageType) {
//                "incoming_call" -> {
//                    val callId = remoteMessage.data["callId"]
//                    val prisonerName = remoteMessage.data["prisonerName"]
//
//                    if (callId != null && prisonerName != null) {
//                        showIncomingCallNotification(callId, prisonerName) } }
//                "call_ended" -> {
//                    dismissCallNotification() } } } }
//
//    override fun onNewToken(token: String) {
//        Log.d("FCM", "New FCM token: $token")
//        saveTokenToPreferences(token)
//    }
//
//    private fun saveTokenToPreferences(token: String) {
//        val sharedPrefs = getSharedPreferences("receiver_prefs", Context.MODE_PRIVATE)
//        sharedPrefs.edit().putString("fcm_token", token).apply()
//        val phoneNumber = sharedPrefs.getString("phone_number", "")
//        if (!phoneNumber.isNullOrEmpty()) {
//            updateFCMTokenInFirestore(phoneNumber, token) } }
//    private fun updateFCMTokenInFirestore(phoneNumber: String, token: String) {
//        com.google.firebase.firestore.FirebaseFirestore.getInstance()
//            .collection("receivers")
//            .whereEqualTo("phoneNumber", phoneNumber)
//            .get()
//            .addOnSuccessListener { documents ->
//                if (!documents.isEmpty) {
//                    val doc = documents.first()
//                    doc.reference.update("fcmToken", token)
//                        .addOnSuccessListener {
//                            Log.d("FCM", "FCM token updated in Firestore")
//                        }
//                        .addOnFailureListener { e ->
//                            Log.e("FCM", "Failed to update FCM token: ${e.message}") } } } }
//    private fun showIncomingCallNotification(callId: String, prisonerName: String) {
//        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            val channel = NotificationChannel(
//                "incoming_call_channel",
//                "Incoming Video Calls",
//                NotificationManager.IMPORTANCE_HIGH
//            ).apply {
//                description = "Notifications for incoming video calls"
//                setSound(
//                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE),
//                    AudioAttributes.Builder()
//                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
//                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
//                        .build()
//                )
//                enableVibration(true)
//                vibrationPattern = longArrayOf(0, 1000, 500, 1000, 500, 1000)
//                enableLights(true)
//            }
//            notificationManager.createNotificationChannel(channel)
//        }
//        val intent = Intent(this, MainActivity::class.java).apply {
//            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
//            putExtra("callId", callId)
//            putExtra("prisonerName", prisonerName)
//            putExtra("autoAnswer", false)
//        }
//
//        val pendingIntent = PendingIntent.getActivity(
//            this,
//            0,
//            intent,
//            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//        )
//        val answerIntent = Intent(this, CallActionReceiver::class.java).apply {
//            action = "ANSWER_CALL"
//            putExtra("callId", callId)
//            putExtra("prisonerName", prisonerName)
//        }
//        val answerPendingIntent = PendingIntent.getBroadcast(
//            this,
//            1,
//            answerIntent,
//            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//        )
//        val rejectIntent = Intent(this, CallActionReceiver::class.java).apply {
//            action = "REJECT_CALL"
//            putExtra("callId", callId)
//        }
//        val rejectPendingIntent = PendingIntent.getBroadcast(
//            this,
//            2,
//            rejectIntent,
//            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//        )
//
//        val notification = NotificationCompat.Builder(this, "incoming_call_channel")
//            .setContentTitle("Incoming Video Call")
//            .setContentText("Call from $prisonerName")
//            .setSmallIcon(android.R.drawable.ic_menu_call)
//            .setPriority(NotificationCompat.PRIORITY_HIGH)
//            .setCategory(NotificationCompat.CATEGORY_CALL)
//            .setFullScreenIntent(pendingIntent, true) // This shows the notification even when screen is locked
//            .setAutoCancel(false)
//            .setOngoing(true)
//            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE))
//            .setVibrate(longArrayOf(0, 1000, 500, 1000, 500, 1000))
//            .addAction(
//                android.R.drawable.ic_menu_call,
//                "Answer",
//                answerPendingIntent
//            )
//            .addAction(
//                android.R.drawable.ic_menu_close_clear_cancel,
//                "Reject",
//                rejectPendingIntent
//            )
//            .build()
//
//        notificationManager.notify(CALL_NOTIFICATION_ID, notification)
//    }
//
//    private fun dismissCallNotification() {
//        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//        notificationManager.cancel(CALL_NOTIFICATION_ID) }
//    companion object {
//        private const val CALL_NOTIFICATION_ID = 1001 } }
//class CallActionReceiver : BroadcastReceiver() {
//
//    override fun onReceive(context: Context, intent: Intent) {
//        val action = intent.action
//        val callId = intent.getStringExtra("callId")
//        val prisonerName = intent.getStringExtra("prisonerName")
//
//        Log.d("CallAction", "Received action: $action for callId: $callId")
//
//        when (action) {
//            "ANSWER_CALL" -> {
//                if (callId != null && prisonerName != null) {
//                    answerCall(context, callId, prisonerName) } }
//            "REJECT_CALL" -> {
//                if (callId != null) {
//                    rejectCall(context, callId) } } }
//        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//        notificationManager.cancel(1001) }
//    private fun answerCall(context: Context, callId: String, prisonerName: String) {
//        val intent = Intent(context, MainActivity::class.java).apply {
//            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
//            putExtra("callId", callId)
//            putExtra("prisonerName", prisonerName)
//            putExtra("autoAnswer", true) }
//        context.startActivity(intent) }
//
//    private fun rejectCall(context: Context, callId: String) {
//        FirebaseFirestore.getInstance()
//            .collection("calls")
//            .document(callId)
//            .update("status", "rejected")
//            .addOnSuccessListener {
//                Log.d("CallAction", "Call rejected successfully")
//            }
//            .addOnFailureListener { e ->
//                Log.e("CallAction", "Failed to reject call: ${e.message}") } } }