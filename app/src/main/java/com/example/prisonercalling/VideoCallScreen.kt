package com.example.prisonercalling

import android.Manifest
import android.content.Context
import android.media.AudioManager
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.webrtc.SurfaceViewRenderer
import java.io.ByteArrayInputStream
import java.net.HttpURLConnection
import java.net.URL
class FCMSender {
    companion object {
        private const val FCM_URL =
            "https://fcm.googleapis.com/v1/projects/prisoner-calling-system/messages:send"
        private const val SERVICE_ACCOUNT_JSON = """
//        {
//          "type": "service_account",
//          "project_id": "prisoner-calling-system",
//          "private_key_id": "20438166aa623c561e9fccbc769a14ec648ce998",
//          "private_key": "-----BEGIN PRIVATE KEY-----\nMIIEvwIBADANBgkqhkiG9w0BAQEFAASCBKkwggSlAgEAAoIBAQDmBMc+NCqhlRMZ\n5I8W0Q+slF5EyiJELK+czLTjS04hIrXezJ7zdonyey/Gq0ZHIkLoMpUBXuxAH5dp\nyFhCXdDGHlV1mWRShGMv4MZ2qBD5wink8hTC1W/jZFxOyxLLFeVPeYxYdYHnSSs8\nRGYRHXcAbuxwN12w2Iu92KiTwCbQ+FvL8fb88moM94VZQ6/XLSfo8lIksSTaGhc8\neyZLTcLxUnvN8PPfREiikA1tAiyrNkjHF0GAcNuat9S6JcGfRSC2oduWWUj5n3Xi\nedvUiki4PnoYRUlJvJmO+B3WVE6dSw7o7K/cc/FIxRlBHq8wvc/lMclc956zzfD1\nOdntJ0bjAgMBAAECggEAbB+J4vEVqw/Ow0ifhGuwkQDLUU2tDtvsjunhC8kNyGCv\nGjSYcTxi+uMyIZLIPc7aoZiJV3Qd3MSc4aJF7qh353FB3b5FnM5Ta6Ge2Q8Gr8i3\n9cFfxfgbmMnH5FfsFR/NQ28Q7FIMRsKrurAyRFBT7JW3ucYk2ejow0xxbcaQ2IBK\nScGcLrpIYLYhBd0u7Bj/69NJUoqjuix0j06+j0YwomCIQb0irkCyeaXrMnHXUR6c\n1wlvuKQMzNONKjjYQPEZLswdfgiKTQyY9cgbnKky6x+f07OXsX8tIRaLFtkgt9CF\nBLcPqX8wHqlFQS1E1NlCi+eSoMCo5vHraz+ZNZ1LaQKBgQD2Fk+/TaTEXf5DMWsJ\nfHvUvaqL9o3rrzjmx8Fd6OvDM2h2zAr2kdE+p4L443sHq93zcXw09skSsGPH0GRg\nYXzTFknJwlIMf5HrlC+Nu6KrAamVxKnAaQbdUsMCjRO+cHWBniGnFM12uQVQCPfh\n5b4DCof7+OtXlYSQDBpCIQXp6wKBgQDvSMQcLzS5jocIQqkl2ewuCZ6HVFfDyX1m\n0k9Gghh5NBWMz23MpQdekqu/S4gE4C7yL/SISNK9Rz9BQU8MPaR0AKMW3fImshiP\nJKk8B30bYsV7AgeTwTZRabYSNmya9B7+CyabTNfa/LKNmrP6tb5kwiXiz6WR4+X6\n+9ZVOpgg6QKBgQCVTMoLRX8Oh/woJgZLlhPG6V9cVTSbZg5+rXiakiLfpgPd90M7\nfxJVEeo7OEA/Uj1xYku6EnPBe/S9mKgddWf25VHVL6j53jfYlmoXclxppbOOoude\nThoVEw4vMQpmgvI3tomyRcO2IOChQx+pFOqoC66e59FYrOTlRAJ2VnSxCwKBgQC+\nqJEyD98H9uvbBhp2wXQxnpKFLAweQZ683dgyyxgrAvgk0Wagh+IeVempK8q+b86Y\nROOn77aTAIEDQsF0dG1jzNomL0Rx1rhA3ipGXYUu2/2ULKLS9UGNjxh23IyezuMe\n8s2ZMppPr8epktnTaxrAd/3uAhvf6eHmoOE/2cc7eQKBgQDNi94411qllBaS8ktW\nB7LdyXOeEEX1PRJMgw+bVYASY+4+7F1wQSjENmm2YVWkRCnJf+6+j2ygJrvmhU8V\nPnxwhvhkGQumnAjL+rx57giDj0CbqZDqqoD47fuhkdva4j67qGrwPuUvs6KunsMW\nHidC+zsmZhZLMkZgkoPJ4TOXHg==\n-----END PRIVATE KEY-----\n",
//          "client_email": "firebase-adminsdk-fbsvc@prisoner-calling-system.iam.gserviceaccount.com",
//          "client_id": "112169004814124003786",
//          "auth_uri": "https://accounts.google.com/o/oauth2/auth",
//          "token_uri": "https://oauth2.googleapis.com/token",
//          "auth_provider_x509_cert_url": "https://www.googleapis.com/oauth2/v1/certs",
//          "client_x509_cert_url": "https://www.googleapis.com/robot/v1/metadata/x509/firebase-adminsdk-fbsvc%40prisoner-calling-system.iam.gserviceaccount.com",
//          "universe_domain": "googleapis.com"
//        }
        """
    }
    private fun getAccessToken(): String {
        val credentials = GoogleCredentials
            .fromStream(ByteArrayInputStream(SERVICE_ACCOUNT_JSON.toByteArray()))
            .createScoped(listOf("https://www.googleapis.com/auth/firebase.messaging"))
        credentials.refreshIfExpired()
        return credentials.accessToken.tokenValue
    }

