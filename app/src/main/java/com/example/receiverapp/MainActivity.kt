package com.example.receiverapp

import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener }
            val token = task.result
            Log.d("FCM", "FCM Token: $token")
            saveFCMToken(token) }
        setContent {
            MaterialTheme {
                ReceiverApp(activity = this) } } }
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    private fun saveFCMToken(token: String) {
        val sharedPrefs = getSharedPreferences("receiver_prefs", Context.MODE_PRIVATE)
        sharedPrefs.edit().putString("fcm_token", token).apply()
        val phoneNumber = sharedPrefs.getString("phone_number", "")
        if (!phoneNumber.isNullOrEmpty()) {
            updateFCMTokenInFirestore(phoneNumber, token) } }
    private fun updateFCMTokenInFirestore(phoneNumber: String, token: String) {
        FirebaseFirestore.getInstance()
            .collection("receivers")
            .whereEqualTo("phoneNumber", phoneNumber)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val doc = documents.first()
                    doc.reference.update("fcmToken", token)
                        .addOnSuccessListener {
                            Log.d("FCM", "FCM token updated in Firestore")
                        }
                        .addOnFailureListener { e ->
                            Log.e("FCM", "Failed to update FCM token: ${e.message}") } } } }
    fun showCallNotification(callData: CallData) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "call_channel",
                "Incoming Calls",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE), null)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, "call_channel")
            .setContentTitle("Incoming Call")
            .setContentText("Call from ${callData.prisonerName}")
            .setSmallIcon(android.R.drawable.ic_menu_call)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE))
            .build()
        notificationManager.notify(1, notification) } }
@Composable
fun ReceiverApp(activity: MainActivity) {
    val context = LocalContext.current
    val sharedPrefs = remember {
        context.getSharedPreferences("receiver_prefs", Context.MODE_PRIVATE)
    }
    var isLoggedIn by remember {
        mutableStateOf(sharedPrefs.getBoolean("is_logged_in", false))
    }
    var receiverData by remember {
        mutableStateOf(loadReceiverData(sharedPrefs))
    }
    var incomingCall by remember { mutableStateOf<CallData?>(null) }
    var isInCall by remember { mutableStateOf(false) }
    var currentCallId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val intent = (context as? Activity)?.intent
        val callId = intent?.getStringExtra("callId")
        val prisonerName = intent?.getStringExtra("prisonerName")
        val autoAnswer = intent?.getBooleanExtra("autoAnswer", false) ?: false

        if (!callId.isNullOrEmpty() && !prisonerName.isNullOrEmpty()) {
            val callData = CallData(id = callId, prisonerName = prisonerName)

            if (autoAnswer) {
                // Automatically answer the call
                isInCall = true
                currentCallId = callId
                incomingCall = null
            } else {
                incomingCall = callData } } }
    LaunchedEffect(receiverData?.phoneNumber) {
        receiverData?.phoneNumber?.let { phoneNumber ->
            val fcmToken = sharedPrefs.getString("fcm_token", "")
            if (!fcmToken.isNullOrEmpty()) {
                updateFCMTokenInFirestore(phoneNumber, fcmToken) } } }
    LaunchedEffect(receiverData?.phoneNumber, isInCall) {
        if (isInCall) return@LaunchedEffect

        receiverData?.phoneNumber?.let { phone ->
            Log.d("ReceiverApp", "Setting up call listener for: $phone")
            FirebaseFirestore.getInstance()
                .collection("calls")
                .whereEqualTo("receiverPhone", phone)
                .whereEqualTo("status", "calling")  // Only listen for "calling" status
                .addSnapshotListener { snapshots, error ->
                    if (error != null) {
                        Log.e("ReceiverApp", "Listen failed", error)
                        return@addSnapshotListener
                    }

                    val newCall = snapshots?.documents?.firstOrNull { doc ->
                        val callId = doc.id
                        // Avoid duplicate processing
                        incomingCall?.id != callId
                    }

                    newCall?.let { doc ->
                        Log.d("ReceiverApp", "New incoming call: ${doc.id}")
                        val callData = CallData(
                            id = doc.id,
                            prisonerName = receiverData?.prisonerName ?: "Unknown"
                        )
                        incomingCall = callData
                        activity.showCallNotification(callData)
                    } ?: run {
                        if (incomingCall != null && !isInCall) {
                            Log.d("ReceiverApp", "Clearing stale incoming call")
                            incomingCall = null
                        }
                    }
                }
        }
    }
    when {
        isInCall && currentCallId != null -> {
            VideoCallScreen(
                callId = currentCallId!!,
                prisonerName = receiverData?.prisonerName ?: "Unknown",
                onEndCall = {
                    isInCall = false
                    currentCallId = null
                    incomingCall = null
                    receiverData = receiverData?.copy() }) }
        incomingCall != null -> {
            IncomingCallScreen(
                callData = incomingCall!!,
                onAnswer = {
                    isInCall = true
                    currentCallId = incomingCall!!.id
                    incomingCall = null
                },
                onReject = {
                    FirebaseFirestore.getInstance()
                        .collection("calls")
                        .document(incomingCall!!.id)
                        .update("status", "rejected")
                    incomingCall = null
                })
        }
        isLoggedIn && receiverData != null -> {
            ReceiverHomeScreen(receiverData!!) {
                clearReceiverData(sharedPrefs)
                isLoggedIn = false
                receiverData = null
            }
        }
        else -> {
            ReceiverLoginScreen { data ->
                saveReceiverData(sharedPrefs, data)
                isLoggedIn = true
                receiverData = data
                val fcmToken = sharedPrefs.getString("fcm_token", "")
                if (!fcmToken.isNullOrEmpty()) {
                    updateFCMTokenInFirestore(data.phoneNumber, fcmToken) } } } } }
