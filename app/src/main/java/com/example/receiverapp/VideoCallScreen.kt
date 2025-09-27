package com.example.receiverapp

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.delay
import org.webrtc.SurfaceViewRenderer

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun VideoCallScreen(
    callId: String,
    prisonerName: String,
    onEndCall: () -> Unit
) {
    val context = LocalContext.current
    var webRTCManager by remember { mutableStateOf<WebRTCManager?>(null) }
    var callStatus by remember { mutableStateOf("Connecting...") }
    var connectionState by remember { mutableStateOf("DISCONNECTED") }
    var remoteStreamAvailable by remember { mutableStateOf(false) }
    var localSurfaceView by remember { mutableStateOf<SurfaceViewRenderer?>(null) }
    var remoteSurfaceView by remember { mutableStateOf<SurfaceViewRenderer?>(null) }
    var hasAnsweredCall by remember { mutableStateOf(false) }
    var isCallAnswered by remember { mutableStateOf(false) }
    var callDuration by remember { mutableStateOf(0L) }
    var isCallConnected by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var isVideoEnabled by remember { mutableStateOf(true) }
    var isSpeakerOn by remember { mutableStateOf(true) }
    var timeRemaining by remember { mutableStateOf(300L) }
    var showTimeWarning by remember { mutableStateOf(false) }
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    val permissionsState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO))
    LaunchedEffect(Unit) {
        if (!permissionsState.allPermissionsGranted) {
            permissionsState.launchMultiplePermissionRequest() } }
    LaunchedEffect(permissionsState.allPermissionsGranted) {
        if (permissionsState.allPermissionsGranted && webRTCManager == null) {
            try {

                Log.d("ReceiverCall", "Initializing WebRTC...")
                val manager = WebRTCManager(context)
                manager.initialize()
                webRTCManager = manager
                callStatus = "Initializing..."
                Log.d("ReceiverCall", "WebRTC initialization completed")
            } catch (e: Exception) {
                Log.e("ReceiverCall", "Failed to initialize WebRTC: ${e.message}", e)
                callStatus = "Initialization failed: ${e.message}" } } }
    LaunchedEffect(webRTCManager) {
        webRTCManager?.let { manager ->
            manager.connectionState.collect { state ->
                connectionState = state
                callStatus = when (state) {
                    "CONNECTED" -> {
                        if (!isCallConnected) {
                            isCallConnected = true }
                        "Connected" }
                    "CONNECTING" -> "Connecting..."
                    "DISCONNECTED" -> if (isCallAnswered) "Call ended" else "Ready"
                    "FAILED" -> "Connection Failed"
                    "CLOSED" -> "Call ended"
                    else -> state } } } }
    LaunchedEffect(webRTCManager) {
        webRTCManager?.let { manager ->
            manager.remoteStreamAvailable.collect { available ->
                remoteStreamAvailable = available } } }
    LaunchedEffect(connectionState) {
        if (connectionState == "CONNECTED") {
            Log.d("ReceiverCall", "Call connected - starting 5 minute auto-disconnect timer")
            while (timeRemaining > 0 && connectionState == "CONNECTED") {
                delay(1000)
                callDuration++
                timeRemaining--
                if (timeRemaining == 60L && !showTimeWarning) {
                    showTimeWarning = true
                    Log.d("ReceiverCall", "1 minute remaining warning") }
                if (timeRemaining == 30L) {
                    Log.d("ReceiverCall", "30 seconds remaining warning") } }
            if (timeRemaining <= 0 && connectionState == "CONNECTED") {
                Log.d("ReceiverCall", "5 minute limit reached - auto disconnecting")
                try {
                    webRTCManager?.endCall()
                    onEndCall()
                } catch (e: Exception) {
                    Log.e("ReceiverCall", "Error during auto-disconnect: ${e.message}", e)
                    onEndCall() } } } }
    LaunchedEffect(callId, webRTCManager, localSurfaceView, remoteSurfaceView) {
        Log.d("ReceiverCall", "LaunchedEffect triggered:")
        Log.d("ReceiverCall", "  callId: $callId")
        Log.d("ReceiverCall", "  webRTCManager: ${webRTCManager != null}")
        Log.d("ReceiverCall", "  localSurfaceView: ${localSurfaceView != null}")
        Log.d("ReceiverCall", "  remoteSurfaceView: ${remoteSurfaceView != null}")
        Log.d("ReceiverCall", "  hasAnsweredCall: $hasAnsweredCall")

        val manager = webRTCManager
        val localSurface = localSurfaceView
        val remoteSurface = remoteSurfaceView

        if (callId.isNotEmpty() &&
            manager != null &&
            localSurface != null &&
            remoteSurface != null &&
            !hasAnsweredCall) {

            Log.d("ReceiverCall", "=== ALL CONDITIONS MET - CALLING answerCall ===")

            // Move delay BEFORE setting hasAnsweredCall
            delay(1000)

            hasAnsweredCall = true
            isCallAnswered = true
            callStatus = "Answering call..."

            Log.d("ReceiverCall", "About to call webRTCManager.answerCall")

            try {
                manager.answerCall(
                    callId = callId,
                    remoteSurfaceView = remoteSurface,
                    onSuccess = {
                        Log.d("ReceiverCall", "✅ Call answered successfully")
                        callStatus = "Call Connected"
                    },
                    onError = { error ->
                        Log.e("ReceiverCall", "❌ Call answer failed: $error")
                        callStatus = "Error: $error"
                        hasAnsweredCall = false
                        isCallAnswered = false
                    }
                )
            } catch (e: Exception) {
                Log.e("ReceiverCall", "💥 Exception calling answerCall: ${e.message}", e)
                callStatus = "Failed to answer: ${e.message}"
                hasAnsweredCall = false
                isCallAnswered = false
            }
        } else {
            Log.d("ReceiverCall", "Conditions not met for answerCall")
        }
    }

    if (!permissionsState.allPermissionsGranted) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Text(
                "Camera and microphone permissions required",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { permissionsState.launchMultiplePermissionRequest() }) {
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
                    timeRemaining <= 30 -> Color.Red.copy(alpha = 0.8f) // Red for final 30 seconds
                    timeRemaining <= 60 -> Color.Yellow.copy(alpha = 0.8f) // Orange for final minute
                    else -> Color.Black.copy(alpha = 0.7f) })) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Call with $prisonerName",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold)
                Text(
                    text = callStatus,
                    color = when {
                        callStatus.contains("Error") || callStatus.contains("Connection Failed") -> Color.Red
                        callStatus.contains("Connected") -> Color.Green
                        else -> Color.Gray },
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
                            else -> Color.Gray },
                        fontSize = 16.sp,
                        fontWeight = if (timeRemaining <= 60) FontWeight.Bold else FontWeight.Normal) }
                if (showTimeWarning && timeRemaining <= 60) {
                    Text(
                        text = when {
                            timeRemaining <= 30 -> "Call ending in ${timeRemaining} seconds"
                            else -> "1 minute remaining" },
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
                        Log.d("ReceiverCall", "Creating remote surface view")
                        SurfaceViewRenderer(ctx).apply {
                            remoteSurfaceView = this }
                    } catch (e: Exception) {
                        Log.e("ReceiverCall", "Failed to create remote surface: ${e.message}", e)
                        callStatus = "Video setup failed"
                        android.view.View(ctx) } },
                modifier = Modifier.fillMaxSize(),
                update = { view ->
                    if (view is SurfaceViewRenderer && webRTCManager != null) {
                        try {
                            webRTCManager?.setupRemoteVideo(view)
                        } catch (e: Exception) {
                            Log.e("ReceiverCall", "Failed to setup remote video: ${e.message}", e) } } })
            if (!remoteStreamAvailable) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Gray.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color.White)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            when {
                                callStatus.contains("Error") -> "Call Failed"
                                callStatus.contains("Answering") -> "Answering call..."
                                callStatus.contains("Connecting") -> "Connecting..."
                                else -> "Waiting for video..." },
                            color = Color.White) } } }
            AndroidView(
                factory = { ctx ->
                    try {
                        Log.d("ReceiverCall", "Creating local surface view")
                        SurfaceViewRenderer(ctx).apply {
                            localSurfaceView = this }
                    } catch (e: Exception) {
                        Log.e("ReceiverCall", "Failed to create local surface: ${e.message}", e)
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
                            Log.e("ReceiverCall", "Failed to setup local video: ${e.message}", e) } } })
            if (!isVideoEnabled) {
                Box(
                    modifier = Modifier
                        .size(120.dp, 160.dp)
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Gray.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center) {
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
                    webRTCManager?.toggleVideo(isVideoEnabled) },
                containerColor = if (!isVideoEnabled) Color.Red else Color.Gray,
                modifier = Modifier.size(56.dp)) {
                Icon(
                    if (isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                    contentDescription = if (isVideoEnabled) "Turn off video" else "Turn on video",
                    tint = Color.White) }
            FloatingActionButton(
                onClick = {
                    isSpeakerOn = !isSpeakerOn
                    if (isSpeakerOn) {
                        audioManager.mode = AudioManager.MODE_NORMAL
                        audioManager.isSpeakerphoneOn = true
                    } else {
                        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
                        audioManager.isSpeakerphoneOn = false } },
                containerColor = if (isSpeakerOn) Color(0xFF2196F3) else Color.Gray,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = if (isSpeakerOn) "Switch to earpiece" else "Switch to speaker",
                    tint = Color.White) }
            FloatingActionButton(
                onClick = {
                    Log.d("ReceiverCall", "End call button clicked")
                    try {
                        webRTCManager?.endCall()
                        onEndCall()
                    } catch (e: Exception) {
                        Log.e("ReceiverCall", "Error ending call: ${e.message}", e)
                        onEndCall() } },
                containerColor = Color.Red,
                modifier = Modifier.size(64.dp)) {
                Icon(
                    Icons.Default.CallEnd,
                    contentDescription = "End Call",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)) } } }
    DisposableEffect(Unit) {
        onDispose {
            try {
                Log.d("VideoCall", "Screen disposing, cleaning up WebRTC resources")
                audioManager.mode = AudioManager.MODE_NORMAL
                audioManager.isSpeakerphoneOn = false
                webRTCManager?.cleanup()
                WebRTCManager.resetGlobalState()
            } catch (e: Exception) {
                Log.e("VideoCall", "Error during cleanup: ${e.message}", e) } } }}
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