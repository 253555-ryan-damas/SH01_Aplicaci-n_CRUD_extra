package com.example.skateshop.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skateshop.data.model.ProductoSkate
import com.example.skateshop.presentation.viewmodels.SkateUiState
import com.example.skateshop.presentation.viewmodels.SkateViewModel
import java.util.Locale

private val PRODUCT_CATEGORIES = listOf("Todos", "Tabla", "Ruedas", "Trucks", "Accesorios")

private fun formatCurrency(amount: Double): String {
    return String.format(Locale.US, "$%,.2f", amount)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    viewModel: SkateViewModel,
    isAdmin: Boolean = false,
    onNavigateToAuth: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductoSkate?>(null) }
    var productToDelete by remember { mutableStateOf<ProductoSkate?>(null) }
    var showCartSheet by remember { mutableStateOf(false) }

    val successState = uiState as? SkateUiState.Success

    LaunchedEffect(successState?.operationError) {
        val error = successState?.operationError
        if (error != null) {
            snackbarHostState.showSnackbar(error)
            viewModel.clearOperationError()
        }
    }

    LaunchedEffect(successState?.operationSuccess) {
        val message = successState?.operationSuccess
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearOperationSuccess()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("SkateShop") },
                actions = {
                    if (!isAdmin && successState != null) {
                        IconButton(onClick = { showCartSheet = true }) {
                            BadgedBox(
                                badge = {
                                    if (successState.cartTotalItems > 0) {
                                        Badge {
                                            Text(successState.cartTotalItems.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Carrito de compras"
                                )
                            }
                        }
                    }
                    if (isAdmin) {
                        TextButton(onClick = { onLogout?.invoke() }) {
                            Text("Cerrar sesión")
                        }
                    } else {
                        TextButton(onClick = { onNavigateToAuth?.invoke() }) {
                            Text("Admin")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (isAdmin && uiState is SkateUiState.Success) {
                FloatingActionButton(
                    onClick = {
                        editingProduct = null
                        showFormDialog = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Agregar producto"
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                SkateUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is SkateUiState.Success -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (isAdmin) {
                            AdminSummaryCard(productos = state.productos)
                        }

                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            placeholder = { Text("Buscar producto por nombre...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Buscar"
                                )
                            },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Limpiar búsqueda"
                                        )
                                    }
                                }
                            },
                            singleLine = true
                        )

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(PRODUCT_CATEGORIES) { category ->
                                FilterChip(
                                    selected = state.selectedCategory == category,
                                    onClick = { viewModel.onCategorySelected(category) },
                                    label = { Text(category) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = state.onlyImported,
                                    onClick = { viewModel.onOnlyImportedToggle(!state.onlyImported) },
                                    label = { Text("Importado") }
                                )
                            }
                        }

                        val filtered = state.filteredProductos
                        if (filtered.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "No se encontraron productos.",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    OutlinedButton(onClick = { viewModel.getProductos() }) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Recargar")
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filtered, key = { it.id }) { producto ->
                                    ProductCard(
                                        producto = producto,
                                        isAdmin = isAdmin,
                                        isOperating = state.isOperating,
                                        cartQuantity = state.cart[producto] ?: 0,
                                        onAdjustStock = { delta ->
                                            viewModel.adjustStock(producto, delta)
                                        },
                                        onEdit = {
                                            editingProduct = producto
                                            showFormDialog = true
                                        },
                                        onDelete = { productToDelete = producto },
                                        onAddToCart = { viewModel.addToCart(producto) }
                                    )
                                }
                            }
                        }
                    }

                    if (state.isOperating) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                        )
                    }
                }

                is SkateUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { viewModel.getProductos() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }

    if (isAdmin && showFormDialog) {
        ProductFormDialog(
            initialProduct = editingProduct,
            isSubmitting = successState?.isOperating == true,
            onDismiss = { showFormDialog = false },
            onSave = { producto ->
                if (editingProduct == null) {
                    viewModel.createProducto(producto) {
                        showFormDialog = false
                    }
                } else {
                    viewModel.updateProducto(producto) {
                        showFormDialog = false
                    }
                }
            }
        )
    }

    if (isAdmin && productToDelete != null) {
        val target = productToDelete!!
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Estás seguro de que deseas eliminar \"${target.nombre}\"?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    onClick = {
                        viewModel.deleteProducto(target.id)
                        productToDelete = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (!isAdmin && showCartSheet && successState != null) {
        CartModalBottomSheet(
            cart = successState.cart,
            subtotal = successState.cartSubtotal,
            isOperating = successState.isOperating,
            onDismiss = { showCartSheet = false },
            onUpdateQuantity = viewModel::updateCartQuantity,
            onRemoveItem = viewModel::removeFromCart,
            onCheckout = {
                viewModel.checkoutCart {
                    showCartSheet = false
                }
            }
        )
    }
}

