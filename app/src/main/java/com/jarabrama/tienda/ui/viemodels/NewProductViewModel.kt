package com.jarabrama.tienda.ui.viemodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.ui.events.NewProductEvent
import com.jarabrama.tienda.ui.states.NewProductUiState
import com.jarabrama.tienda.usecases.product.CreateProductUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewProductViewModel @Inject constructor(
    private val createProductUseCase: CreateProductUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(NewProductUiState())
    val state = _state.asStateFlow()

    fun onEvent(event: NewProductEvent) {
        when (event) {
            is NewProductEvent.OnNameChange -> {
                _state.update { it.copy(name = event.value) }
            }
            is NewProductEvent.OnDescriptionChange -> {
                _state.update { it.copy(description = event.value) }
            }
            is NewProductEvent.OnCategoryToggle -> {
                _state.update { current ->
                    val updated = if (event.category in current.selectedCategories) {
                        current.selectedCategories - event.category
                    } else {
                        current.selectedCategories + event.category
                    }
                    current.copy(selectedCategories = updated)
                }
            }
            NewProductEvent.OnSave -> saveProduct()
            NewProductEvent.OnDismissError -> {
                _state.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun saveProduct() {
        val current = _state.value
        if (current.isSaving) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, errorMessage = null) }
            val product = Product(
                id = null,
                name = current.name,
                description = current.description,
                categories = current.selectedCategories,
                batches = emptyList(),
            )
            createProductUseCase.execute(product)
                .onSuccess { created ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            isSaved = true,
                            createdProductId = created.id,
                        )
                    }
                }
                .onFailure { error ->
                    Log.e(TAG, "Error saving product", error)
                    _state.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = error.message ?: "Error",
                        )
                    }
                }
        }
    }

    private companion object {
        const val TAG = "NewProductViewModel"
    }
}
