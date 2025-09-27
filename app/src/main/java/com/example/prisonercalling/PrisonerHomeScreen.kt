package com.example.prisonercalling

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.telecom.TelecomManager
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

@RequiresApi(Build.VERSION_CODES.P)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrisonerHomeScreen(navController: NavHostController, cardNumber: String) {
    var familyMembers by remember { mutableStateOf<List<FamilyMember>>(emptyList()) }
    var prisonerInfo by remember { mutableStateOf<Prisoner?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isCallActive by remember { mutableStateOf(false) }
    var currentCallNumber by remember { mutableStateOf("") }
    var hasPhonePermissions by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    LaunchedEffect(Unit) {
        hasPhonePermissions = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED }
    val phonePermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val callPermissionGranted = permissions[Manifest.permission.CALL_PHONE] == true
        val phoneStatePermissionGranted = permissions[Manifest.permission.READ_PHONE_STATE] == true

        hasPhonePermissions = phoneStatePermissionGranted

        if (callPermissionGranted && currentCallNumber.isNotEmpty()) {
            makePhoneCall(context, currentCallNumber)
            isCallActive = true } }
    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted && currentCallNumber.isNotEmpty()) {
            makePhoneCall(context, currentCallNumber)
            isCallActive = true } }
    DisposableEffect(hasPhonePermissions) {
        if (!hasPhonePermissions) {
            return@DisposableEffect onDispose { }
        }
        val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val phoneStateListener = object : PhoneStateListener() {
            override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                when (state) {
                    TelephonyManager.CALL_STATE_IDLE -> {
                        if (isCallActive) {
                            isCallActive = false
                            currentCallNumber = ""
                        }
                    }
                    TelephonyManager.CALL_STATE_RINGING -> {
                    }
                    TelephonyManager.CALL_STATE_OFFHOOK -> {} } } }
        try {
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE)
        } catch (e: SecurityException) {
            hasPhonePermissions = false }
        onDispose {
            try {
                telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE)
            } catch (e: Exception) { } } }
    LaunchedEffect(isCallActive) {
        if (isCallActive) {
            delay(5 * 60 * 1000)
            if (isCallActive) {
                endCall(context)
                isCallActive = false
                currentCallNumber = "" } } }
    LaunchedEffect(cardNumber) {
        db.collection("prisoners")
            .whereEqualTo("cardNumber", cardNumber)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val prisoner = documents.first().toObject(Prisoner::class.java)
                    prisonerInfo = prisoner

                    val members = mutableListOf<FamilyMember>()
                    if (prisoner.callName1.isNotBlank() && prisoner.callNumber1.isNotBlank()) {
                        members.add(FamilyMember(prisoner.callName1, prisoner.callNumber1))
                    }
                    if (prisoner.callName2.isNotBlank() && prisoner.callNumber2.isNotBlank()) {
                        members.add(FamilyMember(prisoner.callName2, prisoner.callNumber2))
                    }
                    if (prisoner.callName3.isNotBlank() && prisoner.callNumber3.isNotBlank()) {
                        members.add(FamilyMember(prisoner.callName3, prisoner.callNumber3)) }
                    familyMembers = members }
                isLoading = false }
            .addOnFailureListener {
                isLoading = false } }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Welcome ${prisonerInfo?.prisonerName ?: ""}",
                        color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF424242)),
                actions = {
                    IconButton(
                        onClick = {
                            navController.navigate("login_selection") {
                                popUpTo(0) { inclusive = true } } }) {
                        Icon(
                            Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = Color.White) } }) }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator() }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                prisonerInfo?.let { prisoner ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Your Information",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF424242)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("ID: ${prisoner.prisonerId}")
                            Text("Card Number: ${prisoner.cardNumber}")
                            Text("Admission Date: ${prisoner.admissionDate}")
                            Text("Balance: ₹${prisoner.amount}") } } }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Family Members",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF424242))
                Spacer(modifier = Modifier.height(8.dp))
                if (familyMembers.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No family members added yet",
                                color = Color.Gray,
                                textAlign = TextAlign.Center) } }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(familyMembers) { member ->
                            FamilyMemberCard(
                                member = member,
                                onVideoCall = { name, phone ->
                                    navController.navigate("video_call/$cardNumber/$name/$phone")
                                },
                                onVoiceCall = { phone ->
                                    currentCallNumber = phone

                                    val callPermissionGranted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CALL_PHONE
                                    ) == PackageManager.PERMISSION_GRANTED

                                    val phoneStatePermissionGranted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.READ_PHONE_STATE
                                    ) == PackageManager.PERMISSION_GRANTED

                                    when {
                                        callPermissionGranted && phoneStatePermissionGranted -> {
                                            makePhoneCall(context, phone)
                                            isCallActive = true
                                        }
                                        callPermissionGranted && !phoneStatePermissionGranted -> {
                                            phonePermissionsLauncher.launch(
                                                arrayOf(Manifest.permission.READ_PHONE_STATE)
                                            )
                                        }
                                        !callPermissionGranted && phoneStatePermissionGranted -> {
                                            callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                                        }
                                        else -> {
                                            phonePermissionsLauncher.launch(
                                                arrayOf(
                                                    Manifest.permission.CALL_PHONE,
                                                    Manifest.permission.READ_PHONE_STATE)) } } }) } } } } } } }
@Composable
fun FamilyMemberCard(
    member: FamilyMember,
    onVideoCall: (String, String) -> Unit,
    onVoiceCall: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = Color(0xFF424242))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
                Text(
                    text = member.number,
                    color = Color.Gray,
                    fontSize = 14.sp) }
            IconButton(
                onClick = {
                    onVoiceCall(member.number) }) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Voice Call",
                    tint = Color(0xFF2196F3)) }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    onVideoCall(member.name, member.number)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Videocam,
                    contentDescription = "Video Call",
                    tint = Color(0xFF4CAF50)) } } } }
private fun makePhoneCall(context: Context, phoneNumber: String) {
    try {
        val callIntent = Intent(Intent.ACTION_CALL).apply {
            data = Uri.parse("tel:$phoneNumber")
        }
        context.startActivity(callIntent)
    } catch (e: Exception) {
        e.printStackTrace() } }
@RequiresApi(Build.VERSION_CODES.P)
private fun endCall(context: Context) {
    try {
        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ANSWER_PHONE_CALLS
            ) == PackageManager.PERMISSION_GRANTED) {
            telecomManager.endCall() }
    } catch (e: Exception) {
        e.printStackTrace() } }
data class FamilyMember(
    val name: String,
    val number: String
)