package com.jarabrama.tienda.ui.events

sealed interface ProductDetailEvent {
    data class OnStockChange(val value: String) : ProductDetailEvent
    data class OnTotalBatchPriceChange(val value: String) : ProductDetailEvent
    data class OnSalePriceChange(val value: String) : ProductDetailEvent
    data class OnSuggestedPercentageSelect(val percentage: Int) : ProductDetailEvent
    data class OnExpirationDateChange(val value: String) : ProductDetailEvent
    data object OnAddBatch : ProductDetailEvent
    data object OnSaveProductBatch : ProductDetailEvent
}
