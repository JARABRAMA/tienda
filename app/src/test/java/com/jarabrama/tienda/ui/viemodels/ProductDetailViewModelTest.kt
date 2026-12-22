package com.jarabrama.tienda.ui.viemodels

import androidx.lifecycle.SavedStateHandle
import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductBatch
import com.jarabrama.tienda.domain.model.ProductCategory
import com.jarabrama.tienda.ui.events.ProductDetailEvent
import com.jarabrama.tienda.usecases.product.GetProductByIdUseCase
import com.jarabrama.tienda.usecases.productBatch.CreateProductBatchUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getProductByIdUseCase: GetProductByIdUseCase
    private lateinit var createProductBatchUseCase: CreateProductBatchUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getProductByIdUseCase = mockk()
        createProductBatchUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads product successfully from navigation route id`() = runTest {
        val id = UUID.randomUUID()
        val expected = Product(
            id = id,
            name = "Queso Campesino",
            description = "Queso fresco",
            categories = listOf(ProductCategory.LACTEOS_Y_HUEVOS),
            batches = emptyList(),
        )
        coEvery { getProductByIdUseCase.execute(id) } returns Result.success(expected)

        val viewModel = viewModel(productId = id.toString())
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(expected, state.product)
        assertNull(state.errorMessage)
        coVerify(exactly = 1) { getProductByIdUseCase.execute(id) }
    }

    @Test
    fun `shows not found message when product is not found`() = runTest {
        val id = UUID.randomUUID()
        coEvery { getProductByIdUseCase.execute(id) } returns Result.failure(NoSuchElementException())

        val viewModel = viewModel(productId = id.toString())
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNull(state.product)
        assertEquals(ProductDetailViewModel.PRODUCT_NOT_FOUND_MESSAGE, state.errorMessage)
    }

    @Test
    fun `shows not found message when route productId is invalid`() = runTest {
        val viewModel = viewModel(productId = "invalid-uuid")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNull(state.product)
        assertEquals(ProductDetailViewModel.PRODUCT_NOT_FOUND_MESSAGE, state.errorMessage)
        coVerify(exactly = 0) { getProductByIdUseCase.execute(any()) }
    }

    @Test
    fun `onSaveProductBatch saves batch and marks state as saved`() = runTest {
        val id = UUID.randomUUID()
        val product = Product(
            id = id,
            name = "Queso Campesino",
            description = "Queso fresco",
            categories = listOf(ProductCategory.LACTEOS_Y_HUEVOS),
            batches = emptyList(),
        )
        coEvery { getProductByIdUseCase.execute(id) } returns Result.success(product)
        val savedSlot = slot<ProductBatch>()
        coEvery { createProductBatchUseCase.execute(capture(savedSlot)) } answers {
            Result.success(savedSlot.captured.copy(id = UUID.randomUUID()))
        }

        val viewModel = viewModel(productId = id.toString())
        advanceUntilIdle()

        viewModel.onEvent(ProductDetailEvent.OnStockChange("10"))
        viewModel.onEvent(ProductDetailEvent.OnTotalBatchPriceChange("50000"))
        viewModel.onEvent(ProductDetailEvent.OnSalePriceChange("6000"))
        viewModel.onEvent(ProductDetailEvent.OnExpirationDateChange("30/12/2026"))
        viewModel.onEvent(ProductDetailEvent.OnSaveProductBatch)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isSavingBatch)
        assertTrue(state.isBatchSaved)
        assertNull(state.saveBatchError)
        assertEquals(id, savedSlot.captured.productId)
        assertEquals(10, savedSlot.captured.stock)
        assertEquals(5000.0, savedSlot.captured.unitPurchasePrice, 0.001)
        assertEquals(6000, savedSlot.captured.price)
        assertEquals("30/12/2026", savedSlot.captured.expirationDate)
        coVerify(exactly = 1) { createProductBatchUseCase.execute(any()) }
    }

    @Test
    fun `onSaveProductBatch exposes error and does not mark saved when use case fails`() = runTest {
        val id = UUID.randomUUID()
        val product = Product(
            id = id,
            name = "Queso Campesino",
            description = "Queso fresco",
            categories = listOf(ProductCategory.LACTEOS_Y_HUEVOS),
            batches = emptyList(),
        )
        coEvery { getProductByIdUseCase.execute(id) } returns Result.success(product)
        coEvery { createProductBatchUseCase.execute(any()) } returns Result.failure(RuntimeException("boom"))

        val viewModel = viewModel(productId = id.toString())
        advanceUntilIdle()

        viewModel.onEvent(ProductDetailEvent.OnStockChange("10"))
        viewModel.onEvent(ProductDetailEvent.OnTotalBatchPriceChange("50000"))
        viewModel.onEvent(ProductDetailEvent.OnSalePriceChange("6000"))
        viewModel.onEvent(ProductDetailEvent.OnSaveProductBatch)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isSavingBatch)
        assertFalse(state.isBatchSaved)
        assertEquals("boom", state.saveBatchError)
    }

    @Test
    fun `onSaveProductBatch does nothing when form is invalid`() = runTest {
        val id = UUID.randomUUID()
        val product = Product(
            id = id,
            name = "Queso Campesino",
            description = "Queso fresco",
            categories = listOf(ProductCategory.LACTEOS_Y_HUEVOS),
            batches = emptyList(),
        )
        coEvery { getProductByIdUseCase.execute(id) } returns Result.success(product)

        val viewModel = viewModel(productId = id.toString())
        advanceUntilIdle()

        viewModel.onEvent(ProductDetailEvent.OnSaveProductBatch)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isSavingBatch)
        assertFalse(state.isBatchSaved)
        coVerify(exactly = 0) { createProductBatchUseCase.execute(any()) }
    }

    private fun viewModel(productId: String?): ProductDetailViewModel {
        return ProductDetailViewModel(
            getProductByIdUseCase = getProductByIdUseCase,
            createProductBatchUseCase = createProductBatchUseCase,
            savedStateHandle = SavedStateHandle(mapOf("productId" to productId)),
        )
    }
}
