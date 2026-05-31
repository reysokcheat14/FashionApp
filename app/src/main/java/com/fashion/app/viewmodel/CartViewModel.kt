package com.fashion.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fashion.app.data.model.CartItem
import com.fashion.app.data.model.Order
import com.fashion.app.data.model.Resource
import com.fashion.app.data.repository.CartRepository
import com.fashion.app.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    val cartItems: StateFlow<List<CartItem>> = cartRepository.getCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalAmount: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.subtotal }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartCount: StateFlow<Int> = cartItems.map { it.sumOf { item -> item.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _orderState = MutableStateFlow<Resource<String>?>(null)
    val orderState: StateFlow<Resource<String>?> = _orderState

    fun updateQuantity(itemId: String, quantity: Int) {
        viewModelScope.launch { cartRepository.updateQuantity(itemId, quantity) }
    }

    fun removeItem(itemId: String) {
        viewModelScope.launch { cartRepository.removeFromCart(itemId) }
    }

    fun placeOrder(paymentMethod: String, address: com.fashion.app.data.model.Address) {
        viewModelScope.launch {
            _orderState.value = Resource.Loading
            val order = Order(
                items = cartItems.value,
                totalAmount = totalAmount.value,
                shippingAddress = address,
                paymentMethod = paymentMethod
            )
            val result = orderRepository.placeOrder(order)
            if (result is Resource.Success) {
                cartRepository.clearCart()
            }
            _orderState.value = result
        }
    }

    fun resetOrderState() { _orderState.value = null }
}
