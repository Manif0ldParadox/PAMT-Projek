@file:OptIn(ExperimentalMaterial3Api::class)
package com.charichain.app.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.charichain.app.navigation.Routes
import com.charichain.app.ui.profile.ProfileViewModel

@Composable
fun ProfileScreen(nav: NavHostController, context: Context = LocalContext.current) {
    val vm = remember { ProfileViewModel(context) }
    val ui by vm.ui.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Profile") }) }) { p ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(p)
                .padding(20.dp)
        ) {
            Text("Nama", style = MaterialTheme.typography.labelSmall)
            Text(ui.name.ifBlank { "-" }, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(12.dp))

            Text("Email", style = MaterialTheme.typography.labelSmall)
            Text(ui.email.ifBlank { "-" }, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(12.dp))

            Text("Role", style = MaterialTheme.typography.labelSmall)
            Text(ui.role.ifBlank { "-" }, style = MaterialTheme.typography.bodyLarge)

            // ✅ Tombol Riwayat Donasi
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { nav.navigate(Routes.MyDonations) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Riwayat Donasi Saya")
            }

            // ✅ Tampilkan tombol Buat Campaign Baru untuk ADMIN
            if (ui.role == "ADMIN") {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { nav.navigate("campaign_form?edit=false&id=-1") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Buat Campaign Baru")
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    vm.logout {
                        nav.navigate(Routes.Login) {
                            popUpTo(Routes.Home) { inclusive = true }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Logout")
            }
        }
    }
}
