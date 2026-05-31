package com.fashion.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fashion.app.data.model.Resource
import com.fashion.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<Unit>?>(null)
    val loginState: StateFlow<Resource<Unit>?> = _loginState

    private val _registerState = MutableStateFlow<Resource<Unit>?>(null)
    val registerState: StateFlow<Resource<Unit>?> = _registerState

    val isLoggedIn = MutableStateFlow(authRepository.isLoggedIn)

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = Resource.Loading
            val result = authRepository.login(email, password)
            _loginState.value = when (result) {
                is Resource.Success -> { isLoggedIn.value = true; Resource.Success(Unit) }
                is Resource.Error -> Resource.Error(result.message)
                else -> Resource.Error("Unknown error")
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _registerState.value = Resource.Loading
            val result = authRepository.register(name, email, password)
            _registerState.value = when (result) {
                is Resource.Success -> { isLoggedIn.value = true; Resource.Success(Unit) }
                is Resource.Error -> Resource.Error(result.message)
                else -> Resource.Error("Unknown error")
            }
        }
    }

    fun logout() {
        authRepository.logout()
        isLoggedIn.value = false
    }

    fun resetLoginState() { _loginState.value = null }
    fun resetRegisterState() { _registerState.value = null }
}
