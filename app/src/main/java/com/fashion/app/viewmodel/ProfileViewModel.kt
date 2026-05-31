package com.fashion.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fashion.app.data.model.Resource
import com.fashion.app.data.model.User
import com.fashion.app.data.repository.AuthRepository
import com.fashion.app.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _profile = MutableStateFlow<Resource<User>>(Resource.Loading)
    val profile: StateFlow<Resource<User>> = _profile

    private val _seedState = MutableStateFlow<Resource<Unit>?>(null)
    val seedState: StateFlow<Resource<Unit>?> = _seedState

    init { loadProfile() }

    private fun loadProfile() {
        viewModelScope.launch {
            _profile.value = Resource.Loading
            _profile.value = authRepository.getProfile()
        }
    }

    fun seedDatabase() {
        viewModelScope.launch {
            _seedState.value = Resource.Loading
            _seedState.value = productRepository.seedDatabase()
        }
    }

    fun logout() = authRepository.logout()
}
