package com.fashion.app.ui.screens.profile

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.fashion.app.data.model.Resource
import com.fashion.app.ui.components.FashionButton
import com.fashion.app.ui.theme.FashionRed
import com.fashion.app.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val profileState by viewModel.profile.collectAsStateWithLifecycle()
    val seedState by viewModel.seedState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(seedState) {
        if (seedState is Resource.Success) {
            snackbarHostState.showSnackbar("Database seeded successfully! Restart app to see changes.")
        } else if (seedState is Resource.Error) {
            snackbarHostState.showSnackbar("Seeding failed: ${(seedState as Resource.Error).message}")
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("My Profile") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            // Avatar
            Box(
                modifier = Modifier.size(100.dp).clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val avatarUrl = (profileState as? Resource.Success)?.data?.avatarUrl
                if (!avatarUrl.isNullOrEmpty()) {
                    AsyncImage(model = avatarUrl, contentDescription = "Avatar",
                        modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Surface(color = FashionRed, modifier = Modifier.fillMaxSize()) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }

            when (val state = profileState) {
                is Resource.Success -> {
                    val user = state.data
                    Spacer(Modifier.height(12.dp))
                    Text(user.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text(user.email, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))

                    Spacer(Modifier.height(28.dp))
                    // Info cards
                    ProfileInfoRow(icon = Icons.Default.Person, label = "Full Name", value = user.name)
                    ProfileInfoRow(icon = Icons.Default.Email, label = "Email", value = user.email)
                    if (user.phone.isNotEmpty())
                        ProfileInfoRow(icon = Icons.Default.Phone, label = "Phone", value = user.phone)
                    if (user.address.city.isNotEmpty())
                        ProfileInfoRow(icon = Icons.Default.LocationOn, label = "City", value = user.address.city)
                }
                is Resource.Loading -> {
                    Spacer(Modifier.height(16.dp))
                    CircularProgressIndicator(color = FashionRed)
                }
                is Resource.Error -> {
                    Spacer(Modifier.height(16.dp))
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(Modifier.height(32.dp))
            
            // Seed Button
            OutlinedButton(
                onClick = { viewModel.seedDatabase() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = seedState !is Resource.Loading
            ) {
                if (seedState is Resource.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Seed Database (Add Products)", color = FashionRed)
                }
            }
            
            Spacer(Modifier.height(12.dp))

            FashionButton(
                text = "Logout",
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                FashionButton(text = "Logout", onClick = { viewModel.logout(); onLogout() })
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun ProfileInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = FashionRed, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            }
        }
    }
}
