package com.jarabrama.tienda.ui.states

import com.jarabrama.tienda.domain.model.Product

data class ProductDetailUiState(
    val isLoading: Boolean = false,
    val product: Product? = null,
    val errorMessage: String? = null,
    val stockInput: String = "",
    val totalBatchPriceInput: String = "",
    val salePriceInput: String = "",
    val selectedPercentage: Int? = null,
    val expirationDate: String = "",
    val isSavingBatch: Boolean = false,
    val isBatchSaved: Boolean = false,
    val saveBatchError: String? = null,
)
