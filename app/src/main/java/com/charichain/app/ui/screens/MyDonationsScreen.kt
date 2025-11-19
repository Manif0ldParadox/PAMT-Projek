// HAPUS SEMUA KODE LAMA DI FILE INI DAN GANTI DENGAN KODE DI BAWAH

package com.charichain.app.ui.screens

import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.charichain.app.core.UiState
import com.charichain.app.domain.model.Donation
import com.charichain.app.ui.screens.MyDonationsViewModel // Ganti import ke MyDonationsViewModel
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import android.app.Application

// Tambahkan anotasi @OptIn di sini untuk mengatasi error pada TopAppBar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDonationsScreen(
    nav: NavHostController,
    // Kita akan perbaiki cara pembuatan ViewModel ini di langkah selanjutnya,
    // untuk sementara, kita perbaiki error kompilasi dulu.
    vm: MyDonationsViewModel = viewModel(
        factory = MyDonationsViewModel.Factory(
            LocalContext.current.applicationContext as Application
        )
    )
) {
    val state by vm.state.collectAsState()
    val refreshing = state is UiState.Loading
    val swipe = rememberSwipeRefreshState(isRefreshing = refreshing)
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.load()
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Donasi Saya") }) }) { p ->
        SwipeRefresh(
            state = swipe,
            onRefresh = { vm.load() },
            modifier = Modifier
                .fillMaxSize()
                .padding(p)
        ) {
            when (val s = state) {
                is UiState.Loading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                is UiState.Error -> Column(
                    Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp)); Button(onClick = { vm.load() }) { Text("Coba lagi") }
                }

                is UiState.Success<*> -> {
                    @Suppress("UNCHECKED_CAST")
                    val data = s.data as List<Donation>
                    if (data.isEmpty()) {
                        Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) { Text("Belum ada donasi.") }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(data) { d ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Rp %,d".format(d.amount).replace(',', '.'),
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(d.createdAt ?: "-", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            d.paymentStatus ?: "PENDING",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        if (!d.chainTxHash.isNullOrBlank()) {
                                            Spacer(Modifier.height(6.dp))
                                            TextButton(onClick = {
                                                val url = "https://amoy.polygonscan.com/tx/${d.chainTxHash}"
                                                CustomTabsIntent.Builder().build()
                                                    .launchUrl(context, Uri.parse(url))
                                            }) { Text("Lihat di Explorer") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {}
            }
        }
    }
}
