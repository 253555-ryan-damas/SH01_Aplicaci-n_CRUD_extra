package com.example.skateshop.presentation.viewmodels

import com.example.skateshop.data.model.ProductoSkate

sealed interface SkateUiState {
    object Loading : SkateUiState
    data class Success(
        val productos: List<ProductoSkate>,
        val searchQuery: String = "",
        val selectedCategory: String = "Todos",
        val onlyImported: Boolean = false,
        val cart: Map<ProductoSkate, Int> = emptyMap(),
        val isOperating: Boolean = false,
        val operationError: String? = null,
        val operationSuccess: String? = null
    ) : SkateUiState {
        val filteredProductos: List<ProductoSkate>
            get() = productos.filter { producto ->
                val matchesQuery = searchQuery.isBlank() ||
                    producto.nombre.contains(searchQuery, ignoreCase = true)
                val matchesCategory = selectedCategory == "Todos" ||
                    producto.categoria.equals(selectedCategory, ignoreCase = true)
                val matchesImported = !onlyImported || producto.esImportado
                matchesQuery && matchesCategory && matchesImported
            }

        val cartTotalItems: Int
            get() = cart.values.sum()

        val cartSubtotal: Double
            get() = cart.entries.sumOf { (producto, qty) -> producto.precio * qty }
    }
    data class Error(val message: String) : SkateUiState
}