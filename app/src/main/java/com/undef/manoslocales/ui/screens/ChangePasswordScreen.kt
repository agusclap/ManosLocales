package com.undef.manoslocales.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.undef.manoslocales.ui.database.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(
    navController: NavHostController,
    userViewModel: UserViewModel
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color(0xff3E2C1C),
        topBar = {
            TopAppBar(
                title = { Text("Cambiar Contraseña", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF3E2C1C))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val textFieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = Color(0xffFEFAE0),
                unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                focusedBorderColor = Color(0xffFEFAE0),
                unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                cursorColor = Color(0xffFEFAE0)
            )

            OutlinedTextField(
                value = currentPassword,
                onValueChange = { currentPassword = it },
                label = { Text("Contraseña actual") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("Nueva contraseña") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirmar nueva contraseña") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                colors = textFieldColors
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (errorMessage != null) {
                Text(errorMessage ?: "", color = Color.Red)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (successMessage != null) {
                Text(successMessage ?: "", color = Color.Green)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    errorMessage = null
                    successMessage = null

                    when {
                        currentPassword.isBlank() || newPassword.isBlank() || confirmPassword.isBlank() ->
                            errorMessage = "Todos los campos son obligatorios"
                        newPassword != confirmPassword ->
                            errorMessage = "Las nuevas contraseñas no coinciden"
                        else -> {
                            isLoading = true
                            userViewModel.changePassword(currentPassword, newPassword) { success, error ->
                                isLoading = false
                                if (success) {
                                    successMessage = "Contraseña actualizada con éxito"
                                    currentPassword = ""
                                    newPassword = ""
                                    confirmPassword = ""
                                } else {
                                    errorMessage = error ?: "Error desconocido"
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xffFEFAE0),
                    contentColor = Color(0xff3E2C1C)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xff3E2C1C))
                } else {
                    Text("Cambiar contraseña", color = Color(0xff3E2C1C))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = {
                errorMessage = null
                successMessage = null

                val auth = FirebaseAuth.getInstance()
                val email = auth.currentUser?.email
                if (email == null) {
                    errorMessage = "Usuario no autenticado"
                } else {
                    auth.sendPasswordResetEmail(email)
                        .addOnSuccessListener {
                            successMessage = "Te enviamos un email a $email para restablecer la contraseña"
                        }
                        .addOnFailureListener { e ->
                            errorMessage = e.message ?: "Error enviando email"
                        }
                }
            }) {
                Text("¿Olvidaste tu contraseña?", color = Color.White)
            }
        }
    }
}
