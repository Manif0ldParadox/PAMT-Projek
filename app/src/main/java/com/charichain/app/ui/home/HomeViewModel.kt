package com.charichain.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.charichain.app.core.UiState
import com.charichain.app.data.repository.CampaignRepository
import com.charichain.app.domain.model.Campaign
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = CampaignRepository(app.applicationContext)

    private val _state = MutableStateFlow<UiState<List<Campaign>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Campaign>>> = _state

    init { load() }

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val data = repo.getActiveCampaigns()
                _state.value = UiState.Success(data)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Gagal memuat")
            }
        }
    }
}
