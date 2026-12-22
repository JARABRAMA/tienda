package com.jarabrama.tienda.ui.viemodels

import android.util.Log
import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductCategory
import com.jarabrama.tienda.ui.events.NewProductEvent
import com.jarabrama.tienda.usecases.product.CreateProductUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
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
class NewProductViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var createProductUseCase: CreateProductUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        createProductUseCase = mockk()
        mockkStatic(Log::class)
        every { Log.e(any(), any(), any()) } returns 0
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
        Dispatchers.resetMain()
    }

    @Test
    fun `onSave exposes created product id when creation succeeds`() = runTest {
        val createdId = UUID.randomUUID()
        val created = Product(
            id = createdId,
            name = "Queso Campesino",
            description = "Queso fresco",
            categories = listOf(ProductCategory.LACTEOS_Y_HUEVOS),
            batches = emptyList(),
        )
        coEvery { createProductUseCase.execute(any()) } returns Result.success(created)

        val viewModel = NewProductViewModel(createProductUseCase)
        viewModel.onEvent(NewProductEvent.OnNameChange("Queso Campesino"))
        viewModel.onEvent(NewProductEvent.OnSave)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isSaving)
        assertTrue(state.isSaved)
        assertEquals(createdId, state.createdProductId)
        assertNull(state.errorMessage)
    }

    @Test
    fun `onSave does not expose created product id when creation fails`() = runTest {
        coEvery { createProductUseCase.execute(any()) } returns Result.failure(RuntimeException("boom"))

        val viewModel = NewProductViewModel(createProductUseCase)
        viewModel.onEvent(NewProductEvent.OnSave)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isSaving)
        assertFalse(state.isSaved)
        assertNull(state.createdProductId)
        assertEquals("boom", state.errorMessage)
    }
}
