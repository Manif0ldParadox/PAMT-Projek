package com.charichain.app.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.charichain.app.data.local.TokenDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUi(
    val name: String = "",
    val email: String = "",
    val role: String = ""
)

class ProfileViewModel(context: Context) : ViewModel() {
    private val store = TokenDataStore(context)

    val ui: StateFlow<ProfileUi> =
        combine(store.name, store.email, store.role) { n, e, r ->
            ProfileUi(n ?: "", e ?: "", r ?: "")
        }.stateIn(viewModelScope, SharingStarted.Eagerly, ProfileUi())

    fun logout(onDone: () -> Unit) = viewModelScope.launch {
        store.clear()
        onDone()
    }
}
