package com.fashion.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fashion.app.data.model.CartItem
import com.fashion.app.data.model.Product
import com.fashion.app.data.model.Resource
import com.fashion.app.data.model.WishlistItem
import com.fashion.app.data.repository.CartRepository
import com.fashion.app.data.repository.RemoteProductRepository
import com.fashion.app.data.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: RemoteProductRepository,
    private val cartRepository: CartRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {

    private val _product = MutableStateFlow<Resource<Product>>(Resource.Loading)
    val product: StateFlow<Resource<Product>> = _product

    private val _selectedSize = MutableStateFlow("")
    val selectedSize: StateFlow<String> = _selectedSize

    private val _selectedColor = MutableStateFlow("")
    val selectedColor: StateFlow<String> = _selectedColor

    private val _isWishlisted = MutableStateFlow(false)
    val isWishlisted: StateFlow<Boolean> = _isWishlisted

    private val _cartMessage = MutableStateFlow<String?>(null)
    val cartMessage: StateFlow<String?> = _cartMessage

    fun loadProduct(productId: String) {
        viewModelScope.launch {
            _product.value = Resource.Loading
            _product.value = productRepository.getProductById(productId)
            _isWishlisted.value = wishlistRepository.isInWishlist(productId)
        }
    }

    fun selectSize(size: String) { _selectedSize.value = size }
    fun selectColor(color: String) { _selectedColor.value = color }

    fun addToCart() {
        val p = (_product.value as? Resource.Success)?.data ?: return
        viewModelScope.launch {
            val item = CartItem(
                productId = p.id,
                name = p.name,
                imageUrl = p.imageUrl,
                price = p.price,
                size = _selectedSize.value,
                color = _selectedColor.value,
                quantity = 1
            )
            val result = cartRepository.addToCart(item)
            _cartMessage.value = if (result is Resource.Success) "Added to cart!" else "Failed to add to cart"
        }
    }

    fun toggleWishlist() {
        val p = (_product.value as? Resource.Success)?.data ?: return
        viewModelScope.launch {
            if (_isWishlisted.value) {
                wishlistRepository.removeFromWishlist(p.id)
                _isWishlisted.value = false
            } else {
                wishlistRepository.addToWishlist(
                    WishlistItem(productId = p.id, name = p.name, imageUrl = p.imageUrl, price = p.price, originalPrice = p.originalPrice)
                )
                _isWishlisted.value = true
            }
        }
    }

    fun clearCartMessage() { _cartMessage.value = null }
}
