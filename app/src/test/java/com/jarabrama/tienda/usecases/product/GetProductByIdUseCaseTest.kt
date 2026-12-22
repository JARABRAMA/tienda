package com.jarabrama.tienda.usecases.product

import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductCategory
import com.jarabrama.tienda.domain.ports.ProductPort
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

class GetProductByIdUseCaseTest {

    private lateinit var productPort: ProductPort
    private lateinit var getProductByIdUseCase: GetProductByIdUseCase

    @Before
    fun setUp() {
        productPort = mockk()
        getProductByIdUseCase = GetProductByIdUseCase(productPort)
    }

    @Test
    fun `returns product when found by id`() = runTest {
        val productId = UUID.randomUUID()
        val expected = Product(
            id = productId,
            name = "Queso Campesino",
            description = "Queso fresco",
            categories = listOf(ProductCategory.LACTEOS_Y_HUEVOS),
            batches = emptyList(),
        )
        coEvery { productPort.getById(productId) } returns expected

        val result = getProductByIdUseCase.execute(productId)

        assertTrue(result.isSuccess)
        assertSame(expected, result.getOrNull())
        coVerify(exactly = 1) { productPort.getById(productId) }
    }

    @Test
    fun `returns failure when port throws`() = runTest {
        val productId = UUID.randomUUID()
        val error = NoSuchElementException("Product not found: $productId")
        coEvery { productPort.getById(productId) } throws error

        val result = getProductByIdUseCase.execute(productId)

        assertTrue(result.isFailure)
        assertSame(error, result.exceptionOrNull())
        coVerify(exactly = 1) { productPort.getById(productId) }
    }
}
