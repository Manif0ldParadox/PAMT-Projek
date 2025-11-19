package com.charichain.app.ui.donation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.charichain.app.core.UiState
import com.charichain.app.data.repository.DonationRepositoryRemote
import com.charichain.app.domain.model.Donation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DonationListViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = DonationRepositoryRemote(app.applicationContext)

    private val _state = MutableStateFlow<UiState<List<Donation>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Donation>>> = _state

    fun load() = viewModelScope.launch {
        try {
            _state.value = UiState.Success(repo.mine())
        } catch (e: Exception) {
            _state.value = UiState.Error(e.message ?: "Gagal memuat")
        }
    }

    init { load() }
}