    suspend fun sendCallNotification(
        receiverToken: String,
        callId: String,
        prisonerName: String) {
        withContext(Dispatchers.IO) {
            try {
                val url = URL(FCM_URL)
                val connection = url.openConnection() as HttpURLConnection
                connection.apply {
                    requestMethod = "POST"
                    setRequestProperty("Authorization", "Bearer ${getAccessToken()}")
                    setRequestProperty("Content-Type", "application/json; UTF-8")
                    doOutput = true }
                val notification = JSONObject().apply {
                    put("title", "Incoming Video Call")
                    put("body", "Call from $prisonerName") }
                val data = JSONObject().apply {
                    put("type", "incoming_call")
                    put("callId", callId)
                    put("prisonerName", prisonerName) }
                val message = JSONObject().apply {
                    put("message", JSONObject().apply {
                        put("token", receiverToken)
                        put("notification", notification)
                        put("data", data)
                        put("android", JSONObject().apply {
                            put("priority", "high")
                            put("notification", JSONObject().apply {
                                put("channel_id", "incoming_call_channel")
                                put("sound", "default")
                                put("priority", "high") }) }) }) }

                connection.outputStream.use { os ->
                    os.write(message.toString().toByteArray(Charsets.UTF_8)) }
                val responseCode = connection.responseCode
                val response = connection.inputStream.bufferedReader().readText()
                Log.d("FCM", "sendCallNotification: Code=$responseCode, Response=$response")

            } catch (e: Exception) {
                Log.e("FCM", "Error sending call notification: ${e.message}", e) } } }
    suspend fun sendCallEndedNotification(receiverToken: String, callId: String) {
        withContext(Dispatchers.IO) {
            try {
                val url = URL(FCM_URL)
                val connection = url.openConnection() as HttpURLConnection

                connection.apply {
                    requestMethod = "POST"
                    setRequestProperty("Authorization", "Bearer ${getAccessToken()}")
                    setRequestProperty("Content-Type", "application/json; UTF-8")
                    doOutput = true
                }

                val data = JSONObject().apply {
                    put("type", "call_ended")
                    put("callId", callId) }
                val message = JSONObject().apply {
                    put("message", JSONObject().apply {
                        put("token", receiverToken)
                        put("data", data) }) }
                connection.outputStream.use { os ->
                    os.write(message.toString().toByteArray(Charsets.UTF_8)) }
                val responseCode = connection.responseCode
                val response = connection.inputStream.bufferedReader().readText()
                Log.d("FCM", "sendCallEndedNotification: Code=$responseCode, Response=$response")
            } catch (e: Exception) {
                Log.e("FCM", "Error sending call ended notification: ${e.message}", e) } } } }
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun VideoCallScreen(
    navController: NavHostController,
    cardNumber: String,
    receiverName: String,
    receiverPhone: String
) {
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    var webRTCManager by remember { mutableStateOf<WebRTCManager?>(null) }
    var callStatus by remember { mutableStateOf("Initializing...") }
    var connectionState by remember { mutableStateOf("DISCONNECTED") }
    var remoteStreamAvailable by remember { mutableStateOf(false) }
    var localSurfaceView by remember { mutableStateOf<SurfaceViewRenderer?>(null) }
    var remoteSurfaceView by remember { mutableStateOf<SurfaceViewRenderer?>(null) }
    var callId by remember { mutableStateOf<String?>(null) }
    var isCallStarted by remember { mutableStateOf(false) }
    var callDuration by remember { mutableStateOf(0L) }
    var isCallConnected by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var isVideoEnabled by remember { mutableStateOf(true) }
    var isSpeakerOn by remember { mutableStateOf(true) }
    var timeRemaining by remember { mutableStateOf(300L) }
    var showTimeWarning by remember { mutableStateOf(false) }
    var connectedCallDuration by remember { mutableStateOf(0L) } // Track actual connected time
    var callStartTime by remember { mutableStateOf(0L) } // When call actually connected
    var showChargingDialog by remember { mutableStateOf(false) }
    var currentPrisonerBalance by remember { mutableStateOf(0L) }
    var callCharge by remember { mutableStateOf(0L) }
    var finalBalance by remember { mutableStateOf(0L) }
    var isUpdatingBalance by remember { mutableStateOf(false) }

    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    val db = FirebaseFirestore.getInstance()

    val permissionsState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO))
    fun calculateCallCharge(durationInSeconds: Long): Long {
        val minutes = (durationInSeconds + 59) / 60
        return when {
            minutes < 1 -> 10L
            minutes == 1L -> 20L
            minutes == 2L -> 30L
            minutes == 3L -> 40L
            minutes >= 4L -> 50L
            else -> 10L } }
    fun fetchPrisonerBalance() {
        if (cardNumber.isNotEmpty()) {
            db.collection("prisoners")
                .whereEqualTo("cardNumber", cardNumber)
                .get()
                .addOnSuccessListener { documents ->
                    if (!documents.isEmpty) {
                        val prisoner = documents.first()
                        currentPrisonerBalance = prisoner.getLong("amount") ?: 0L
                        Log.d("VideoCall", "Current balance fetched: $currentPrisonerBalance") } }
                .addOnFailureListener { e ->
                    Log.e("VideoCall", "Failed to fetch prisoner balance: ${e.message}") } } }
    fun updatePrisonerBalance(newBalance: Long, onComplete: () -> Unit) {
        if (cardNumber.isEmpty()) {
            onComplete()
            return }
        isUpdatingBalance = true
        db.collection("prisoners")
            .whereEqualTo("cardNumber", cardNumber)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val document = documents.first()
                    document.reference.update("amount", newBalance)
                        .addOnSuccessListener {
                            Log.d("VideoCall", "Balance updated successfully: $newBalance")
                            isUpdatingBalance = false
                            onComplete()
                        }
                        .addOnFailureListener { e ->
                            Log.e("VideoCall", "Failed to update balance: ${e.message}")
                            isUpdatingBalance = false
                            onComplete() }
                } else {
                    isUpdatingBalance = false
                    onComplete() } }
            .addOnFailureListener { e ->
                Log.e("VideoCall", "Failed to find prisoner: ${e.message}")
                isUpdatingBalance = false
                onComplete() } }
    fun processCallCharges() {
        if (connectedCallDuration > 0) {
            fetchPrisonerBalance()
            callCharge = calculateCallCharge(connectedCallDuration)
            finalBalance = maxOf(0L, currentPrisonerBalance - callCharge)
            showChargingDialog = true
        } else {
            navController.popBackStack() } }
    LaunchedEffect(Unit) {
        if (!permissionsState.allPermissionsGranted) {
            permissionsState.launchMultiplePermissionRequest() }
        fetchPrisonerBalance() }
    LaunchedEffect(permissionsState.allPermissionsGranted) {
        if (permissionsState.allPermissionsGranted && webRTCManager == null) {
            try {
                Log.d("VideoCall", "Initializing WebRTC...")
                val manager = WebRTCManager(context)
                manager.initialize()
                webRTCManager = manager
                callStatus = "Ready"
                Log.d("VideoCall", "WebRTC initialization completed")
            } catch (e: Exception) {
                Log.e("VideoCall", "Failed to initialize WebRTC: ${e.message}", e)
                callStatus = "Initialization failed: ${e.message}" } } }
    LaunchedEffect(webRTCManager) {
        webRTCManager?.let { manager ->
            manager.connectionState.collect { state ->
                connectionState = state
                callStatus = when (state) {
                    "CONNECTED" -> {
                        if (!isCallConnected) {
                            isCallConnected = true
                            callStartTime = System.currentTimeMillis()
                            Log.d("VideoCall", "Call connected at: $callStartTime") }
                        "Connected" }
                    "CONNECTING" -> "Connecting..."
                    "DISCONNECTED" -> {
                        if (isCallStarted && isCallConnected) {
                            val callEndTime = System.currentTimeMillis()
                            connectedCallDuration = (callEndTime - callStartTime) / 1000
                            Log.d("VideoCall", "Call disconnected. Connected duration: $connectedCallDuration seconds")
                            processCallCharges() }
                        if (isCallStarted) "Call ended" else "Ready" }
                    "FAILED" -> "Connection Failed"
                    "CLOSED" -> {
                        if (isCallConnected) {
                            val callEndTime = System.currentTimeMillis()
                            connectedCallDuration = (callEndTime - callStartTime) / 1000
                            Log.d("VideoCall", "Call closed. Connected duration: $connectedCallDuration seconds")
                            processCallCharges() }
                        "Call ended" }
                    else -> state } } } }
    LaunchedEffect(webRTCManager) {
        webRTCManager?.let { manager ->
            manager.remoteStreamAvailable.collect { available ->
                remoteStreamAvailable = available } } }
    LaunchedEffect(connectionState) {
        if (connectionState == "CONNECTED") {
            Log.d("VideoCall", "Call connected - starting 5 minute auto-disconnect timer")
            while (timeRemaining > 0 && connectionState == "CONNECTED") {
                delay(1000)
                callDuration++
                timeRemaining--

                if (timeRemaining == 60L && !showTimeWarning) {
                    showTimeWarning = true
                    Log.d("VideoCall", "1 minute remaining warning") }
                if (timeRemaining == 30L) {
                    Log.d("VideoCall", "30 seconds remaining warning") } }
            if (timeRemaining <= 0 && connectionState == "CONNECTED") {
                Log.d("VideoCall", "5 minute limit reached - auto disconnecting")
                try {
                    val callEndTime = System.currentTimeMillis()
                    connectedCallDuration = (callEndTime - callStartTime) / 1000
                    webRTCManager?.endCall()
                    processCallCharges()
                } catch (e: Exception) {
                    Log.e("VideoCall", "Error during auto-disconnect: ${e.message}", e)
                    navController.popBackStack() } } } }
    LaunchedEffect(webRTCManager, localSurfaceView, remoteSurfaceView) {
        if (webRTCManager != null &&
            localSurfaceView != null &&
            remoteSurfaceView != null &&
            callId == null &&
            !isCallStarted
        ) {

            Log.d("VideoCall", "All components ready, starting call...")
            delay(1000)
            val newCallId = "call_${System.currentTimeMillis()}"
            callId = newCallId
            isCallStarted = true

            try {
                webRTCManager?.startCall(
                    callId = newCallId,
                    receiverPhone = receiverPhone,
                    remoteSurfaceView = remoteSurfaceView!!,
                    onSuccess = {
                        callStatus = "Calling $receiverName..."
                        Log.d("VideoCall", "Call started successfully")
                    },
                    onError = { error ->
                        callStatus = "Failed: $error"
                        Log.e("VideoCall", "Call failed: $error")
                        isCallStarted = false })
            } catch (e: Exception) {
                Log.e("VideoCall", "Exception starting call: ${e.message}", e)
                callStatus = "Call start failed: ${e.message}"
                isCallStarted = false } } }
    LaunchedEffect(webRTCManager, localSurfaceView, remoteSurfaceView) {
        if (webRTCManager != null &&
            localSurfaceView != null &&
            remoteSurfaceView != null &&
            callId == null &&
            !isCallStarted
        ) {
            Log.d("VideoCall", "All components ready, starting call...")
            delay(1000)
            val newCallId = "call_${System.currentTimeMillis()}"
            callId = newCallId
            isCallStarted = true

            // First, get receiver's FCM token before starting the call
            db.collection("receivers")
                .whereEqualTo("phoneNumber", receiverPhone)
                .get()
                .addOnSuccessListener { documents ->
                    var receiverFCMToken: String? = null
                    var prisonerName = "Unknown"

                    // Get prisoner name
                    db.collection("prisoners")
                        .whereEqualTo("cardNumber", cardNumber)
                        .get()
                        .addOnSuccessListener { prisonerDocs ->
                            if (!prisonerDocs.isEmpty) {
                                prisonerName = prisonerDocs.first().getString("prisonerName") ?: "Unknown"
                            }

                            if (!documents.isEmpty) {
                                receiverFCMToken = documents.first().getString("fcmToken")
                            }

                            try {
                                // Start the WebRTC call
                                webRTCManager?.startCall(
                                    callId = newCallId,
                                    receiverPhone = receiverPhone,
                                    remoteSurfaceView = remoteSurfaceView!!,
                                    onSuccess = {
                                        callStatus = "Calling $receiverName..."
                                        Log.d("VideoCall", "Call started successfully")

                                        receiverFCMToken?.let { token ->
                                            CoroutineScope(Dispatchers.Main).launch {
                                                try {
                                                    FCMSender().sendCallNotification(
                                                        receiverToken = token,
                                                        callId = newCallId,
                                                        prisonerName = prisonerName
                                                    )
                                                    Log.d("VideoCall", "FCM notification sent for call: $newCallId")
                                                } catch (e: Exception) {
                                                    Log.e("VideoCall", "Failed to send FCM notification: ${e.message}", e)
                                                }
                                            }
                                        } ?: run {
                                            Log.w("VideoCall", "No FCM token found for receiver: $receiverPhone")
                                        }
                                    },
                                    onError = { error ->
                                        callStatus = "Failed: $error"
                                        Log.e("VideoCall", "Call failed: $error")
                                        isCallStarted = false
                                    })
                            } catch (e: Exception) {
                                Log.e("VideoCall", "Exception starting call: ${e.message}", e)
                                callStatus = "Call start failed: ${e.message}"
                                isCallStarted = false
                            }
                        }
                        .addOnFailureListener { e ->
                            Log.e("VideoCall", "Failed to get prisoner info: ${e.message}", e)
                            if (!documents.isEmpty) {
                                receiverFCMToken = documents.first().getString("fcmToken")
                            }

                            try {
                                webRTCManager?.startCall(
                                    callId = newCallId,
                                    receiverPhone = receiverPhone,
                                    remoteSurfaceView = remoteSurfaceView!!,
                                    onSuccess = {
                                        callStatus = "Calling $receiverName..."
                                        Log.d("VideoCall", "Call started successfully")

                                        receiverFCMToken?.let { token ->
                                            CoroutineScope(Dispatchers.Main).launch {
                                                try {
                                                    FCMSender().sendCallNotification(
                                                        receiverToken = token,
                                                        callId = newCallId,
                                                        prisonerName = "Prisoner"
                                                    )
                                                } catch (e: Exception) {
                                                    Log.e("VideoCall", "Failed to send FCM notification: ${e.message}", e)
                                                }
                                            }
                                        }
                                    },
                                    onError = { error ->
                                        callStatus = "Failed: $error"
                                        Log.e("VideoCall", "Call failed: $error")
                                        isCallStarted = false
                                    })
                            } catch (e: Exception) {
                                Log.e("VideoCall", "Exception starting call: ${e.message}", e)
                                callStatus = "Call start failed: ${e.message}"
                                isCallStarted = false
                            }
                        }
                }
                .addOnFailureListener { e ->
                    Log.e("VideoCall", "Failed to get receiver info: ${e.message}", e)
                    try {
                        webRTCManager?.startCall(
                            callId = newCallId,
                            receiverPhone = receiverPhone,
                            remoteSurfaceView = remoteSurfaceView!!,
                            onSuccess = {
                                callStatus = "Calling $receiverName..."
                                Log.d("VideoCall", "Call started successfully (no FCM)")
                            },
                            onError = { error ->
                                callStatus = "Failed: $error"
                                Log.e("VideoCall", "Call failed: $error")
                                isCallStarted = false
                            })
                    } catch (e: Exception) {
                        Log.e("VideoCall", "Exception starting call: ${e.message}", e)
                        callStatus = "Call start failed: ${e.message}"
                        isCallStarted = false
                    }
                }
        }
    }
    if (showChargingDialog) {
        AlertDialog(
            onDismissRequest = {  },
            title = {
                Text(
                    text = "Call Charges",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Call Duration: ${formatDuration(connectedCallDuration)}",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Text(
                        text = "Call Charges: ₹$callCharge",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Red,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Text(
                        text = "Previous Balance: ₹$currentPrisonerBalance",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "Remaining Balance: ₹$finalBalance",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (finalBalance <= 0) Color.Red else Color.Green,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    if (isUpdatingBalance) {
                        Row(
                            modifier = Modifier.padding(top = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Updating balance...",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray) } } } },
            confirmButton = {
                Button(
                    onClick = {
                        updatePrisonerBalance(finalBalance) {
                            showChargingDialog = false
                            navController.popBackStack() } },
                    enabled = !isUpdatingBalance) {
                    Text("OK") } },
            dismissButton = null) }
    if (!permissionsState.allPermissionsGranted) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Camera and microphone permissions required",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { permissionsState.launchMultiplePermissionRequest() }
            ) {
                Text("Grant Permissions") } }
        return }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    timeRemaining <= 30 -> Color.Red.copy(alpha = 0.8f)
                    timeRemaining <= 60 -> Color.Yellow.copy(alpha = 0.8f)
                    else -> Color.Black.copy(alpha = 0.7f) })) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = receiverName,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = callStatus,
                    color = when {
                        callStatus.contains("Failed") || callStatus.contains("Rejected") -> Color.Red
                        callStatus.contains("Connected") -> Color.Green
                        else -> Color.Gray
                    },
                    fontSize = 14.sp)
                if (isCallConnected && callDuration > 0) {
                    Text(
                        text = formatDuration(callDuration),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium) }
                if (connectionState == "CONNECTED" && timeRemaining > 0) {
                    Text(
                        text = "Time remaining: ${formatTimeRemaining(timeRemaining)}",
                        color = when {
                            timeRemaining <= 30 -> Color.White
                            timeRemaining <= 60 -> Color.White
                            else -> Color.Gray
                        },
                        fontSize = 16.sp,
                        fontWeight = if (timeRemaining <= 60) FontWeight.Bold else FontWeight.Normal) }
                if (showTimeWarning && timeRemaining <= 60) {
                    Text(
                        text = when {
                            timeRemaining <= 30 -> "Call ending in ${timeRemaining} seconds"
                            else -> "1 minute remaining"
                        },
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold) } } }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)) {
            AndroidView(
                factory = { ctx ->
                    try {
                        Log.d("VideoCall", "Creating remote surface view")
                        SurfaceViewRenderer(ctx).apply {
                            remoteSurfaceView = this
                        }
                    } catch (e: Exception) {
                        Log.e("VideoCall", "Failed to create remote surface: ${e.message}", e)
                        callStatus = "Video setup failed"
                        android.view.View(ctx)
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { view ->
                    if (view is SurfaceViewRenderer && webRTCManager != null) {
                        try {
                            webRTCManager?.setupRemoteVideo(view)
                        } catch (e: Exception) {
                            Log.e("VideoCall", "Failed to setup remote video: ${e.message}", e) } } })
            if (!remoteStreamAvailable) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Gray.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Color.White)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            when {
                                callStatus.contains("Failed") -> "Call Failed"
                                callStatus.contains("Ready") -> "Waiting to connect..."
                                callStatus.contains("Calling") -> "Waiting for answer..."
                                else -> "Connecting..." },
                            color = Color.White) } } }
            AndroidView(
                factory = { ctx ->
                    try {
                        Log.d("VideoCall", "Creating local surface view")
                        SurfaceViewRenderer(ctx).apply {
                            localSurfaceView = this
                        }
                    } catch (e: Exception) {
                        Log.e("VideoCall", "Failed to create local surface: ${e.message}", e)
                        android.view.View(ctx) } },
                modifier = Modifier
                    .size(120.dp, 160.dp)
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isVideoEnabled) Color.Black else Color.Gray),
                update = { view ->
                    if (view is SurfaceViewRenderer && webRTCManager != null) {
                        try {
                            webRTCManager?.setupLocalVideo(view)
                        } catch (e: Exception) {
                            Log.e("VideoCall", "Failed to setup local video: ${e.message}", e) } } })
            if (!isVideoEnabled) {
                Box(
                    modifier = Modifier
                        .size(120.dp, 160.dp)
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Gray.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.VideocamOff,
                        contentDescription = "Video Off",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)) } } }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingActionButton(
                onClick = {
                    isMuted = !isMuted
                    webRTCManager?.toggleAudio(!isMuted)
                },
                containerColor = if (isMuted) Color.Red else Color.Gray,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = if (isMuted) "Unmute" else "Mute",
                    tint = Color.White) }
            FloatingActionButton(
                onClick = {
                    isVideoEnabled = !isVideoEnabled
                    webRTCManager?.toggleVideo(isVideoEnabled)
                },
                containerColor = if (!isVideoEnabled) Color.Red else Color.Gray,
                modifier = Modifier.size(56.dp)) {
                Icon(
                    if (isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                    contentDescription = if (isVideoEnabled) "Turn off video" else "Turn on video",
                    tint = Color.White) }
            FloatingActionButton(
                onClick = {
                    Log.d("VideoCall", "End call button clicked")
                    try {
                        if (isCallConnected) {
                            val callEndTime = System.currentTimeMillis()
                            connectedCallDuration = (callEndTime - callStartTime) / 1000
                        }

                        callId?.let { currentCallId ->
                            db.collection("receivers")
                                .whereEqualTo("phoneNumber", receiverPhone)
                                .get()
                                .addOnSuccessListener { documents ->
                                    if (!documents.isEmpty) {
                                        val receiverFCMToken = documents.first().getString("fcmToken")
                                        receiverFCMToken?.let { token ->
                                            CoroutineScope(Dispatchers.Main).launch {
                                                try {
                                                    FCMSender().sendCallEndedNotification(token, currentCallId)
                                                    Log.d("VideoCall", "Call ended notification sent")
                                                } catch (e: Exception) {
                                                    Log.e("VideoCall", "Failed to send call ended notification: ${e.message}", e)
                                                }
                                            }
                                        }
                                    }
                                }
                        }

                        webRTCManager?.endCall()
                        if (isCallConnected && connectedCallDuration > 0) {
                            processCallCharges()
                        } else {
                            navController.popBackStack()
                        }
                    } catch (e: Exception) {
                        Log.e("VideoCall", "Error ending call: ${e.message}", e)
                        navController.popBackStack()
                    }
                },
                containerColor = Color.Red,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    Icons.Default.CallEnd,
                    contentDescription = "End Call",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        } }
    DisposableEffect(Unit) {
        onDispose {
            try {
                Log.d("VideoCall", "Screen disposing, cleaning up WebRTC resources")
                audioManager.mode = AudioManager.MODE_NORMAL
                audioManager.isSpeakerphoneOn = false

                scope.cancel()

                webRTCManager?.cleanup()
                WebRTCManager.resetGlobalState()

                System.gc()

                Thread.sleep(100)
            } catch (e: Exception) {
                Log.e("VideoCall", "Error during cleanup: ${e.message}", e)
            }
        }
    }
}
private fun formatDuration(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format("%02d:%02d", minutes, secs) } }
private fun formatTimeRemaining(seconds: Long): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", minutes, secs) }