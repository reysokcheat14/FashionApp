package com.fashion.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fashion.app.data.model.Category
import com.fashion.app.data.model.Product
import com.fashion.app.data.model.Resource
import com.fashion.app.data.repository.RemoteProductRepository
import com.fashion.app.data.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: RemoteProductRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {

    private val _featuredProducts = MutableStateFlow<Resource<List<Product>>>(Resource.Loading)
    val featuredProducts: StateFlow<Resource<List<Product>>> = _featuredProducts

    private val _allProducts = MutableStateFlow<Resource<List<Product>>>(Resource.Loading)
    val allProducts: StateFlow<Resource<List<Product>>> = _allProducts

    private val _categories = MutableStateFlow<Resource<List<Category>>>(Resource.Loading)
    val categories: StateFlow<Resource<List<Category>>> = _categories

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _wishlistedIds = MutableStateFlow<Set<String>>(emptySet())
    val wishlistedIds: StateFlow<Set<String>> = _wishlistedIds

    init {
        loadData()
        observeWishlist()
    }

    private fun loadData() {
        viewModelScope.launch {
            // FakeStoreAPI doesn't have a "featured" endpoint, so we'll just take the first 5
            val result = productRepository.getProducts()
            if (result is Resource.Success) {
                _featuredProducts.value = Resource.Success(result.data.take(5))
            } else {
                _featuredProducts.value = result
            }
            
            _categories.value = productRepository.getCategories()
            loadProducts()
        }
    }

    private fun observeWishlist() {
        viewModelScope.launch {
            wishlistRepository.getWishlistItems().collect { items ->
                _wishlistedIds.value = items.map { it.productId }.toSet()
            }
        }
    }

    fun loadProducts(category: String? = _selectedCategory.value) {
        viewModelScope.launch {
            _allProducts.value = Resource.Loading
            val result = if (category == null) {
                productRepository.getProducts()
            } else {
                productRepository.getProductsByCategory(category)
            }

            if (result is Resource.Success) {
                var list = result.data
                if (_searchQuery.value.isNotEmpty()) {
                    val q = _searchQuery.value.lowercase()
                    list = list.filter { it.name.lowercase().contains(q) }
                }
                _allProducts.value = Resource.Success(list)
            } else {
                _allProducts.value = result
            }
        }
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
        loadProducts(category)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        loadProducts()
    }

    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            val isWishlisted = product.id in _wishlistedIds.value
            if (isWishlisted) {
                wishlistRepository.removeFromWishlist(product.id)
            } else {
                wishlistRepository.addToWishlist(
                    com.fashion.app.data.model.WishlistItem(
                        productId = product.id,
                        name = product.name,
                        imageUrl = product.imageUrl,
                        price = product.price,
                        originalPrice = product.originalPrice
                    )
                )
            }
        }
    }
}
