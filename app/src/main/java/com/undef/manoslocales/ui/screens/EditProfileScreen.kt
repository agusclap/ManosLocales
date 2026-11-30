package com.undef.manoslocales.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.undef.manoslocales.ui.database.User
import com.undef.manoslocales.ui.database.UserViewModel
import com.undef.manoslocales.ui.dataclasses.CATEGORIES
import com.undef.manoslocales.ui.dataclasses.normalizeCategory
import com.undef.manoslocales.R
import androidx.compose.ui.res.stringArrayResource
import com.undef.manoslocales.ui.dataclasses.toSearchKey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavHostController,
    userViewModel: UserViewModel
) {
    val context = LocalContext.current

    var user by remember { mutableStateOf<User?>(null) }
    var nombre by remember { mutableStateOf(TextFieldValue("")) }
    var apellido by remember { mutableStateOf(TextFieldValue("")) }
    var telefono by remember { mutableStateOf(TextFieldValue("")) }
    var ciudad by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var profileImageUrl by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showDropdown by remember { mutableStateOf(false) }
    var showProvinces by remember { mutableStateOf(false) }
    val provincias = stringArrayResource(R.array.provincias)
    var isUploading by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            isUploading = true
            userViewModel.uploadUserProfileImage(uri) { uploadedUrl ->
                isUploading = false
                if (uploadedUrl != null) {
                    profileImageUrl = uploadedUrl
                } else {
                    selectedImageUri = null
                    Toast.makeText(context, "Error al subir imagen", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun updateLocation() {
        val onError = {
            Toast.makeText(context, "No se pudo obtener la ubicación", Toast.LENGTH_SHORT).show()
        }
        val granted = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            .any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
        if (!granted) return onError()

        LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    user = user?.copy(lat = loc.latitude, lng = loc.longitude)
                    Toast.makeText(context, "Ubicación lista, tocá Guardar cambios", Toast.LENGTH_SHORT).show()
                } else {
                    onError()
                }
            }
            .addOnFailureListener { onError() }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { updateLocation() }

    LaunchedEffect(Unit) {
        userViewModel.fetchUserInfo { fetchedUser ->
            user = fetchedUser
            fetchedUser?.let {
                nombre = TextFieldValue(it.nombre)
                apellido = TextFieldValue(it.apellido)
                telefono = TextFieldValue(it.phone)
                val savedCity = it.city.orEmpty()
                ciudad = provincias.firstOrNull { p -> p.toSearchKey() == savedCity.toSearchKey() } ?: savedCity
                categoria = normalizeCategory(it.categoria.orEmpty())
                profileImageUrl = it.profileImageUrl
            }
        }
    }

    Scaffold(
        containerColor = Color(0xff3E2C1C)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = selectedImageUri ?: profileImageUrl,
                contentDescription = "Foto de perfil",
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(Color.Gray)
                    .clickable(enabled = !isUploading) {
                        imagePickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentScale = ContentScale.Crop
            )

            if (isUploading) {
                Spacer(modifier = Modifier.height(8.dp))
                CircularProgressIndicator(color = Color(0xFFFEFAE0))
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre", color = Color(0xFFFEFAE0)) },
                modifier = Modifier.fillMaxWidth(),
                colors = profileFieldColors()
            )

            Spacer(modifier = Modifier.height(12.dp))
            TextField(
                value = apellido,
                onValueChange = { apellido = it },
                label = { Text("Apellido", color = Color(0xFFFEFAE0)) },
                modifier = Modifier.fillMaxWidth(),
                colors = profileFieldColors()
            )

            Spacer(modifier = Modifier.height(12.dp))
            TextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono", color = Color(0xFFFEFAE0)) },
                modifier = Modifier.fillMaxWidth(),
                colors = profileFieldColors()
            )

            Spacer(modifier = Modifier.height(12.dp))
            ExposedDropdownMenuBox(
                expanded = showProvinces,
                onExpandedChange = { showProvinces = !showProvinces }
            ) {
                TextField(
                    value = ciudad,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Provincia", color = Color(0xFFFEFAE0)) },
                    trailingIcon = {
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Color.White)
                    },
                    modifier = Modifier
                        .menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    colors = profileFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = showProvinces,
                    onDismissRequest = { showProvinces = false }
                ) {
                    provincias.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                ciudad = option
                                showProvinces = false
                            }
                        )
                    }
                }
            }

            if (user?.role == "provider") {
                Spacer(modifier = Modifier.height(12.dp))
                ExposedDropdownMenuBox(
                    expanded = showDropdown,
                    onExpandedChange = { showDropdown = !showDropdown }
                ) {
                    TextField(
                        value = categoria,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Rubro", color = Color(0xFFFEFAE0)) },
                        trailingIcon = {
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Color.White)
                        },
                        modifier = Modifier
                            .menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                            colors = profileFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = showDropdown,
                        onDismissRequest = { showDropdown = false }
                    ) {
                        CATEGORIES.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    categoria = option
                                    showDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (user?.role == "provider") {
                Button(
                    onClick = {
                        locationPermissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xffFEFAE0)),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Actualizar ubicación", color = Color.Black)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = {
                    user?.let {
                        val updated = it.copy(
                            nombre = nombre.text,
                            apellido = apellido.text,
                            phone = telefono.text,
                            city = ciudad.trim().lowercase(),
                            categoria = categoria,
                            profileImageUrl = profileImageUrl
                        )
                        isSaving = true
                        userViewModel.updateUserProfile(updated) { success ->
                            isSaving = false
                            if (success) {
                                navController.popBackStack()
                            } else {
                                Toast.makeText(context, "Error al guardar los cambios", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                enabled = user != null && !isUploading && !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xffFEFAE0)),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Guardar cambios", color = Color.Black)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { navController.popBackStack() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xffFEFAE0)),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Cancelar", color = Color.Black)
            }
        }
    }
}

@Composable
private fun profileFieldColors() = TextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = Color(0xFFFEFAE0),
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    focusedLabelColor = Color(0xFFFEFAE0),
    unfocusedLabelColor = Color.LightGray,
    focusedContainerColor = Color(0xFF5C4033),
    unfocusedContainerColor = Color(0xFF5C4033)
)
