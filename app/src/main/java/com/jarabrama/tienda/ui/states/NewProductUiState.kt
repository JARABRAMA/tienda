package com.jarabrama.tienda.ui.states

import com.jarabrama.tienda.domain.model.ProductCategory

data class NewProductUiState(
    val name: String = "",
    val description: String = "",
    val selectedCategories: List<ProductCategory> = listOf(ProductCategory.entries.first()),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null,
)
