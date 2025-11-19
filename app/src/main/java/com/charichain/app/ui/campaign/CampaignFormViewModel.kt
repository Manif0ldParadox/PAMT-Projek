package com.charichain.app.ui.campaign

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.charichain.app.core.UiState
import com.charichain.app.data.repository.CampaignRepository
import com.charichain.app.domain.model.Campaign
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CampaignFormViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = CampaignRepository(app.applicationContext)

    private val _state = MutableStateFlow<UiState<Campaign>>(UiState.Idle)
    val state: StateFlow<UiState<Campaign>> = _state

    // ⬇️ id nullable, goalAmount Long, imageUrl nullable
    private val _form = MutableStateFlow(
        Campaign(
            id = null,
            title = "",
            description = "",
            imageUrl = null,
            goalAmount = 0L,
            collectedAmount = 0L
        )
    )
    val form: StateFlow<Campaign> = _form

    fun setTitle(v: String) = _form.update { it.copy(title = v) }
    fun setDescription(v: String) = _form.update { it.copy(description = v) }
    fun setImageUrl(v: String) = _form.update { it.copy(imageUrl = v.ifBlank { null }) }
    fun setGoalText(v: String) =
        _form.update { it.copy(goalAmount = v.filter(Char::isDigit).toLongOrNull() ?: 0L) }

    fun loadForEdit(id: Int) = viewModelScope.launch {
        _state.value = UiState.Loading
        try {
            val c = repo.getById(id)!!
            _form.value = c
            _state.value = UiState.Success(c)
        } catch (e: Exception) {
            _state.value = UiState.Error(e.message ?: "Gagal memuat campaign")
        }
    }

    fun save(onDone: () -> Unit) = viewModelScope.launch {
        val c = _form.value
        _state.value = UiState.Loading
        try {
            if (c.id == null) repo.create(c) else repo.update(c.id, c)
            _state.value = UiState.Success(c)
            onDone()
        } catch (e: Exception) {
            _state.value = UiState.Error(e.message ?: "Gagal menyimpan")
        }
    }
}
