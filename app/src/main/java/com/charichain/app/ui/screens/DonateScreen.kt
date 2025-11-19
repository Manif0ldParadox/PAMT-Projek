
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.charichain.app.ui.screens

import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth // Ditambahkan
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions // Import ini akan digunakan
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.charichain.app.core.UiState
import com.charichain.app.ui.donate.ChargeResult
import com.charichain.app.ui.donate.DonateViewModel

@Composable
fun DonateScreen(
    nav: NavHostController,
    id: String,
    vm: DonateViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by vm.state.collectAsState()

    var amountText by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("qris") } // "qris" | "ewallet" | "va"
    var donorName by remember { mutableStateOf("Donatur") }
    var donorEmail by remember { mutableStateOf("donor@example.com") }

    LaunchedEffect(state) {
        val s = state
        if (s is UiState.Success<ChargeResult>) {
            val url = s.data.redirectUrl ?: s.data.qrisUrl
            if (!url.isNullOrBlank()) {
                CustomTabsIntent.Builder().build()
                    .launchUrl(context, Uri.parse(url))
            }
            vm.reset()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Donasi") },
                navigationIcon = { TextButton(onClick = { nav.popBackStack() }) { Text("Back") } }
            )
        }
    ) { p ->
        Column(
            Modifier.fillMaxSize().padding(p).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter(Char::isDigit) },
                label = { Text("Nominal (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth() // DIGANTI
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = method == "qris", onClick = { method = "qris" }, label = { Text("QRIS") })
                FilterChip(selected = method == "ewallet", onClick = { method = "ewallet" }, label = { Text("E-Wallet") })
                FilterChip(selected = method == "va", onClick = { method = "va" }, label = { Text("Transfer Bank") })
            }

            OutlinedTextField(
                value = donorName, onValueChange = { donorName = it },
                label = { Text("Nama") },
                modifier = Modifier.fillMaxWidth() // DIGANTI
            )
            OutlinedTextField(
                value = donorEmail, onValueChange = { donorEmail = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth() // DIGANTI
            )

            val loading = state is UiState.Loading
            Button(
                onClick = {
                    val amount = amountText.toLongOrNull() ?: 0L
                    if (amount > 0L) {
                        vm.donate(
                            campaignId = id.toIntOrNull() ?: 0,
                            amount = amount,
                            method = method,
                            donorName = donorName.trim(),
                            donorEmail = donorEmail.trim()
                        )
                    }
                },
                enabled = !loading && (amountText.toLongOrNull() ?: 0L) > 0L,
                modifier = Modifier.fillMaxWidth() // Ditambahkan agar tombolnya lebar
            ) { Text(if (loading) "Memproses..." else "Kirim Donasi") }

            if (state is UiState.Error) {
                Text((state as UiState.Error).message, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
