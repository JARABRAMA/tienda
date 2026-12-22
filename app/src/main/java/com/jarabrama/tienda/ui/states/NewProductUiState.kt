package com.jarabrama.tienda.ui.states

import com.jarabrama.tienda.domain.model.ProductCategory
import java.util.UUID

data class NewProductUiState(
    val name: String = "",
    val description: String = "",
    val selectedCategories: List<ProductCategory> = listOf(ProductCategory.entries.first()),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val createdProductId: UUID? = null,
    val errorMessage: String? = null,
)
