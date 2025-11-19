package com.charichain.app.ui.donate

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.charichain.app.core.UiState
import com.charichain.app.data.local.TokenDataStore
import com.charichain.app.data.remote.ApiClient
import com.charichain.app.domain.model.CreateDonationReq
import com.charichain.app.domain.model.CreateDonationRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

data class ChargeResult(
    val redirectUrl: String? = null,
    val qrisUrl: String? = null
)

class DonateViewModel(app: Application) : AndroidViewModel(app) {

    private val store = TokenDataStore(app.applicationContext)

    // ApiClient mengembalikan ApiService dengan createDonation(): CreateDonationRes
    private val api by lazy {
        ApiClient.create { runBlocking { store.token.first() } }
    }

    private val _state = MutableStateFlow<UiState<ChargeResult>>(UiState.Idle)
    val state: StateFlow<UiState<ChargeResult>> = _state

    /**
     * Buat donasi baru.
     * @param method salah satu dari: "qris" | "ewallet" | "va"
     */
    fun donate(
        campaignId: Int,
        amount: Long,
        method: String,
        donorName: String,
        donorEmail: String
    ) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val req = CreateDonationReq(
                    campaignId = campaignId,
                    amount = amount,
                    method = method.lowercase(),
                    donorName = donorName,
                    donorEmail = donorEmail
                )

                // Panggil API → dapatkan respons CreateDonationRes
                val res: CreateDonationRes = api.createDonation(req)

                // Ambil URL dari respons
                val redirect = res.redirectUrl
                val qris = res.qrisUrl

                _state.value = UiState.Success(
                    ChargeResult(
                        redirectUrl = redirect,
                        qrisUrl = qris
                    )
                )
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Gagal membuat donasi")
            }
        }
    }

    fun reset() {
        _state.value = UiState.Idle
    }
}
