package com.example.prisonercalling

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavHostController
import com.google.firebase.firestore.FirebaseFirestore
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PrisonerData {
    var prisonerId: String = ""
    var prisonerName: String = ""
    var fatherHusbandName: String = ""
    var motherName: String = ""
    var gender: String = ""
    var age: String = ""
    var idProof: String = ""
    var idNumber: String = ""
    var admissionDate: String = ""
    var religion: String = ""
    var nationality: String = ""
    var state: String = ""
    var district: String = ""
    var address: String = ""
    var identificationMark: String = ""
    var cardNumber: String = ""
    var rfid: String = ""
    var amount: String = ""
    var callNumber1: String = ""
    var callName1: String = ""
    var callNumber2: String = ""
    var callName2: String = ""
    var callNumber3: String = ""
    var callName3: String = ""
    var prisonerImage: String = ""
}
@Composable
fun AddPrisonerScreen1(navController: NavHostController) {
    var prisonerId by remember { mutableStateOf(PrisonerData.prisonerId) }
    var prisonerName by remember { mutableStateOf(PrisonerData.prisonerName) }
    var fatherHusbandName by remember { mutableStateOf(PrisonerData.fatherHusbandName) }
    var motherName by remember { mutableStateOf(PrisonerData.motherName) }
    var gender by remember { mutableStateOf(PrisonerData.gender) }
    var age by remember { mutableStateOf(PrisonerData.age) }
    var idProof by remember { mutableStateOf(PrisonerData.idProof) }
    var idNumber by remember { mutableStateOf(PrisonerData.idNumber) }
    var admissionDate by remember { mutableStateOf(PrisonerData.admissionDate) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Add Prisoner - Page 1/3",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp))
        OutlinedTextField(
            value = prisonerId,
            onValueChange = { prisonerId = it },
            label = { Text("Prisoner ID") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = prisonerName,
            onValueChange = { prisonerName = it },
            label = { Text("Prisoner Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )
        OutlinedTextField(
            value = fatherHusbandName,
            onValueChange = { fatherHusbandName = it },
            label = { Text("Father/Husband Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = motherName,
            onValueChange = { motherName = it },
            label = { Text("Mother Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = gender,
            onValueChange = { gender = it },
            label = { Text("Gender") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text("Age") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = idProof,
            onValueChange = { idProof = it },
            label = { Text("ID Proof") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = idNumber,
            onValueChange = { idNumber = it },
            label = { Text("ID Number") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = admissionDate,
            onValueChange = { admissionDate = it },
            label = { Text("Admission Date (DD/MM/YYYY)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        Button(
            onClick = {
                PrisonerData.prisonerId = prisonerId
                PrisonerData.prisonerName = prisonerName
                PrisonerData.fatherHusbandName = fatherHusbandName
                PrisonerData.motherName = motherName
                PrisonerData.gender = gender
                PrisonerData.age = age
                PrisonerData.idProof = idProof
                PrisonerData.idNumber = idNumber
                PrisonerData.admissionDate = admissionDate
                navController.navigate("add_prisoner_2") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)) {
            Text("Next") } } }

@Composable
fun AddPrisonerScreen2(navController: NavHostController) {
    var religion by remember { mutableStateOf(PrisonerData.religion) }
    var nationality by remember { mutableStateOf(PrisonerData.nationality) }
    var state by remember { mutableStateOf(PrisonerData.state) }
    var district by remember { mutableStateOf(PrisonerData.district) }
    var address by remember { mutableStateOf(PrisonerData.address) }
    var identificationMark by remember { mutableStateOf(PrisonerData.identificationMark) }
    val context = LocalContext.current
    var capturedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        if (PrisonerData.prisonerImage.isNotEmpty()) {
            capturedImageBitmap = base64ToBitmap(PrisonerData.prisonerImage) } }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && imageUri != null) {
            try {
                recycleOldBitmap(capturedImageBitmap)
                val contentResolver = context.contentResolver
                val inputStream = contentResolver.openInputStream(imageUri!!)
                if (inputStream != null) {
                    val options = BitmapFactory.Options().apply {
                        inJustDecodeBounds = true }
                    BitmapFactory.decodeStream(inputStream, null, options)
                    inputStream.close()

                    options.inSampleSize = calculateInSampleSize(options, 800, 600)
                    options.inJustDecodeBounds = false
                    options.inPreferredConfig = Bitmap.Config.RGB_565
                    val newInputStream = contentResolver.openInputStream(imageUri!!)
                    val bitmap = BitmapFactory.decodeStream(newInputStream, null, options)
                    newInputStream?.close()

                    if (bitmap != null) {
                        capturedImageBitmap = bitmap
                        PrisonerData.prisonerImage = bitmapToBase64(bitmap)
                        showError = false
                        errorMessage = ""
                    } else {
                        errorMessage = "Failed to decode image"
                        showError = true }
                } else {
                    errorMessage = "Could not access image file"
                    showError = true }
            } catch (e: OutOfMemoryError) {
                recycleOldBitmap(capturedImageBitmap)
                capturedImageBitmap = null
                System.gc()
                errorMessage = "Image too large. Please try again."
                showError = true
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = "Error loading image: ${e.message}"
                showError = true
            } finally {
                try {
                    imageUri?.let { uri ->
                        val file = File(context.cacheDir, uri.lastPathSegment ?: "")
                        if (file.exists()) {
                            file.delete() } }
                } catch (e: Exception) { } }
        } else {
            errorMessage = if (!success) "Photo capture cancelled" else "No image captured"
            showError = true } }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                imageUri = createImageUri(context)
                imageUri?.let { cameraLauncher.launch(it) }
            } catch (e: Exception) {
                errorMessage = "Failed to create image file: ${e.message}"
                showError = true
            }
        } else {
            errorMessage = "Camera permission is required to take photos"
            showError = true } }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())) {
        Text(
            text = "Add Prisoner - Page 2/3",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp))
        OutlinedTextField(
            value = religion,
            onValueChange = { religion = it },
            label = { Text("Religion") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = nationality,
            onValueChange = { nationality = it },
            label = { Text("Nationality") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = state,
            onValueChange = { state = it },
            label = { Text("State") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = district,
            onValueChange = { district = it },
            label = { Text("District") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Address") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            maxLines = 3)
        OutlinedTextField(
            value = identificationMark,
            onValueChange = { identificationMark = it },
            label = { Text("Identification Mark") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Prisoner Photo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp))
                capturedImageBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Captured prisoner photo",
                        modifier = Modifier
                            .size(200.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop)
                    Spacer(modifier = Modifier.height(8.dp)) }
                Button(
                    onClick = {
                        showError = false
                        errorMessage = ""

                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasPermission) {
                            try {
                                val newImageUri = createImageUri(context)
                                if (newImageUri != null) {
                                    imageUri = newImageUri
                                    cameraLauncher.launch(newImageUri)
                                } else {
                                    errorMessage = "Failed to create image file"
                                    showError = true
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                errorMessage = "Camera setup failed: ${e.message}"
                                showError = true
                            }
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA) } },
                    modifier = Modifier.fillMaxWidth()) {
                    Text(if (capturedImageBitmap != null) "Retake Photo" else "Capture Photo")
                } } }
        if (showError) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    text = errorMessage,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer) } }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)) {
                Text("Back") }
            Button(
                onClick = {
                    PrisonerData.religion = religion
                    PrisonerData.nationality = nationality
                    PrisonerData.state = state
                    PrisonerData.district = district
                    PrisonerData.address = address
                    PrisonerData.identificationMark = identificationMark
                    navController.navigate("add_prisoner_3") },
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)) {
                Text("Next") } } }
    DisposableEffect(Unit) {
        onDispose {
            recycleOldBitmap(capturedImageBitmap) } } }
