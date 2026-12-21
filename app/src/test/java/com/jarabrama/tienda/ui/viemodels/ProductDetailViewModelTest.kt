package com.jarabrama.tienda.ui.viemodels

import androidx.lifecycle.SavedStateHandle
import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductCategory
import com.jarabrama.tienda.usecases.product.GetProductByIdUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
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
import org.junit.Before
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getProductByIdUseCase: GetProductByIdUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getProductByIdUseCase = mockk()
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

        val viewModel = ProductDetailViewModel(
            getProductByIdUseCase = getProductByIdUseCase,
            savedStateHandle = SavedStateHandle(mapOf("productId" to id.toString())),
        )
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

        val viewModel = ProductDetailViewModel(
            getProductByIdUseCase = getProductByIdUseCase,
            savedStateHandle = SavedStateHandle(mapOf("productId" to id.toString())),
        )
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNull(state.product)
        assertEquals(ProductDetailViewModel.PRODUCT_NOT_FOUND_MESSAGE, state.errorMessage)
    }

    @Test
    fun `shows not found message when route productId is invalid`() = runTest {
        val viewModel = ProductDetailViewModel(
            getProductByIdUseCase = getProductByIdUseCase,
            savedStateHandle = SavedStateHandle(mapOf("productId" to "invalid-uuid")),
        )
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertNull(state.product)
        assertEquals(ProductDetailViewModel.PRODUCT_NOT_FOUND_MESSAGE, state.errorMessage)
        coVerify(exactly = 0) { getProductByIdUseCase.execute(any()) }
    }
}
