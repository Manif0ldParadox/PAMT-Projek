// HAPUS SEMUA KODE LAMA DI FILE INI DAN GANTI DENGAN KODE DI BAWAH

package com.charichain.app.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.charichain.app.core.UiState
import com.charichain.app.domain.model.Campaign
import com.charichain.app.navigation.Routes
import com.charichain.app.ui.components.CampaignCard
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState

// Anotasi @OptIn dipindahkan ke sini, di atas fungsi yang menggunakannya
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavHostController, vm: HomeViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val refreshing = state is UiState.Loading
    val swipe = rememberSwipeRefreshState(isRefreshing = refreshing)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        vm.load() // initial load saat pertama kali ke Home
    }

    LaunchedEffect(Unit) {
        nav.currentBackStackEntry?.savedStateHandle
            ?.getLiveData<Boolean>("refresh")
            ?.observe(lifecycleOwner) { need ->
                if (need == true) {
                    vm.load()
                    nav.currentBackStackEntry?.savedStateHandle?.remove<Boolean>("refresh")
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Campaigns") },
                actions = {
                    TextButton(onClick = { nav.navigate(Routes.Profile) }) { Text("Profile") }
                }
            )
        }
    ) { p ->
        SwipeRefresh(
            state = swipe,
            onRefresh = { vm.load() },
            modifier = Modifier.fillMaxSize().padding(p)
        ) {
            when (val s = state) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is UiState.Error -> Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Text("Terjadi kesalahan: ${s.message}", color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp)); Button(onClick = { vm.load() }) { Text("Coba lagi") }
                }
                is UiState.Success<*> -> {
                    @Suppress("UNCHECKED_CAST")
                    val items = s.data as List<Campaign>
                    if (items.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Belum ada campaign.") }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(items) { c ->
                                CampaignCard(
                                    item = c,
                                    onClick = { c.id?.let { id -> nav.navigate("campaign/$id") } }
                                )
                            }
                            item { Spacer(Modifier.height(8.dp)) }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}
