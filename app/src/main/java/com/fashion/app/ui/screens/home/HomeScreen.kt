package com.fashion.app.ui.screens.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fashion.app.data.model.Resource
import com.fashion.app.ui.components.ErrorMessage
import com.fashion.app.ui.components.LoadingIndicator
import com.fashion.app.ui.components.ProductCard
import com.fashion.app.ui.theme.FashionRed
import com.fashion.app.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onProductClick: (String) -> Unit,
    onCartClick: () -> Unit,
    onWishlistClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onProfileClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val featured by viewModel.featuredProducts.collectAsStateWithLifecycle()
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val wishlistedIds by viewModel.wishlistedIds.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("FASHION", fontWeight = FontWeight.ExtraBold, color = FashionRed, fontSize = 22.sp)
                },
                actions = {
                    IconButton(onClick = onWishlistClick) { Icon(Icons.Default.Favorite, "Wishlist") }
                    IconButton(onClick = onCartClick) { Icon(Icons.Default.ShoppingCart, "Cart") }
                    IconButton(onClick = onProfileClick) { Icon(Icons.Default.Person, "Profile") }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.ShoppingCart, null) }, label = { Text("Cart") }, selected = false, onClick = onCartClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Favorite, null) }, label = { Text("Wishlist") }, selected = false, onClick = onWishlistClick)
                NavigationBarItem(icon = { Icon(Icons.Default.List, null) }, label = { Text("Orders") }, selected = false, onClick = onOrdersClick)
                NavigationBarItem(icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") }, selected = false, onClick = onProfileClick)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text("Search products...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = MaterialTheme.shapes.large,
                singleLine = true
            )

            // Categories
            when (val cats = categories) {
                is Resource.Success -> {
                    val scrollState = rememberScrollState()
                    Row(modifier = Modifier.horizontalScroll(scrollState).padding(horizontal = 12.dp, vertical = 4.dp)) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { viewModel.selectCategory(null) },
                            label = { Text("All") },
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        cats.data.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat.name,
                                onClick = { viewModel.selectCategory(cat.name) },
                                label = { Text(cat.name) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
                else -> {}
            }

            // Featured section
            if (selectedCategory == null && searchQuery.isEmpty()) {
                when (val feat = featured) {
                    is Resource.Success -> if (feat.data.isNotEmpty()) {
                        Text("Featured", style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(feat.data) { product ->
                                ProductCard(
                                    product = product,
                                    isWishlisted = product.id in wishlistedIds,
                                    onWishlistToggle = { viewModel.toggleWishlist(product) },
                                    onClick = { onProductClick(product.id) }
                                )
                            }
                        }
                    }
                    else -> {}
                }
            }

            // All products grid
            Text("Products", style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp))

            when (val prods = products) {
                is Resource.Loading -> LoadingIndicator()
                is Resource.Error -> ErrorMessage(prods.message, onRetry = { viewModel.loadProducts() })
                is Resource.Success -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(prods.data) { product ->
                            ProductCard(
                                product = product,
                                isWishlisted = product.id in wishlistedIds,
                                onWishlistToggle = { viewModel.toggleWishlist(product) },
                                onClick = { onProductClick(product.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
