package com.jarabrama.tienda.usecases.product

import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductBatch
import com.jarabrama.tienda.domain.model.ProductCategory
import com.jarabrama.tienda.domain.ports.ProductPort
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

class CreateProductUseCaseTest {

    private lateinit var productPort: ProductPort
    private lateinit var createProductUseCase: CreateProductUseCase

    @Before
    fun setUp() {
        productPort = mockk()
        createProductUseCase = CreateProductUseCase(productPort)
    }

    @Test
    fun `creates product without batches`() = runTest {
        val input = product(
            id = UUID.randomUUID(),
            batches = listOf(
                ProductBatch(
                    productId = UUID.randomUUID(),
                    unitPurchasePrice = 800.0,
                    price = 1000,
                    expirationDate = "2026-12-31",
                    stock = 10
                )
            )
        )
        val created = input.copy(id = UUID.randomUUID(), batches = emptyList())
        val saved = slot<Product>()
        coEvery { productPort.create(capture(saved)) } returns created

        val result = createProductUseCase.execute(input)

        assertTrue(result.isSuccess)
        assertSame(created, result.getOrNull())
        assertNull(saved.captured.id)
        assertTrue(saved.captured.batches.isEmpty())
        assertEquals(input.name, saved.captured.name)
        assertEquals(input.description, saved.captured.description)
        assertEquals(input.categories, saved.captured.categories)
        coVerify(exactly = 1) { productPort.create(any()) }
    }

    @Test
    fun `creates product with provided fields and no batches`() = runTest {
        val input = product(id = null, batches = emptyList())
        val created = input.copy(id = UUID.randomUUID())
        coEvery { productPort.create(any()) } returns created

        val result = createProductUseCase.execute(input)

        assertTrue(result.isSuccess)
        assertSame(created, result.getOrNull())
    }

    @Test
    fun `returns failure when port throws`() = runTest {
        val error = RuntimeException("db error")
        coEvery { productPort.create(any()) } throws error

        val result = createProductUseCase.execute(product())

        assertTrue(result.isFailure)
        assertSame(error, result.exceptionOrNull())
    }

    private fun product(
        id: UUID? = null,
        batches: List<ProductBatch> = emptyList(),
    ): Product = Product(
        id = id,
        name = "Milk",
        description = "Whole milk",
        categories = listOf(ProductCategory.LACTEOS),
        batches = batches
    )
}