@Composable
fun AddPrisonerScreen3(navController: NavHostController) {
    var cardNumber by remember { mutableStateOf(PrisonerData.cardNumber) }
    var rfid by remember { mutableStateOf(PrisonerData.rfid) }
    var amount by remember { mutableStateOf(PrisonerData.amount) }
    var callNumber1 by remember { mutableStateOf(PrisonerData.callNumber1) }
    var callName1 by remember { mutableStateOf(PrisonerData.callName1) }
    var callNumber2 by remember { mutableStateOf(PrisonerData.callNumber2) }
    var callName2 by remember { mutableStateOf(PrisonerData.callName2) }
    var callNumber3 by remember { mutableStateOf(PrisonerData.callNumber3) }
    var callName3 by remember { mutableStateOf(PrisonerData.callName3) }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    val db = FirebaseFirestore.getInstance()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())) {
        Text(
            text = "Add Prisoner - Page 3/3",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp))
        OutlinedTextField(
            value = cardNumber,
            onValueChange = { cardNumber = it },
            label = { Text("Card Number") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = rfid,
            onValueChange = { rfid = it },
            label = { Text("RFID") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Emergency Contacts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 12.dp))
                Text(
                    text = "Contact 1:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 4.dp))
                OutlinedTextField(
                    value = callName1,
                    onValueChange = { callName1 = it },
                    label = { Text("Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp))
                OutlinedTextField(
                    value = callNumber1,
                    onValueChange = { callNumber1 = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Contact 2:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                OutlinedTextField(
                    value = callName2,
                    onValueChange = { callName2 = it },
                    label = { Text("Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                )
                OutlinedTextField(
                    value = callNumber2,
                    onValueChange = { callNumber2 = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Contact 3:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                OutlinedTextField(
                    value = callName3,
                    onValueChange = { callName3 = it },
                    label = { Text("Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp))
                OutlinedTextField(
                    value = callNumber3,
                    onValueChange = { callNumber3 = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)) } }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                enabled = !isLoading) {
                Text("Back") }
            Button(
                onClick = {
                    isLoading = true
                    val prisoner = hashMapOf(
                        "prisonerId" to PrisonerData.prisonerId,
                        "prisonerName" to PrisonerData.prisonerName,
                        "fatherHusbandName" to PrisonerData.fatherHusbandName,
                        "motherName" to PrisonerData.motherName,
                        "gender" to PrisonerData.gender,
                        "age" to (PrisonerData.age.toIntOrNull() ?: 0),
                        "idProof" to PrisonerData.idProof,
                        "idNumber" to PrisonerData.idNumber,
                        "admissionDate" to PrisonerData.admissionDate,
                        "religion" to PrisonerData.religion,
                        "nationality" to PrisonerData.nationality,
                        "state" to PrisonerData.state,
                        "district" to PrisonerData.district,
                        "address" to PrisonerData.address,
                        "identificationMark" to PrisonerData.identificationMark,
                        "cardNumber" to cardNumber,
                        "rfid" to rfid,
                        "amount" to (amount.toLongOrNull() ?: 0L),
                        "callNumber1" to callNumber1,
                        "callName1" to callName1,
                        "callNumber2" to callNumber2,
                        "callName2" to callName2,
                        "callNumber3" to callNumber3,
                        "callName3" to callName3,
                        "prisonerImage" to PrisonerData.prisonerImage,
                        "createdAt" to System.currentTimeMillis())
                    db.collection("prisoners")
                        .add(prisoner)
                        .addOnSuccessListener { documentReference ->
                            val receivers = mutableListOf<HashMap<String, Any>>()
                            if (callNumber1.isNotEmpty()) {
                                receivers.add(hashMapOf(
                                    "prisonerCardNumber" to cardNumber,
                                    "prisonerName" to PrisonerData.prisonerName,
                                    "receiverName" to callName1,
                                    "phoneNumber" to callNumber1,
                                    "prisonerDocId" to documentReference.id)) }
                            if (callNumber2.isNotEmpty()) {
                                receivers.add(hashMapOf(
                                    "prisonerCardNumber" to cardNumber,
                                    "prisonerName" to PrisonerData.prisonerName,
                                    "receiverName" to callName2,
                                    "phoneNumber" to callNumber2,
                                    "prisonerDocId" to documentReference.id)) }
                            if (callNumber3.isNotEmpty()) {
                                receivers.add(hashMapOf(
                                    "prisonerCardNumber" to cardNumber,
                                    "prisonerName" to PrisonerData.prisonerName,
                                    "receiverName" to callName3,
                                    "phoneNumber" to callNumber3,
                                    "prisonerDocId" to documentReference.id)) }
                            receivers.forEach { receiver ->
                                db.collection("receivers").add(receiver) }
                            isLoading = false
                            message = "Prisoner added successfully!"
                            showSuccess = true
                            clearPrisonerData() }
                        .addOnFailureListener { exception ->
                            isLoading = false
                            message = "Failed to add prisoner: ${exception.message}"
                            showSuccess = false } },
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
                enabled = !isLoading) {
                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Saving...") }
                } else {
                    Text("Save") } } }
        if (message.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (showSuccess)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    text = message,
                    modifier = Modifier.padding(16.dp),
                    color = if (showSuccess)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium) }
            if (showSuccess) {
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(2000)
                    navController.popBackStack()
                    navController.popBackStack()
                    navController.popBackStack() } } } } }
private fun createImageUri(context: Context): Uri? {
    return try {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "prisoner_${timeStamp}.jpg"
        val imageFile = File(context.cacheDir, imageFileName)
        FileProvider.getUriForFile(
            context,
            "com.example.prisonercalling.fileprovider",
            imageFile)
    } catch (e: Exception) {
        e.printStackTrace()
        null } }
private fun bitmapToBase64(bitmap: Bitmap): String {
    return try {
        val scaledBitmap = scaleBitmapIfNeeded(bitmap, 800, 800)
        val byteArrayOutputStream = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        if (scaledBitmap != bitmap) {
            scaledBitmap.recycle() }
        Base64.encodeToString(byteArray, Base64.NO_WRAP)
    } catch (e: Exception) {
        e.printStackTrace()
        "" } }
private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= maxWidth && height <= maxHeight) {
        return bitmap }
    val ratio = Math.min(maxWidth.toFloat() / width, maxHeight.toFloat() / height)
    val newWidth = Math.round(width * ratio)
    val newHeight = Math.round(height * ratio)
    return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true) }
private fun base64ToBitmap(base64String: String): Bitmap? {
    return try {
        if (base64String.isEmpty()) return null
        val decodedBytes = Base64.decode(base64String, Base64.NO_WRAP)
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size, options)
        options.inSampleSize = calculateInSampleSize(options, 400, 400)
        options.inJustDecodeBounds = false
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size, options)
    } catch (e: Exception) {
        e.printStackTrace()
        null } }