@Composable
private fun AdminSummaryCard(productos: List<ProductoSkate>) {
    val totalProducts = productos.size
    val totalUnits = productos.sumOf { it.stock }
    val lowStockCount = productos.count { it.stock < 5 }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Resumen de Inventario",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Productos: $totalProducts", style = MaterialTheme.typography.bodyMedium)
                Text("Unidades totales: $totalUnits", style = MaterialTheme.typography.bodyMedium)
            }
            if (lowStockCount > 0) {
                Text(
                    text = "Alerta: $lowStockCount producto(s) con stock bajo (< 5)",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ProductCard(
    producto: ProductoSkate,
    isAdmin: Boolean,
    isOperating: Boolean,
    cartQuantity: Int,
    onAdjustStock: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = producto.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Categoría: ${producto.categoria}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Precio: ${formatCurrency(producto.precio)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (producto.esImportado) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("Importado") }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val stockText = when {
                    producto.stock == 0 -> "Agotado"
                    producto.stock <= 3 -> "Últimas piezas (${producto.stock})"
                    else -> "Stock: ${producto.stock}"
                }
                val stockColor = if (producto.stock <= 3) {
                    MaterialTheme.colorScheme.error
                } else {
                    Color.Unspecified
                }
                Text(
                    text = stockText,
                    color = stockColor,
                    fontWeight = if (producto.stock <= 3) FontWeight.Bold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (isAdmin) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { onAdjustStock(-1) },
                            enabled = !isOperating && producto.stock > 0,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("-1")
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        OutlinedButton(
                            onClick = { onAdjustStock(1) },
                            enabled = !isOperating,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("+1")
                        }
                        IconButton(
                            enabled = !isOperating,
                            onClick = onEdit
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar producto"
                            )
                        }
                        IconButton(
                            enabled = !isOperating,
                            onClick = onDelete
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar producto",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                } else if (producto.stock > 0) {
                    val canAddMore = cartQuantity < producto.stock
                    Button(
                        onClick = onAddToCart,
                        enabled = canAddMore && !isOperating
                    ) {
                        Text(
                            if (canAddMore) "Agregar al carrito" else "Máximo en carrito"
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CartModalBottomSheet(
    cart: Map<ProductoSkate, Int>,
    subtotal: Double,
    isOperating: Boolean,
    onDismiss: () -> Unit,
    onUpdateQuantity: (ProductoSkate, Int) -> Unit,
    onRemoveItem: (ProductoSkate) -> Unit,
    onCheckout: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Carrito de Compras",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (cart.isEmpty()) {
                Text(
                    text = "Tu carrito está vacío.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(cart.entries.toList(), key = { it.key.id }) { (producto, qty) ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = producto.nombre,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${formatCurrency(producto.precio)} c/u",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(
                                        onClick = { onUpdateQuantity(producto, -1) },
                                        enabled = !isOperating
                                    ) {
                                        Text("-")
                                    }
                                    Text(
                                        text = qty.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    TextButton(
                                        onClick = { onUpdateQuantity(producto, 1) },
                                        enabled = !isOperating && qty < producto.stock
                                    ) {
                                        Text("+")
                                    }
                                    IconButton(
                                        onClick = { onRemoveItem(producto) },
                                        enabled = !isOperating
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Quitar del carrito",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Subtotal:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatCurrency(subtotal),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onCheckout,
                    enabled = !isOperating,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isOperating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Finalizar compra")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
