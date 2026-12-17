package com.jarabrama.tienda.ui.states

import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductCategory

data class InventarioUiState(
    val isLoading: Boolean = false,
    val query: String = "",
    val selectedCategory: ProductCategory? = null,
    val products: List<Product> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
    val isFirstPage: Boolean = true,
    val isLastPage: Boolean = true,
    val errorMessage: String? = null,
)

