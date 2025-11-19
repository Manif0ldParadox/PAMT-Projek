// HAPUS SEMUA KODE LAMA DI FILE INI DAN GANTI DENGAN KODE DI BAWAH

package com.charichain.app.ui.screens

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.charichain.app.core.UiState
import com.charichain.app.data.repository.DonationRepositoryRemote
import com.charichain.app.domain.model.Donation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// ViewModel menerima Application melalui konstruktor
class MyDonationsViewModel(application: Application) : ViewModel() {

    // Repository diinisialisasi dengan context dari Application
    private val repo: DonationRepositoryRemote = DonationRepositoryRemote(application)

    private val _state = MutableStateFlow<UiState<List<Donation>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Donation>>> = _state

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                // == PERBAIKAN DI SINI ==
                // Menggunakan 'listMine' sesuai error awal Anda.
                // Ini seharusnya adalah nama fungsi yang benar di dalam DonationRepositoryRemote.
                val list = repo.mine()
                _state.value = UiState.Success(list)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Gagal memuat donasi saya")
            }
        }
    }

    // ViewModel Factory untuk dependency injection Application
    companion object {
        fun Factory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(MyDonationsViewModel::class.java)) {
                        return MyDonationsViewModel(application) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }
    }
}
