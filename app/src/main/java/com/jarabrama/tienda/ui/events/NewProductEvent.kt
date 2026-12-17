package com.jarabrama.tienda.ui.events

import com.jarabrama.tienda.domain.model.ProductCategory

sealed interface NewProductEvent {
    data class OnNameChange(val value: String) : NewProductEvent
    data class OnDescriptionChange(val value: String) : NewProductEvent
    data class OnCategoryToggle(val category: ProductCategory) : NewProductEvent
    data object OnSave : NewProductEvent
    data object OnDismissError : NewProductEvent
}
