package com.charichain.app.ui.campaigndetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.charichain.app.core.UiState
import com.charichain.app.data.remote.ApiClient
import com.charichain.app.domain.model.Campaign
import com.charichain.app.domain.model.Donation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CampaignDetailUi(
    val campaign: Campaign? = null,
    val donations: List<Donation> = emptyList()
)

class CampaignDetailViewModel : ViewModel() {
    private val api = ApiClient.create()

    private val _state = MutableStateFlow<UiState<CampaignDetailUi>>(UiState.Loading)
    val state: StateFlow<UiState<CampaignDetailUi>> = _state

    fun load(id: Int) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val c = api.getCampaign(id)
                val d = api.getDonationsByCampaign(id)
                _state.value = UiState.Success(CampaignDetailUi(campaign = c, donations = d))
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Gagal memuat detail")
            }
        }
    }
}