private fun recycleOldBitmap(currentBitmap: Bitmap?) {
    try {
        currentBitmap?.let { bitmap ->
            if (!bitmap.isRecycled) {
                bitmap.recycle() } }
    } catch (e: Exception) { } }
private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
    val height = options.outHeight
    val width = options.outWidth
    var inSampleSize = 1
    if (height > reqHeight || width > reqWidth) {
        val halfHeight = height / 2
        val halfWidth = width / 2
        while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
            inSampleSize *= 2 } }
    return inSampleSize
}
private fun clearPrisonerData() {
    PrisonerData.prisonerId = ""
    PrisonerData.prisonerName = ""
    PrisonerData.fatherHusbandName = ""
    PrisonerData.motherName = ""
    PrisonerData.gender = ""
    PrisonerData.age = ""
    PrisonerData.idProof = ""
    PrisonerData.idNumber = ""
    PrisonerData.admissionDate = ""
    PrisonerData.religion = ""
    PrisonerData.nationality = ""
    PrisonerData.state = ""
    PrisonerData.district = ""
    PrisonerData.address = ""
    PrisonerData.identificationMark = ""
    PrisonerData.cardNumber = ""
    PrisonerData.rfid = ""
    PrisonerData.amount = ""
    PrisonerData.callNumber1 = ""
    PrisonerData.callName1 = ""
    PrisonerData.callNumber2 = ""
    PrisonerData.callName2 = ""
    PrisonerData.callNumber3 = ""
    PrisonerData.callName3 = ""
    PrisonerData.prisonerImage = ""
}