private fun updateFCMTokenInFirestore(phoneNumber: String, token: String) {
    FirebaseFirestore.getInstance()
        .collection("receivers")
        .whereEqualTo("phoneNumber", phoneNumber)
        .get()
        .addOnSuccessListener { documents ->
            if (!documents.isEmpty) {
                val doc = documents.first()
                doc.reference.update("fcmToken", token)
                    .addOnSuccessListener {
                        Log.d("FCM", "FCM token updated for $phoneNumber")
                    }
                    .addOnFailureListener { e ->
                        Log.e("FCM", "Failed to update FCM token: ${e.message}") } } } }
private fun saveReceiverData(sharedPrefs: SharedPreferences, receiverInfo: ReceiverInfo) {
    sharedPrefs.edit().apply {
        putBoolean("is_logged_in", true)
        putString("prisoner_name", receiverInfo.prisonerName)
        putString("prisoner_card_number", receiverInfo.prisonerCardNumber)
        putString("receiver_name", receiverInfo.receiverName)
        putString("phone_number", receiverInfo.phoneNumber)
        apply() } }
private fun loadReceiverData(sharedPrefs: SharedPreferences): ReceiverInfo? {
    return if (sharedPrefs.getBoolean("is_logged_in", false)) {
        ReceiverInfo(
            prisonerName = sharedPrefs.getString("prisoner_name", "") ?: "",
            prisonerCardNumber = sharedPrefs.getString("prisoner_card_number", "") ?: "",
            receiverName = sharedPrefs.getString("receiver_name", "") ?: "",
            phoneNumber = sharedPrefs.getString("phone_number", "") ?: ""
        )
    } else {
        null } }
private fun clearReceiverData(sharedPrefs: SharedPreferences) {
    sharedPrefs.edit().clear().apply()
}
@Composable
fun ReceiverLoginScreen(onLogin: (ReceiverInfo) -> Unit) {
    var cardNumber by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val db = FirebaseFirestore.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Receiver Login", style = MaterialTheme.typography.headlineMedium)
        Text("Family Member Portal", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = cardNumber,
            onValueChange = { cardNumber = it },
            label = { Text("Prisoner Card Number") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            enabled = !isLoading
        )

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Your Phone Number") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            enabled = !isLoading
        )

        Button(
            onClick = {
                isLoading = true
                message = ""
                db.collection("receivers")
                    .whereEqualTo("prisonerCardNumber", cardNumber)
                    .whereEqualTo("phoneNumber", phoneNumber)
                    .get()
                    .addOnSuccessListener { documents ->
                        isLoading = false
                        if (!documents.isEmpty) {
                            val doc = documents.first()
                            val receiverInfo = ReceiverInfo(
                                prisonerName = doc.getString("prisonerName") ?: "",
                                prisonerCardNumber = doc.getString("prisonerCardNumber") ?: "",
                                receiverName = doc.getString("receiverName") ?: "",
                                phoneNumber = doc.getString("phoneNumber") ?: ""
                            )
                            onLogin(receiverInfo)
                        } else {
                            message = "Invalid credentials"
                        }
                    }
                    .addOnFailureListener { e ->
                        isLoading = false
                        message = "Login failed: ${e.message}"
                    }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            enabled = !isLoading && cardNumber.isNotEmpty() && phoneNumber.isNotEmpty()
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
            } else {
                Text("Login") } }
        if (message.isNotEmpty()) {
            Text(message, color = MaterialTheme.colorScheme.error) } } }
@Composable
fun ReceiverHomeScreen(receiverInfo: ReceiverInfo, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Welcome, ${receiverInfo.receiverName}",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Connected to Prisoner", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Prisoner: ${receiverInfo.prisonerName}")
                Text("Card: ${receiverInfo.prisonerCardNumber}")
                Text("Your Phone: ${receiverInfo.phoneNumber}")
                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Status: Ready to Receive Call")
                        Text("Waiting for incoming calls...") } } } }
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Logout") } } }
@Composable
fun IncomingCallScreen(
    callData: CallData,
    onAnswer: () -> Unit,
    onReject: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Incoming Call", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Text("From: ${callData.prisonerName}", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(64.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(64.dp)) {
            Button(
                onClick = onReject,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error)) {
                Text("Reject") }
            Button(
                onClick = onAnswer,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary)) {
                Text("Answer") } } } }
data class ReceiverInfo(
    val prisonerName: String,
    val prisonerCardNumber: String,
    val receiverName: String,
    val phoneNumber: String
)

data class CallData(
    val id: String,
    val prisonerName: String
)