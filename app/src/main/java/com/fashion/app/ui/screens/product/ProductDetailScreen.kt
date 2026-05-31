package com.fashion.app.ui.screens.product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.fashion.app.data.model.Resource
import com.fashion.app.ui.components.ErrorMessage
import com.fashion.app.ui.components.FashionButton
import com.fashion.app.ui.components.LoadingIndicator
import com.fashion.app.ui.theme.FashionRed
import com.fashion.app.viewmodel.ProductDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    viewModel: ProductDetailViewModel = hiltViewModel()
) {
    val productState by viewModel.product.collectAsStateWithLifecycle()
    val selectedSize by viewModel.selectedSize.collectAsStateWithLifecycle()
    val selectedColor by viewModel.selectedColor.collectAsStateWithLifecycle()
    val isWishlisted by viewModel.isWishlisted.collectAsStateWithLifecycle()
    val cartMessage by viewModel.cartMessage.collectAsStateWithLifecycle()

    LaunchedEffect(productId) { viewModel.loadProduct(productId) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(cartMessage) {
        cartMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearCartMessage() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Product Details") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = { viewModel.toggleWishlist() }) {
                        Icon(
                            if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            "Wishlist",
                            tint = if (isWishlisted) FashionRed else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onCartClick) { Icon(Icons.Default.ShoppingCart, "Cart") }
                }
            )
        }
    ) { padding ->
        when (val state = productState) {
            is Resource.Loading -> LoadingIndicator()
            is Resource.Error -> ErrorMessage(state.message, onRetry = { viewModel.loadProduct(productId) })
            is Resource.Success -> {
                val p = state.data
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    AsyncImage(
                        model = p.imageUrl,
                        contentDescription = p.name,
                        modifier = Modifier.fillMaxWidth().height(320.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(p.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        }
                        Text(p.brand, color = MaterialTheme.colorScheme.onSurface.copy(0.6f), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("$${p.price}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = FashionRed)
                            if (p.originalPrice > p.price) {
                                Text("$${p.originalPrice}", style = MaterialTheme.typography.bodyLarge,
                                    textDecoration = TextDecoration.LineThrough,
                                    color = MaterialTheme.colorScheme.onSurface.copy(0.4f))
                                Surface(color = FashionRed.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp)) {
                                    Text("-${p.discountPercent}%", color = FashionRed,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                        // Sizes
                        if (p.sizes.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text("Select Size", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                p.sizes.forEach { size ->
                                    FilterChip(
                                        selected = selectedSize == size,
                                        onClick = { viewModel.selectSize(size) },
                                        label = { Text(size) }
                                    )
                                }
                            }
                        }
                        // Colors
                        if (p.colors.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text("Select Color", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                p.colors.forEach { color ->
                                    FilterChip(
                                        selected = selectedColor == color,
                                        onClick = { viewModel.selectColor(color) },
                                        label = { Text(color) }
                                    )
                                }
                            }
                        }
                        // Description
                        Spacer(Modifier.height(12.dp))
                        Text("Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(p.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(0.8f))

                        Spacer(Modifier.height(24.dp))
                        FashionButton(text = "Add to Cart", onClick = { viewModel.addToCart() }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { viewModel.addToCart(); onCartClick() }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) {
                            Text("Buy Now", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
