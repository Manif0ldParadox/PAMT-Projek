@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.charichain.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.charichain.app.core.UiState
import com.charichain.app.navigation.Routes
import com.charichain.app.ui.campaign.CampaignFormViewModel

@Composable
fun CampaignFormScreen(
    nav: NavHostController,
    isEdit: Boolean,
    editingId: Int? = null,
    vm: CampaignFormViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val form by vm.form.collectAsState()

    // Load data kalau edit
    LaunchedEffect(isEdit, editingId) {
        if (isEdit && editingId != null) vm.loadForEdit(editingId)
    }

    val saving = state is UiState.Loading

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (isEdit) "Edit Campaign" else "Buat Campaign") }) }
    ) { p ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(p)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = form.title,
                onValueChange = vm::setTitle,
                label = { Text("Judul") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.description,
                onValueChange = vm::setDescription,
                label = { Text("Deskripsi") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            OutlinedTextField(
                value = form.imageUrl ?: "",
                onValueChange = vm::setImageUrl,
                label = { Text("Image URL (boleh kosong)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = (form.goalAmount.takeIf { it > 0 }?.toString() ?: ""),
                onValueChange = vm::setGoalText,
                label = { Text("Target Dana (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    vm.save {
                        // 1) set flag refresh di entry Home
                        kotlin.runCatching {
                            val homeEntry = nav.getBackStackEntry(Routes.Home)
                            homeEntry.savedStateHandle.set("refresh", true)
                        }
                        // 2) navigasi ke Home, bersihkan tumpukan ke Home
                        nav.navigate(Routes.Home) {
                            popUpTo(Routes.Home) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                enabled = !saving && form.title.isNotBlank() && form.goalAmount > 0L,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when {
                        saving -> "Menyimpan..."
                        isEdit -> "Update"
                        else -> "Create"
                    }
                )
            }

            if (state is UiState.Error) {
                Text(
                    text = (state as UiState.Error).message,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
