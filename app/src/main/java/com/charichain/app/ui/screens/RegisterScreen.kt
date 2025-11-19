// HAPUS SEMUA KODE LAMA DI FILE INI DAN GANTI DENGAN KODE DI BAWAH

package com.charichain.app.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.charichain.app.core.UiState
import com.charichain.app.navigation.Routes
import com.charichain.app.ui.auth.AuthViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    nav: NavHostController,
    // == PERBAIKAN DI SINI ==
    // Menggunakan ViewModel Factory untuk membuat AuthViewModel
    vm: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(
            LocalContext.current.applicationContext as Application
        )
    )
) {
    val state by vm.state.collectAsState()
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Daftar") }) }) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { scope.launch { vm.register(name.trim(), email.trim(), password.trim()) } },
                modifier = Modifier.fillMaxWidth(),
                enabled = state !is UiState.Loading
            ) {
                Text(if (state is UiState.Loading) "Memproses..." else "Daftar")
            }

            Spacer(Modifier.height(10.dp))
            TextButton(onClick = { nav.navigate(Routes.Login) { popUpTo(Routes.Register) { inclusive = true } } }) {
                Text("Sudah punya akun? Masuk")
            }

            when (val s = state) {
                is UiState.Error -> Text(
                    "Gagal: ${s.message}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp)
                )
                is UiState.Success -> {
                    // Jika sukses, langsung arahkan ke Home
                    LaunchedEffect(Unit) {
                        nav.navigate(Routes.Home) {
                            popUpTo(Routes.Register) { inclusive = true }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}
