package com.fashion.app.ui.screens.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fashion.app.data.model.Resource
import com.fashion.app.ui.components.FashionButton
import com.fashion.app.ui.components.FashionTextField
import com.fashion.app.ui.theme.FashionRed
import com.fashion.app.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val registerState by viewModel.registerState.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    LaunchedEffect(registerState) {
        when (registerState) {
            is Resource.Success -> { viewModel.resetRegisterState(); onRegisterSuccess() }
            is Resource.Error -> { errorMsg = (registerState as Resource.Error).message }
            else -> {}
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("FASHION", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = FashionRed)
        Text("Create Account", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 28.dp))

        FashionTextField(value = name, onValueChange = { name = it }, label = "Full Name",
            leadingIcon = { Icon(Icons.Default.Person, null) }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        FashionTextField(value = email, onValueChange = { email = it }, label = "Email",
            leadingIcon = { Icon(Icons.Default.Email, null) }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        FashionTextField(value = password, onValueChange = { password = it }, label = "Password",
            isPassword = true, leadingIcon = { Icon(Icons.Default.Lock, null) }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        FashionTextField(value = confirm, onValueChange = { confirm = it }, label = "Confirm Password",
            isPassword = true, leadingIcon = { Icon(Icons.Default.Lock, null) }, modifier = Modifier.fillMaxWidth())

        if (errorMsg.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(24.dp))
        FashionButton(
            text = "Register",
            onClick = {
                if (password != confirm) { errorMsg = "Passwords do not match"; return@FashionButton }
                viewModel.register(name, email, password)
            },
            modifier = Modifier.fillMaxWidth(),
            isLoading = registerState is Resource.Loading
        )
        Spacer(Modifier.height(16.dp))
        Row {
            Text("Already have an account? ")
            Text("Login", color = FashionRed, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToLogin() })
        }
    }
}
