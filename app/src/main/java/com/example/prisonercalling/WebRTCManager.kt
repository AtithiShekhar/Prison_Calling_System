package com.example.prisonercalling

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.webrtc.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WebRTCManager(private val context: Context) {
    private val db = FirebaseFirestore.getInstance()
    private var peerConnectionFactory: PeerConnectionFactory? = null
    var peerConnection: PeerConnection? = null
    private var localVideoTrack: VideoTrack? = null
    private var localAudioTrack: AudioTrack? = null
    private var videoCapturer: CameraVideoCapturer? = null
    private var callId: String? = null
    private var isInitiator = false
    private var signalListener: ListenerRegistration? = null
    private var candidateListener: ListenerRegistration? = null
    private var rootEglBase: EglBase? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(Dispatchers.Main)
    private val _connectionState = MutableStateFlow("DISCONNECTED")
    val connectionState: StateFlow<String> = _connectionState
    private val _remoteStreamAvailable = MutableStateFlow(false)
    val remoteStreamAvailable: StateFlow<Boolean> = _remoteStreamAvailable
    private var isAudioEnabled = true
    private var isVideoEnabled = true
    private var isInitialized = false
    private var surfaceTextureHelper: SurfaceTextureHelper? = null

    companion object {
        private const val TAG = "PrisonerWebRTC"
        private var isWebRTCGloballyInitialized = false

        fun resetGlobalState() {
            try {
                isWebRTCGloballyInitialized = false
                System.gc()
                Log.d(TAG, "Global WebRTC state reset")
            } catch (e: Exception) {
                Log.e(TAG, "Error resetting global state: ${e.message}", e) } } }
    fun initialize() {
        try {
            Log.d(TAG, "Initializing WebRTC...")

            if (isInitialized) {
                Log.d(TAG, "Cleaning up previous WebRTC instance before reinitializing")
                performCompleteCleanup()
            }

            if (!isWebRTCGloballyInitialized) {
                val options = PeerConnectionFactory.InitializationOptions.builder(context)
                    .setEnableInternalTracer(false)
                    .createInitializationOptions()
                PeerConnectionFactory.initialize(options)
                isWebRTCGloballyInitialized = true
                Log.d(TAG, "WebRTC globally initialized")
            }
            rootEglBase = EglBase.create()

            val encoderFactory = DefaultVideoEncoderFactory(
                rootEglBase?.eglBaseContext,
                true,
                true
            )
            val decoderFactory = DefaultVideoDecoderFactory(rootEglBase?.eglBaseContext)

            peerConnectionFactory = PeerConnectionFactory.builder()
                .setOptions(PeerConnectionFactory.Options().apply {
                    disableEncryption = false
                    disableNetworkMonitor = false
                })
                .setVideoEncoderFactory(encoderFactory)
                .setVideoDecoderFactory(decoderFactory)
                .createPeerConnectionFactory()

            isInitialized = true
            Log.d(TAG, "WebRTC initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize WebRTC: ${e.message}", e)
            isInitialized = false
            throw e } }

    fun setupLocalVideo(surfaceView: SurfaceViewRenderer) {
        try {
            Log.d(TAG, "Setting up local video...")
            rootEglBase?.let { eglBase ->
                mainHandler.post {
                    try {
                        try {
                            surfaceView.release()
                        } catch (e: Exception) {
                            Log.d(TAG, "SurfaceView was not previously initialized")
                        }

                        surfaceView.init(eglBase.eglBaseContext, null)
                        surfaceView.setMirror(true)
                        surfaceView.setEnableHardwareScaler(true)
                        surfaceTextureHelper?.dispose()
                        surfaceTextureHelper = SurfaceTextureHelper.create(
                            "CaptureThread_${System.currentTimeMillis()}",
                            eglBase.eglBaseContext
                        )

                        val videoSource = peerConnectionFactory?.createVideoSource(true)
                        videoCapturer = createCameraVideoCapturer()

                        videoCapturer?.let { capturer ->
                            capturer.initialize(
                                surfaceTextureHelper,
                                context,
                                videoSource?.capturerObserver
                            )
                            capturer.startCapture(640, 480, 30)
                        }

                        localVideoTrack = peerConnectionFactory?.createVideoTrack("local_video_${System.currentTimeMillis()}", videoSource)
                        localVideoTrack?.addSink(surfaceView)

                        val audioConstraints = MediaConstraints().apply {
                            mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
                            mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
                            mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl", "true"))
                        }
                        val audioSource = peerConnectionFactory?.createAudioSource(audioConstraints)
                        localAudioTrack = peerConnectionFactory?.createAudioTrack("local_audio_${System.currentTimeMillis()}", audioSource)

                        Log.d(TAG, "Local video setup completed")
                    } catch (e: Exception) {
                        Log.e(TAG, "Error in setupLocalVideo handler: ${e.message}", e) } }
            } ?: throw IllegalStateException("EglBase not initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to setup local video: ${e.message}", e) } }
    fun setupRemoteVideo(surfaceView: SurfaceViewRenderer) {
        try {
            Log.d(TAG, "Setting up remote video...")
            rootEglBase?.let { eglBase ->
                mainHandler.post {
                    try {
                        try {
                            surfaceView.release()
                        } catch (e: Exception) {
                            Log.d(TAG, "Remote SurfaceView was not previously initialized")
                        }

                        surfaceView.init(eglBase.eglBaseContext, null)
                        surfaceView.setEnableHardwareScaler(true)
                        Log.d(TAG, "Remote video setup completed")
                    } catch (e: Exception) {
                        Log.e(TAG, "Error in setupRemoteVideo handler: ${e.message}", e) } } }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to setup remote video: ${e.message}", e) } }
    fun toggleAudio(enable: Boolean) {
        try {
            isAudioEnabled = enable
            localAudioTrack?.setEnabled(enable)
            Log.d(TAG, "Audio ${if (enable) "enabled" else "disabled"}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to toggle audio: ${e.message}", e) } }
    fun toggleVideo(enable: Boolean) {
        try {
            isVideoEnabled = enable
            localVideoTrack?.setEnabled(enable)
            if (enable) {
                videoCapturer?.startCapture(640, 480, 30)
            } else {
                videoCapturer?.stopCapture()
            }
            Log.d(TAG, "Video ${if (enable) "enabled" else "disabled"}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to toggle video: ${e.message}", e) } }

    fun switchCamera() {
        try {
            (videoCapturer as? CameraVideoCapturer)?.switchCamera(null)
            Log.d(TAG, "Camera switched")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to switch camera: ${e.message}", e) } }
    private fun createCameraVideoCapturer(): CameraVideoCapturer? {
        return try {
            val enumerator = if (Camera2Enumerator.isSupported(context)) {
                Camera2Enumerator(context)
            } else {
                Camera1Enumerator(true)
            }

            val deviceNames = enumerator.deviceNames
            Log.d(TAG, "Available cameras: ${deviceNames.joinToString()}")

            for (deviceName in deviceNames) {
                if (enumerator.isFrontFacing(deviceName)) {
                    val capturer = enumerator.createCapturer(deviceName, null)
                    if (capturer != null) {
                        Log.d(TAG, "Using front camera: $deviceName")
                        return capturer } } }
            for (deviceName in deviceNames) {
                if (!enumerator.isFrontFacing(deviceName)) {
                    val capturer = enumerator.createCapturer(deviceName, null)
                    if (capturer != null) {
                        Log.d(TAG, "Using back camera: $deviceName")
                        return capturer } } }
            Log.e(TAG, "No camera available")
            null
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create camera capturer: ${e.message}", e)
            null
        }
    }
    fun startCall(
        callId: String,
        receiverPhone: String,
        remoteSurfaceView: SurfaceViewRenderer,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            this.callId = callId
            this.isInitiator = true

            Log.d(TAG, "Starting call with ID: $callId")

            mainHandler.post {
                try {
                    createPeerConnection(remoteSurfaceView)

                    val callData = hashMapOf(
                        "callerId" to "prisoner",
                        "receiverPhone" to receiverPhone,
                        "status" to "calling",
                        "timestamp" to System.currentTimeMillis(),
                        "offer" to null,
                        "answer" to null,
                        "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                        "callType" to "video",
                        "duration" to 0L
                    )

                    db.collection("calls").document(callId).set(callData)
                        .addOnSuccessListener {
                            Log.d(TAG, "Call document created successfully")
                            createOffer(onSuccess, onError)
                            monitorCallStatus(callId)
                        }
                        .addOnFailureListener { e ->
                            Log.e(TAG, "Failed to create call document: ${e.message}")
                            onError("Failed to create call: ${e.message}")
                        }
                } catch (e: Exception) {
                    Log.e(TAG, "Exception in startCall handler: ${e.message}", e)
                    onError("Call initialization failed: ${e.message}") } }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in startCall: ${e.message}", e)
            onError("Call setup failed: ${e.message}") } }
    private fun monitorCallStatus(callId: String) {
        db.collection("calls").document(callId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error monitoring call status: ${error.message}")
                    return@addSnapshotListener
                }

                snapshot?.let { doc ->
                    val status = doc.getString("status")
                    Log.d(TAG, "Call status changed to: $status")

                    when (status) {
                        "rejected" -> {
                            Log.d(TAG, "Call was rejected by receiver")
                            scope.launch {
                                _connectionState.value = "REJECTED" } }
                        "answered" -> {
                            Log.d(TAG, "Call was answered by receiver")
                        }
                        "ended" -> {
                            Log.d(TAG, "Call was ended")
                            scope.launch {
                                _connectionState.value = "ENDED" } } } } } }
    private fun createPeerConnection(remoteSurfaceView: SurfaceViewRenderer) {
        try {
            val iceServers = listOf(
                PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
                PeerConnection.IceServer.builder("turn:openrelay.metered.ca:80")
                    .setUsername("openrelayproject")
                    .setPassword("openrelayproject")
                    .createIceServer(),
                PeerConnection.IceServer.builder("turn:openrelay.metered.ca:443")
                    .setUsername("openrelayproject")
                    .setPassword("openrelayproject")
                    .createIceServer(),
                PeerConnection.IceServer.builder("turn:openrelay.metered.ca:443?transport=tcp")
                    .setUsername("openrelayproject")
                    .setPassword("openrelayproject")
                    .createIceServer()
            )

            val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
                tcpCandidatePolicy = PeerConnection.TcpCandidatePolicy.DISABLED
                bundlePolicy = PeerConnection.BundlePolicy.MAXBUNDLE
                rtcpMuxPolicy = PeerConnection.RtcpMuxPolicy.REQUIRE
                continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
                keyType = PeerConnection.KeyType.ECDSA
                sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            }

            peerConnection = peerConnectionFactory?.createPeerConnection(
                rtcConfig,
                object : PeerConnection.Observer {
                    override fun onSignalingChange(state: PeerConnection.SignalingState?) {
                        Log.d(TAG, "Signaling state: $state")
                    }

                    override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
                        Log.d(TAG, "ICE connection state: $state")
                        scope.launch {
                            _connectionState.value = state?.name ?: "UNKNOWN"
                        }
                    }

                    override fun onConnectionChange(state: PeerConnection.PeerConnectionState?) {
                        Log.d(TAG, "Peer connection state: $state")
                    }

                    override fun onIceCandidate(candidate: IceCandidate?) {
                        candidate?.let { handleIceCandidate(it) }
                    }

                    override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {
                        Log.d(TAG, "ICE candidates removed")
                    }

                    override fun onTrack(rtpTransceiver: RtpTransceiver?) {
                        Log.d(TAG, "Remote track received: ${rtpTransceiver?.mediaType}")
                        rtpTransceiver?.receiver?.track()?.let { track ->
                            when (track.kind()) {
                                "video" -> {
                                    Log.d(TAG, "Remote video track received")
                                    val videoTrack = track as VideoTrack
                                    mainHandler.post {
                                        videoTrack.addSink(remoteSurfaceView)
                                        scope.launch {
                                            _remoteStreamAvailable.value = true } } }
                                "audio" -> {
                                    Log.d(TAG, "Remote audio track received")
                                }
                                else -> {
                                    Log.d(TAG, "Unknown track type: ${track.kind()}") } } } }
                    override fun onAddStream(stream: MediaStream?) {
                        Log.d(TAG, "onAddStream called (deprecated in Unified Plan)")
                        mainHandler.post {
                            stream?.videoTracks?.firstOrNull()?.addSink(remoteSurfaceView)
                            scope.launch {
                                _remoteStreamAvailable.value = true } } }
                    override fun onRemoveStream(stream: MediaStream?) {
                        Log.d(TAG, "Remote stream removed")
                        scope.launch {
                            _remoteStreamAvailable.value = false
                        }
                    }

                    override fun onDataChannel(dataChannel: DataChannel?) {
                        Log.d(TAG, "Data channel: $dataChannel")
                    }

                    override fun onRenegotiationNeeded() {
                        Log.d(TAG, "Renegotiation needed")
                    }

                    override fun onIceConnectionReceivingChange(receiving: Boolean) {
                        Log.d(TAG, "ICE connection receiving change: $receiving")
                    }

                    override fun onIceGatheringChange(newState: PeerConnection.IceGatheringState?) {
                        Log.d(TAG, "ICE gathering state: $newState") } })
            localVideoTrack?.let { videoTrack ->
                val videoSender = peerConnection?.addTrack(videoTrack, listOf("local_stream"))
                Log.d(TAG, "Added local video track to peer connection")
            }

            localAudioTrack?.let { audioTrack ->
                val audioSender = peerConnection?.addTrack(audioTrack, listOf("local_stream"))
                Log.d(TAG, "Added local audio track to peer connection")
            }

            Log.d(TAG, "Peer connection created successfully with Unified Plan")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create peer connection: ${e.message}", e)
            throw e } }
    private fun createOffer(onSuccess: () -> Unit, onError: (String) -> Unit) {
        try {
            Log.d(TAG, "=== CREATING OFFER ===")
            peerConnection?.createOffer(object : SdpObserver {
                override fun onCreateSuccess(sdp: SessionDescription?) {
                    Log.d(TAG, "Offer created successfully")
                    Log.d(TAG, "Offer SDP: ${sdp?.description?.take(200)}...")

                    sdp?.let { sessionDesc ->
                        peerConnection?.setLocalDescription(object : SdpObserver {
                            override fun onSetSuccess() {
                                Log.d(TAG, "Local description set successfully")
                                callId?.let { id ->
                                    Log.d(TAG, "Sending offer to Firebase for callId: $id")

                                    db.collection("calls").document(id)
                                        .update("offer", sessionDesc.description)
                                        .addOnSuccessListener {
                                            Log.d(TAG, "✅ Offer sent to Firebase successfully")
                                            onSuccess()
                                            listenForAnswer()
                                            listenForCandidates()
                                        }
                                        .addOnFailureListener { e ->
                                            Log.e(TAG, "❌ Failed to send offer to Firebase: ${e.message}")
                                            onError("Failed to send offer: ${e.message}") } } }
                            override fun onSetFailure(error: String?) {
                                Log.e(TAG, "❌ Failed to set local description: $error")
                                onError("Failed to set local description: $error")
                            }
                            override fun onCreateSuccess(p0: SessionDescription?) {}
                            override fun onCreateFailure(p0: String?) {}
                        }, sessionDesc) } }
                override fun onSetSuccess() {}
                override fun onCreateFailure(error: String?) {
                    Log.e(TAG, "❌ Failed to create offer: $error")
                    onError("Failed to create offer: $error")
                }
                override fun onSetFailure(p0: String?) {}
            }, MediaConstraints().apply {
                mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"))
            })
        } catch (e: Exception) {
            Log.e(TAG, "❌ Exception in createOffer: ${e.message}", e)
            onError("Failed to create offer: ${e.message}") } }
    private fun listenForAnswer() {
        callId?.let { id ->
            Log.d(TAG, "=== LISTENING FOR ANSWER ===")
            Log.d(TAG, "Listening for answer on callId: $id")

            signalListener = db.collection("calls").document(id)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e(TAG, "❌ Listen for answer failed", error)
                        return@addSnapshotListener
                    }

                    snapshot?.let { doc ->
                        Log.d(TAG, "Call document updated: ${doc.data}")
                        val answer = doc.getString("answer")
                        val status = doc.getString("status")

                        Log.d(TAG, "Answer field: ${if (answer != null) "Present (${answer.take(100)}...)" else "NULL"}")
                        Log.d(TAG, "Status field: $status")

                        if (answer != null && peerConnection?.remoteDescription == null) {
                            Log.d(TAG, "✅ Received answer, setting remote description")
                            val remoteDescription = SessionDescription(SessionDescription.Type.ANSWER, answer)

                            peerConnection?.setRemoteDescription(object : SdpObserver {
                                override fun onSetSuccess() {
                                    Log.d(TAG, "✅ Remote description set successfully - connection should start")
                                }
                                override fun onSetFailure(error: String?) {
                                    Log.e(TAG, "❌ Failed to set remote description: $error")
                                }
                                override fun onCreateSuccess(p0: SessionDescription?) {}
                                override fun onCreateFailure(p0: String?) {}
                            }, remoteDescription)
                        } else if (answer != null) {
                            Log.d(TAG, "Answer already processed or remote description already set") } } } } }
    private fun listenForCandidates() {
        callId?.let { id ->
            Log.d(TAG, "=== LISTENING FOR ICE CANDIDATES ===")
            Log.d(TAG, "Listening for ICE candidates from callee on callId: $id")

            candidateListener = db.collection("calls").document(id)
                .collection("candidates")
                .whereEqualTo("from", "callee")
                .addSnapshotListener { snapshots, error ->
                    if (error != null) {
                        Log.e(TAG, "❌ Listen for candidates failed", error)
                        return@addSnapshotListener
                    }

                    Log.d(TAG, "Candidates query result: ${snapshots?.documents?.size} documents")

                    snapshots?.documentChanges?.forEach { change ->
                        if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                            val data = change.document.data
                            Log.d(TAG, "✅ New ICE candidate received: ${data["candidate"]?.toString()?.take(50)}...")

                            try {
                                val candidate = IceCandidate(
                                    data["sdpMid"] as? String ?: "",
                                    ((data["sdpMLineIndex"] as? Number)?.toInt() ?: 0),
                                    data["candidate"] as? String ?: "")
                                if (candidate.sdp.isNotEmpty()) {
                                    peerConnection?.addIceCandidate(candidate)
                                    Log.d(TAG, "✅ ICE candidate added to peer connection")
                                } else {
                                    Log.w(TAG, "Skipping invalid ICE candidate")
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "❌ Error processing ICE candidate: ${e.message}") } } } } } }
    private fun handleIceCandidate(candidate: IceCandidate) {
        Log.d(TAG, "=== SENDING ICE CANDIDATE ===")
        Log.d(TAG, "Sending ICE candidate: ${candidate.sdp.take(50)}...")
        callId?.let { id ->
            db.collection("calls").document(id)
                .collection("candidates")
                .add(
                    mapOf(
                        "candidate" to candidate.sdp,
                        "sdpMid" to candidate.sdpMid,
                        "sdpMLineIndex" to candidate.sdpMLineIndex,
                        "from" to "caller"))
                .addOnSuccessListener {
                    Log.d(TAG, "✅ ICE candidate sent successfully") }
                .addOnFailureListener { e ->
                    Log.e(TAG, "❌ Failed to send ICE candidate: ${e.message}") } } }
    fun endCall() {
        try {
            callId?.let { id ->
                db.collection("calls").document(id)
                    .update(mapOf(
                        "status" to "ended",
                        "endedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    ))
                    .addOnSuccessListener {
                        Log.d(TAG, "Call ended in Firebase")
                    }
            }
            cleanup()
        } catch (e: Exception) {
            Log.e(TAG, "Error ending call: ${e.message}", e)
        }
    }
    fun cleanup() {
        Log.d(TAG, "Starting cleanup")
        performCompleteCleanup()
        Log.d(TAG, "Cleanup completed") }
    private fun performCompleteCleanup() {
        _connectionState.value = "DISCONNECTED"
        _remoteStreamAvailable.value = false
        try {
            Log.d(TAG, "Starting complete cleanup...")
            signalListener?.remove()
            candidateListener?.remove()
            signalListener = null
            candidateListener = null
            try {
                videoCapturer?.stopCapture()
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping capture: ${e.message}")
            }

            try {
                videoCapturer?.dispose()
            } catch (e: Exception) {
                Log.w(TAG, "Error disposing capturer: ${e.message}")
            }
            videoCapturer = null

            try {
                surfaceTextureHelper?.dispose()
            } catch (e: Exception) {
                Log.w(TAG, "Error disposing surface texture helper: ${e.message}")
            }
            surfaceTextureHelper = null
            try {
                localVideoTrack?.setEnabled(false)
                localVideoTrack?.dispose()
            } catch (e: Exception) {
                Log.w(TAG, "Error disposing video track: ${e.message}")
            }

            try {
                localAudioTrack?.setEnabled(false)
                localAudioTrack?.dispose()
            } catch (e: Exception) {
                Log.w(TAG, "Error disposing audio track: ${e.message}")
            }
            localVideoTrack = null
            localAudioTrack = null

            try {
                peerConnection?.close()
            } catch (e: Exception) {
                Log.w(TAG, "Error closing peer connection: ${e.message}") }
            peerConnection = null
            try {
                peerConnectionFactory?.dispose()
            } catch (e: Exception) {
                Log.w(TAG, "Error disposing peer connection factory: ${e.message}") }
            peerConnectionFactory = null
            try {
                rootEglBase?.release()
            } catch (e: Exception) {
                Log.w(TAG, "Error releasing EglBase: ${e.message}") }
            rootEglBase = null
            callId = null
            isInitiator = false
            isAudioEnabled = true
            isVideoEnabled = true
            isInitialized = false
            _connectionState.value = "DISCONNECTED"
            _remoteStreamAvailable.value = false
            isWebRTCGloballyInitialized = false
            System.gc()
            Thread.sleep(500)
            Log.d(TAG, "Complete cleanup finished successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error during complete cleanup: ${e.message}", e)

            isInitialized = false
            isWebRTCGloballyInitialized = false
            _connectionState.value = "DISCONNECTED"
            _remoteStreamAvailable.value = false } } }