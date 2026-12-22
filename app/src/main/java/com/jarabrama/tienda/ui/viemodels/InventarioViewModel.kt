package com.jarabrama.tienda.ui.viemodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarabrama.tienda.ui.events.InventarioEvent
import com.jarabrama.tienda.ui.states.InventarioUiState

import com.jarabrama.tienda.usecases.product.FilterProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InventarioViewModel @Inject constructor(
    private val filterProductsUseCase: FilterProductsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(InventarioUiState())
    val state = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadProducts()
    }

    fun onEvent(event: InventarioEvent) {
        when (event) {
            is InventarioEvent.OnQueryChange -> {
                _state.update { it.copy(query = event.value, page = 0) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(400)
                    loadProducts()
                }
            }
            is InventarioEvent.OnCategoryChange -> {
                _state.update { it.copy(selectedCategory = event.value, page = 0) }
                loadProducts()
            }
            InventarioEvent.OnRefresh -> loadProducts()
            InventarioEvent.OnPreviousPage -> {
                val current = _state.value
                if (!current.isFirstPage && !current.isLoading) {
                    _state.update { it.copy(page = (current.page - 1).coerceAtLeast(0)) }
                    loadProducts()
                }
            }
            InventarioEvent.OnNextPage -> {
                val current = _state.value
                if (!current.isLastPage && !current.isLoading) {
                    _state.update { it.copy(page = current.page + 1) }
                    loadProducts()
                }
            }
            is InventarioEvent.OnPageSelected -> {
                val current = _state.value
                if (event.page != current.page && !current.isLoading) {
                    _state.update { it.copy(page = event.page.coerceAtLeast(0)) }
                    loadProducts()
                }
            }
        }
    }

    private fun loadProducts() {
        val current = _state.value
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val result = filterProductsUseCase.execute(
                page = current.page,
                size = 10,
                category = current.selectedCategory,
                search = current.query,
            )
            result.onSuccess { page ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        products = page.data,
                        page = page.page,
                        totalPages = page.totalPages,
                        isFirstPage = page.first,
                        isLastPage = page.last,
                        errorMessage = null,
                    )
                }
            }.onFailure { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Error al cargar productos",
                    )
                }
            }
        }
    }
}
