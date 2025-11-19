package com.charichain.app.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.charichain.app.core.UiState
import com.charichain.app.data.local.TokenDataStore
import com.charichain.app.data.remote.ApiClient
import com.charichain.app.domain.model.auth.LoginReq
import com.charichain.app.domain.model.auth.RegisterReq
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val store = TokenDataStore(app.applicationContext)
    private val api = ApiClient.create { null }   // login/register belum butuh token

    private val _state = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val state: StateFlow<UiState<Unit>> = _state

    fun login(email: String, password: String) = viewModelScope.launch {
        _state.value = UiState.Loading
        try {
            val res = api.login(LoginReq(email, password))
            store.saveToken(res.token)
            store.saveUser(
                name = res.user.name,
                email = res.user.email,
                role = res.user.role
            )
            _state.value = UiState.Success(Unit)
        } catch (e: Exception) {
            _state.value = UiState.Error(e.message ?: "Login gagal")
        }
    }

    fun register(name: String, email: String, password: String) = viewModelScope.launch {
        _state.value = UiState.Loading
        try {
            val res = api.register(RegisterReq(name, email, password))
            store.saveToken(res.token)
            store.saveUser(res.user.name, res.user.email, res.user.role)
            _state.value = UiState.Success(Unit)
        } catch (e: Exception) {
            _state.value = UiState.Error(e.message ?: "Register gagal")
        }
    }

    companion object {
        fun Factory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                        return AuthViewModel(application) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }
    }
}
