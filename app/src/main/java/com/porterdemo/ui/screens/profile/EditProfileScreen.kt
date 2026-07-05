package com.porterdemo.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.porterdemo.ui.components.*
import com.porterdemo.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by profileViewModel.uiState.collectAsState()
    val user = uiState.user

    var name by remember { mutableStateOf(user?.name ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var vehicleType by remember { mutableStateOf(user?.vehicleType ?: "") }
    var vehicleNumber by remember { mutableStateOf(user?.vehicleNumber ?: "") }
    var licenseNumber by remember { mutableStateOf(user?.licenseNumber ?: "") }
    var expanded by remember { mutableStateOf(false) }
    val vehicleTypes = listOf("Bike", "Auto", "Car", "Mini Truck", "Truck")

    LaunchedEffect(user) {
        user?.let {
            name = it.name
            email = it.email
            vehicleType = it.vehicleType
            vehicleNumber = it.vehicleNumber
            licenseNumber = it.licenseNumber
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            profileViewModel.clearSaved()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            PorterTopBar(
                title = "Edit Profile",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Profile Picture
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = name.firstOrNull()?.uppercase() ?: "D",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    FloatingActionButton(
                        onClick = { /* Pick image */ },
                        modifier = Modifier.size(32.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Change Photo",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Personal Info Section
            Text(
                text = "Personal Information",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Full Name") },
                leadingIcon = {
                    Icon(Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.primary)
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email Address") },
                leadingIcon = {
                    Icon(Icons.Filled.Email, null, tint = MaterialTheme.colorScheme.primary)
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = user?.phone ?: "",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Phone Number") },
                leadingIcon = {
                    Icon(Icons.Filled.Phone, null, tint = MaterialTheme.colorScheme.primary)
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                readOnly = true,
                enabled = false
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Vehicle Info Section
            Text(
                text = "Vehicle Information",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = vehicleType,
                    onValueChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    readOnly = true,
                    label = { Text("Vehicle Type") },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.DirectionsBike, null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                    },
                    shape = RoundedCornerShape(14.dp)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    vehicleTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                vehicleType = type
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = vehicleNumber,
                onValueChange = { vehicleNumber = it.uppercase() },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Vehicle Number") },
                leadingIcon = {
                    Icon(Icons.Filled.Pin, null, tint = MaterialTheme.colorScheme.primary)
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = licenseNumber,
                onValueChange = { licenseNumber = it.uppercase() },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("License Number") },
                leadingIcon = {
                    Icon(Icons.Filled.Badge, null, tint = MaterialTheme.colorScheme.primary)
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            PorterPrimaryButton(
                text = "Save Changes",
                onClick = {
                    profileViewModel.updateProfile(name, email, vehicleType, vehicleNumber)
                },
                isLoading = uiState.isLoading,
                enabled = name.isNotEmpty(),
                leadingIcon = Icons.Filled.Save
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}