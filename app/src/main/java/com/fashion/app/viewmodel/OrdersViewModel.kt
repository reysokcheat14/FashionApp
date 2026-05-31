package com.fashion.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fashion.app.data.model.Order
import com.fashion.app.data.model.Resource
import com.fashion.app.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _orders = MutableStateFlow<Resource<List<Order>>>(Resource.Loading)
    val orders: StateFlow<Resource<List<Order>>> = _orders

    init { loadOrders() }

    fun loadOrders() {
        viewModelScope.launch {
            _orders.value = Resource.Loading
            _orders.value = orderRepository.getMyOrders()
        }
    }
}
