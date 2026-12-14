package com.example.skateshop.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skateshop.data.model.ProductoSkate
import com.example.skateshop.data.repository.SkateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SkateViewModel(private val repository: SkateRepository) : ViewModel() {

    // Estado privado y mutable (solo el ViewModel lo puede modificar)
    private val _uiState = MutableStateFlow<SkateUiState>(SkateUiState.Loading)
    // Estado público e inmutable (la UI solo lo puede observar)
    val uiState: StateFlow<SkateUiState> = _uiState.asStateFlow()

    init {
        getProductos()
    }

    fun getProductos() {
        viewModelScope.launch {
            val previousSuccess = _uiState.value as? SkateUiState.Success
            _uiState.value = SkateUiState.Loading
            try {
                // Consumimos el repositorio que configuramos en la capa de datos
                val productos = repository.getProductos()
                _uiState.value = previousSuccess?.copy(
                    productos = productos,
                    isOperating = false,
                    operationError = null
                ) ?: SkateUiState.Success(productos = productos)
            } catch (e: Exception) {
                _uiState.value = SkateUiState.Error("Error de red: ${e.message}")
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        val current = _uiState.value as? SkateUiState.Success ?: return
        _uiState.value = current.copy(searchQuery = query)
    }

    fun onCategorySelected(category: String) {
        val current = _uiState.value as? SkateUiState.Success ?: return
        _uiState.value = current.copy(selectedCategory = category)
    }

    fun onOnlyImportedToggle(onlyImported: Boolean) {
        val current = _uiState.value as? SkateUiState.Success ?: return
        _uiState.value = current.copy(onlyImported = onlyImported)
    }

    fun createProducto(producto: ProductoSkate, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            setOperating(true)
            try {
                val created = repository.createProducto(producto)
                val current = _uiState.value as? SkateUiState.Success
                if (current != null) {
                    _uiState.value = current.copy(
                        productos = current.productos + created,
                        isOperating = false
                    )
                } else {
                    _uiState.value = SkateUiState.Success(productos = listOf(created))
                }
                onSuccess()
            } catch (e: Exception) {
                setOperationError("Error al crear producto: ${e.message}")
            }
        }
    }

    fun updateProducto(producto: ProductoSkate, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            setOperating(true)
            try {
                val updated = repository.updateProducto(producto)
                val current = _uiState.value as? SkateUiState.Success
                if (current != null) {
                    _uiState.value = current.copy(
                        productos = current.productos.map { if (it.id == updated.id) updated else it },
                        isOperating = false
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                setOperationError("Error al actualizar producto: ${e.message}")
            }
        }
    }

    fun adjustStock(producto: ProductoSkate, delta: Int) {
        val newStock = (producto.stock + delta).coerceAtLeast(0)
        if (newStock != producto.stock) {
            updateProducto(producto.copy(stock = newStock))
        }
    }

    fun deleteProducto(id: String) {
        viewModelScope.launch {
            setOperating(true)
            try {
                repository.deleteProducto(id)
                val current = _uiState.value as? SkateUiState.Success
                if (current != null) {
                    _uiState.value = current.copy(
                        productos = current.productos.filterNot { it.id == id },
                        isOperating = false
                    )
                }
            } catch (e: Exception) {
                setOperationError("Error al eliminar producto: ${e.message}")
            }
        }
    }

    fun addToCart(producto: ProductoSkate) {
        val current = _uiState.value as? SkateUiState.Success ?: return
        val currentQty = current.cart[producto] ?: 0
        if (currentQty < producto.stock) {
            val updatedCart = current.cart.toMutableMap().apply {
                put(producto, currentQty + 1)
            }
            _uiState.value = current.copy(cart = updatedCart)
        }
    }

    fun updateCartQuantity(producto: ProductoSkate, delta: Int) {
        val current = _uiState.value as? SkateUiState.Success ?: return
        val currentQty = current.cart[producto] ?: 0
        val newQty = (currentQty + delta).coerceAtMost(producto.stock)
        val updatedCart = current.cart.toMutableMap()
        if (newQty <= 0) {
            updatedCart.remove(producto)
        } else {
            updatedCart[producto] = newQty
        }
        _uiState.value = current.copy(cart = updatedCart)
    }

    fun removeFromCart(producto: ProductoSkate) {
        val current = _uiState.value as? SkateUiState.Success ?: return
        val updatedCart = current.cart.toMutableMap().apply { remove(producto) }
        _uiState.value = current.copy(cart = updatedCart)
    }

    fun checkoutCart(onSuccess: () -> Unit = {}) {
        val current = _uiState.value as? SkateUiState.Success ?: return
        if (current.cart.isEmpty()) return

        viewModelScope.launch {
            setOperating(true)
            try {
                current.cart.forEach { (producto, qty) ->
                    val newStock = (producto.stock - qty).coerceAtLeast(0)
                    repository.updateProducto(producto.copy(stock = newStock))
                }
                val refreshedProductos = repository.getProductos()
                _uiState.value = current.copy(
                    productos = refreshedProductos,
                    cart = emptyMap(),
                    isOperating = false,
                    operationError = null,
                    operationSuccess = "¡Compra realizada con éxito!"
                )
                onSuccess()
            } catch (e: Exception) {
                setOperationError("Error al procesar la compra: ${e.message}")
            }
        }
    }

    fun clearOperationSuccess() {
        val current = _uiState.value as? SkateUiState.Success ?: return
        _uiState.value = current.copy(operationSuccess = null)
    }

    fun clearOperationError() {
        val current = _uiState.value as? SkateUiState.Success ?: return
        _uiState.value = current.copy(operationError = null)
    }

    private fun setOperating(operating: Boolean) {
        val current = _uiState.value as? SkateUiState.Success ?: return
        _uiState.value = current.copy(isOperating = operating, operationError = null)
    }

    private fun setOperationError(message: String) {
        val current = _uiState.value as? SkateUiState.Success
        if (current != null) {
            _uiState.value = current.copy(isOperating = false, operationError = message)
        } else {
            _uiState.value = SkateUiState.Error(message)
        }
    }
}