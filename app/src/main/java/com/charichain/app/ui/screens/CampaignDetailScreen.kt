// HAPUS SEMUA KODE LAMA DI FILE INI DAN GANTI DENGAN KODE DI BAWAH

@file:OptIn(ExperimentalMaterial3Api::class)

package com.charichain.app.ui.screens

import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.charichain.app.core.UiState
import com.charichain.app.data.local.TokenDataStore
import com.charichain.app.data.repository.CampaignRepository
import com.charichain.app.domain.model.Donation
import com.charichain.app.ui.campaigndetail.CampaignDetailViewModel
import kotlinx.coroutines.launch
import kotlin.math.min

@Composable
fun CampaignDetailScreen(nav: NavHostController, id: String) {
    val vm: CampaignDetailViewModel = viewModel()
    val state by vm.state.collectAsState()

    // Ambil role (fallback USER)
    val role by TokenDataStore(LocalContext.current).role.collectAsState(initial = "USER")
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { CampaignRepository(ctx) }
    val snackbarHostState = remember { SnackbarHostState() }

    // sesuai instruksi
    var showConfirm by remember { mutableStateOf(false) }

    // load pertama kali
    LaunchedEffect(id) { id.toIntOrNull()?.let { vm.load(it) } }

    // Auto refresh ketika kembali dari DonateScreen
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, id) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) id.toIntOrNull()?.let { vm.load(it) }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detail Campaign") },
                navigationIcon = { TextButton(onClick = { nav.navigateUp() }) { Text("Back") } },
                actions = {
                    if (role == "ADMIN") {
                        val s = state
                        if (s is UiState.Success && s.data.campaign != null) {
                            val campaign = s.data.campaign

                            // Edit — aman untuk id nullable
                            TextButton(onClick = {
                                campaign.id?.let { cid ->
                                    nav.navigate("campaign_form?edit=true&id=$cid")
                                }
                            }) { Text("Edit") }

                            // Delete — buka dialog konfirmasi
                            TextButton(onClick = { showConfirm = true }) { Text("Delete") }

                            // Dialog konfirmasi delete — aman terhadap id nullable
                            if (showConfirm) {
                                AlertDialog(
                                    onDismissRequest = { showConfirm = false },
                                    title = { Text("Hapus Campaign") },
                                    text = { Text("Yakin ingin menghapus campaign ini?") },
                                    confirmButton = {
                                        TextButton(onClick = {
                                            showConfirm = false
                                            campaign.id?.let { cid ->
                                                scope.launch {
                                                    try {
                                                        repo.delete(cid)
                                                        nav.previousBackStackEntry?.savedStateHandle?.set("refresh", true)
                                                        nav.popBackStack()
                                                    } catch (e: Exception) {
                                                        snackbarHostState.showSnackbar("Gagal delete: ${e.message}")
                                                    }
                                                }
                                            }
                                        }) { Text("Hapus") }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showConfirm = false }) { Text("Batal") }
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { p ->
        Box(Modifier.fillMaxSize().padding(p)) {
            when (val s = state) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is UiState.Error -> Column(Modifier.padding(16.dp)) {
                    Text("Gagal memuat: ${s.message}")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { id.toIntOrNull()?.let { vm.load(it) } }) { Text("Coba lagi") }
                }
                is UiState.Success -> {
                    // Render hanya saat campaign non-null
                    val campaign = s.data.campaign
                    if (campaign == null) {
                        Text("Campaign tidak ditemukan", modifier = Modifier.padding(16.dp))
                    } else {
                        val progress = min(
                            1f,
                            (campaign.collectedAmount ?: 0L).toFloat() / (campaign.goalAmount ?: 1L).toFloat()
                        )

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                AsyncImage(
                                    model = campaign.imageUrl,
                                    contentDescription = campaign.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(campaign.title, style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(4.dp))
                                Text(campaign.description)

                                Spacer(Modifier.height(12.dp))
                                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(4.dp))

                                val collected = (campaign.collectedAmount ?: 0L).toInt()
                                val goal = (campaign.goalAmount ?: 0L).toInt()
                                Text("Terkumpul: Rp${formatRp(collected)} / Rp${formatRp(goal)}")

                                Spacer(Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        // == PERBAIKAN DI SINI ==
                                        // Kita membuat rute navigasi secara manual sebagai string.
                                        // Pastikan rute ini cocok dengan yang ada di NavGraph Anda.
                                        id.toIntOrNull()?.let { cid ->
                                            nav.navigate("donate/$cid")
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Donasi Sekarang") }
                            }

                            item { Divider() }
                            item { Text("Riwayat Donasi", style = MaterialTheme.typography.titleMedium) }

                            items(s.data.donations) { d: Donation ->
                                DonationRow(d)
                            }

                            item { Spacer(Modifier.height(16.dp)) }
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun DonationRow(d: Donation) {
    val statusColor = when ((d.paymentStatus ?: "PENDING").uppercase()) {
        "PENDING" -> Color(0xFF9E9E9E)
        "SETTLEMENT", "SUCCESS" -> Color(0xFF2E7D32)
        "FAILURE", "DENY", "CANCEL", "EXPIRE" -> Color(0xFFC62828)
        "REFUND", "CHALLENGE" -> Color(0xFFEF6C00)
        else -> Color.Unspecified
    }

    val ctx = LocalContext.current

    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text("Rp${formatRp(d.amount.toInt())}", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(2.dp))
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(d.createdAt ?: "-", style = MaterialTheme.typography.bodySmall)
            Text(d.paymentStatus ?: "PENDING", color = statusColor, style = MaterialTheme.typography.labelLarge)
        }

        // Sesuai pola instruksi: tampilkan tombol Explorer jika ada txHash
        if (!d.chainTxHash.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = {
                val url = "https://amoy.polygonscan.com/tx/${d.chainTxHash}"
                CustomTabsIntent.Builder().build()
                    .launchUrl(ctx, Uri.parse(url))
            }) {
                Text("Lihat di Explorer")
            }
        }
    }
}

private fun formatRp(n: Int) = "%,d".format(n).replace(',', '.')
