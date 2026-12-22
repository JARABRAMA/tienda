package com.jarabrama.tienda.ui.viemodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarabrama.tienda.domain.model.ProductBatch
import com.jarabrama.tienda.ui.events.ProductDetailEvent
import com.jarabrama.tienda.ui.states.ProductDetailUiState
import com.jarabrama.tienda.usecases.product.GetProductByIdUseCase
import com.jarabrama.tienda.usecases.productBatch.CreateProductBatchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import kotlin.math.ceil

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val getProductByIdUseCase: GetProductByIdUseCase,
    private val createProductBatchUseCase: CreateProductBatchUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(ProductDetailUiState())
    val state = _state.asStateFlow()

    private val productId: UUID? = savedStateHandle.get<String>("productId")
        ?.let { runCatching { UUID.fromString(it) }.getOrNull() }

    init {
        loadProduct()
    }

    fun onEvent(event: ProductDetailEvent) {
        when (event) {
            is ProductDetailEvent.OnStockChange -> {
                val stockInput = event.value.filter { it.isDigit() }
                _state.update { current ->
                    val updated = current.copy(stockInput = stockInput)
                    val pct = updated.selectedPercentage
                    val stock = stockInput.toIntOrNull()?.takeIf { it > 0 }
                    val total = updated.totalBatchPriceInput.toDoubleOrNull()?.takeIf { it > 0.0 }
                    if (stock != null && total != null && pct != null) {
                        updated.copy(salePriceInput = suggestSalePrice(total / stock, pct).toString())
                    } else {
                        updated
                    }
                }
            }

            is ProductDetailEvent.OnTotalBatchPriceChange -> {
                val totalInput = event.value.filter { it.isDigit() || it == '.' }
                _state.update { current ->
                    val updated = current.copy(totalBatchPriceInput = totalInput)
                    val pct = updated.selectedPercentage
                    val stock = updated.stockInput.toIntOrNull()?.takeIf { it > 0 }
                    val total = totalInput.toDoubleOrNull()?.takeIf { it > 0.0 }
                    if (stock != null && total != null && pct != null) {
                        updated.copy(salePriceInput = suggestSalePrice(total / stock, pct).toString())
                    } else {
                        updated
                    }
                }
            }

            is ProductDetailEvent.OnSalePriceChange -> {
                _state.update {
                    it.copy(
                        salePriceInput = event.value.filter { value -> value.isDigit() },
                        selectedPercentage = null,
                    )
                }
            }

            is ProductDetailEvent.OnSuggestedPercentageSelect -> {
                _state.update { current ->
                    val unitCost = current.unitPurchasePrice() ?: return@update current
                    current.copy(
                        selectedPercentage = event.percentage,
                        salePriceInput = suggestSalePrice(unitCost, event.percentage).toString(),
                    )
                }
            }

            is ProductDetailEvent.OnExpirationDateChange -> {
                _state.update { it.copy(expirationDate = event.value) }
            }

            ProductDetailEvent.OnAddBatch -> addBatch()
            ProductDetailEvent.OnSaveProductBatch -> saveProductBatch()
        }
    }

    fun loadProduct() {
        val id = productId
        if (id == null) {
            _state.update {
                it.copy(
                    isLoading = false,
                    product = null,
                    errorMessage = PRODUCT_NOT_FOUND_MESSAGE,
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            getProductByIdUseCase.execute(id)
                .onSuccess { product ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            product = product,
                            errorMessage = null,
                        )
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            product = null,
                            errorMessage = PRODUCT_NOT_FOUND_MESSAGE,
                        )
                    }
                }
        }
    }

    private fun addBatch() {
        val current = _state.value
        val product = current.product ?: return
        val stock = current.stockInput.toIntOrNull()?.takeIf { it > 0 } ?: return
        val unitPurchasePrice = current.unitPurchasePrice() ?: return
        val salePrice = current.salePriceInput.toIntOrNull()?.takeIf { it > 0 } ?: return

        val batch = ProductBatch(
            id = null,
            productId = product.id ?: productId ?: return,
            unitPurchasePrice = unitPurchasePrice,
            price = salePrice,
            expirationDate = current.expirationDate.takeIf { it.isNotBlank() },
            stock = stock,
        )

        _state.update {
            it.copy(
                product = product.copy(batches = product.batches + batch),
                stockInput = "",
                totalBatchPriceInput = "",
                salePriceInput = "",
                selectedPercentage = null,
                expirationDate = "",
            )
        }
    }

    private fun saveProductBatch() {
        val current = _state.value
        if (current.isSavingBatch) return
        val product = current.product ?: return
        val stock = current.stockInput.toIntOrNull()?.takeIf { it > 0 } ?: return
        val unitPurchasePrice = current.unitPurchasePrice() ?: return
        val salePrice = current.salePriceInput.toIntOrNull()?.takeIf { it > 0 } ?: return
        val pid = product.id ?: productId ?: return

        val batch = ProductBatch(
            id = null,
            productId = pid,
            unitPurchasePrice = unitPurchasePrice,
            price = salePrice,
            expirationDate = current.expirationDate.takeIf { it.isNotBlank() },
            stock = stock,
        )

        viewModelScope.launch {
            _state.update { it.copy(isSavingBatch = true, saveBatchError = null) }
            createProductBatchUseCase.execute(batch)
                .onSuccess { saved ->
                    _state.update { state ->
                        val updatedProduct = state.product?.let { p ->
                            p.copy(batches = p.batches + saved)
                        }
                        state.copy(
                            isSavingBatch = false,
                            isBatchSaved = true,
                            saveBatchError = null,
                            product = updatedProduct,
                            stockInput = "",
                            totalBatchPriceInput = "",
                            salePriceInput = "",
                            selectedPercentage = null,
                            expirationDate = "",
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isSavingBatch = false,
                            isBatchSaved = false,
                            saveBatchError = error.message ?: "Error al guardar el lote",
                        )
                    }
                }
        }
    }

    private fun ProductDetailUiState.unitPurchasePrice(): Double? {
        val stock = stockInput.toIntOrNull()?.takeIf { it > 0 } ?: return null
        val total = totalBatchPriceInput.toDoubleOrNull()?.takeIf { it > 0.0 } ?: return null
        return total / stock
    }

    private fun suggestSalePrice(unitPurchasePrice: Double, percentage: Int): Int {
        val raw = unitPurchasePrice * (1.0 + percentage / 100.0)
        return (ceil(raw / 100.0).toInt() * 100).coerceAtLeast(100)
    }

    companion object {
        const val PRODUCT_NOT_FOUND_MESSAGE = "Producto no encontrado"
    }
}
