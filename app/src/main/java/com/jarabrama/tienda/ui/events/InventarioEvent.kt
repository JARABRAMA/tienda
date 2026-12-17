package com.jarabrama.tienda.ui.events

import com.jarabrama.tienda.domain.model.ProductCategory

sealed interface InventarioEvent {
    data class OnQueryChange(val value: String) : InventarioEvent
    data class OnCategoryChange(val value: ProductCategory?) : InventarioEvent
    data object OnRefresh : InventarioEvent
    data object OnPreviousPage : InventarioEvent
    data object OnNextPage : InventarioEvent
    data class OnPageSelected(val page: Int) : InventarioEvent
}

