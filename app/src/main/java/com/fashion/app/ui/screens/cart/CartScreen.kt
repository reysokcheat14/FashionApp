package com.fashion.app.ui.screens.cart

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.fashion.app.data.model.Address
import com.fashion.app.data.model.CartItem
import com.fashion.app.data.model.Resource
import com.fashion.app.ui.components.FashionButton
import com.fashion.app.ui.theme.FashionRed
import com.fashion.app.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onBack: () -> Unit,
    onOrderPlaced: () -> Unit,
    viewModel: CartViewModel = hiltViewModel()
) {
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val total by viewModel.totalAmount.collectAsStateWithLifecycle()
    val orderState by viewModel.orderState.collectAsStateWithLifecycle()
    var showCheckout by remember { mutableStateOf(false) }

    LaunchedEffect(orderState) {
        if (orderState is Resource.Success) {
            viewModel.resetOrderState()
            onOrderPlaced()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Cart") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        if (cartItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.onSurface.copy(0.3f))
                    Spacer(Modifier.height(16.dp))
                    Text("Your cart is empty", style = MaterialTheme.typography.headlineMedium)
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(cartItems, key = { it.id }) { item ->
                        CartItemCard(
                            item = item,
                            onQuantityIncrease = { viewModel.updateQuantity(item.id, item.quantity + 1) },
                            onQuantityDecrease = { viewModel.updateQuantity(item.id, item.quantity - 1) },
                            onRemove = { viewModel.removeItem(item.id) }
                        )
                    }
                }
                // Order summary
                Surface(tonalElevation = 4.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total:", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("$${"%.2f".format(total)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = FashionRed)
                        }
                        Spacer(Modifier.height(12.dp))
                        FashionButton(
                            text = "Proceed to Checkout",
                            onClick = { showCheckout = true },
                            modifier = Modifier.fillMaxWidth(),
                            isLoading = orderState is Resource.Loading
                        )
                    }
                }
            }
        }
    }

    if (showCheckout) {
        CheckoutDialog(
            total = total,
            onConfirm = { method, address ->
                showCheckout = false
                viewModel.placeOrder(method, address)
            },
            onDismiss = { showCheckout = false }
        )
    }
}

@Composable
fun CartItemCard(item: CartItem, onQuantityIncrease: () -> Unit, onQuantityDecrease: () -> Unit, onRemove: () -> Unit) {
    Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (item.size.isNotEmpty()) Text("Size: ${item.size}", style = MaterialTheme.typography.bodyMedium)
                if (item.color.isNotEmpty()) Text("Color: ${item.color}", style = MaterialTheme.typography.bodyMedium)
                Text("$${"%.2f".format(item.subtotal)}", color = FashionRed, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onRemove) { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onQuantityDecrease, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Remove, null) }
                    Text("${item.quantity}", modifier = Modifier.padding(horizontal = 6.dp))
                    IconButton(onClick = onQuantityIncrease, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Add, null) }
                }
            }
        }
    }
}

@Composable
fun CheckoutDialog(total: Double, onConfirm: (String, Address) -> Unit, onDismiss: () -> Unit) {
    var paymentMethod by remember { mutableStateOf("Cash on Delivery") }
    var street by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Checkout", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Total: $${"%.2f".format(total)}", fontWeight = FontWeight.Bold, color = FashionRed)
                OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("Street Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth())
                Text("Payment Method:", fontWeight = FontWeight.SemiBold)
                listOf("Cash on Delivery", "Online Payment").forEach { method ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = paymentMethod == method, onClick = { paymentMethod = method })
                        Text(method)
                    }
                }
            }
        },
        confirmButton = {
            FashionButton(text = "Place Order", onClick = {
                onConfirm(paymentMethod, Address(street = street, city = city))
            })
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
