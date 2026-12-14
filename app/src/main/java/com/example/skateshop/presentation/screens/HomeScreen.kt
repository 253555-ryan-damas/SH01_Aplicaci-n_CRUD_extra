package com.example.skateshop.presentation.screens

import androidx.compose.runtime.Composable
import com.example.skateshop.presentation.viewmodels.SkateViewModel

@Composable
fun HomeScreen(
    viewModel: SkateViewModel,
    isAdmin: Boolean = false,
    onLogout: (() -> Unit)? = null
) {
    ProductListScreen(
        viewModel = viewModel,
        isAdmin = isAdmin,
        onLogout = onLogout
    )
}
