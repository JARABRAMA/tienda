package com.jarabrama.tienda.usecases.product

import com.jarabrama.tienda.domain.model.Page
import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductCategory
import com.jarabrama.tienda.domain.ports.ProductPort
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

class FilterProductsUseCaseTest {

    private lateinit var productPort: ProductPort
    private lateinit var filterProductsUseCase: FilterProductsUseCase

    @Before
    fun setUp() {
        productPort = mockk()
        filterProductsUseCase = FilterProductsUseCase(productPort)
    }

    @Test
    fun `returns filtered products page from port`() = runTest {
        val expectedPage = pageOf(product(name = "Milk"))
        coEvery {
            productPort.filterProducts(
                category = ProductCategory.LACTEOS,
                limit = 10,
                page = 2,
                search = "milk"
            )
        } returns expectedPage

        val result = filterProductsUseCase.execute(
            page = 2,
            size = 10,
            category = ProductCategory.LACTEOS,
            search = "milk"
        )

        assertTrue(result.isSuccess)
        assertSame(expectedPage, result.getOrNull())
        coVerify(exactly = 1) {
            productPort.filterProducts(
                category = ProductCategory.LACTEOS,
                limit = 10,
                page = 2,
                search = "milk"
            )
        }
    }

    @Test
    fun `uses default page and size when not provided`() = runTest {
        val expectedPage = pageOf(product(name = "Bread"))
        coEvery { productPort.filterProducts(any(), any(), any(), any()) } returns expectedPage

        val result = filterProductsUseCase.execute()

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) {
            productPort.filterProducts(
                category = null,
                limit = 10,
                page = 0,
                search = null
            )
        }
    }

    @Test
    fun `normalizes negative page and non positive size`() = runTest {
        val expectedPage = pageOf(product(name = "Rice"))
        coEvery { productPort.filterProducts(any(), any(), any(), any()) } returns expectedPage

        filterProductsUseCase.execute(page = -3, size = 0)

        coVerify(exactly = 1) {
            productPort.filterProducts(
                category = null,
                limit = 10,
                page = 0,
                search = null
            )
        }
    }

    @Test
    fun `normalizes blank search to null`() = runTest {
        val expectedPage = pageOf(product(name = "Beans"))
        coEvery { productPort.filterProducts(any(), any(), any(), any()) } returns expectedPage

        filterProductsUseCase.execute(search = "   ")

        coVerify(exactly = 1) {
            productPort.filterProducts(
                category = null,
                limit = 10,
                page = 0,
                search = null
            )
        }
    }

    @Test
    fun `returns failure when port throws`() = runTest {
        val error = RuntimeException("boom")
        coEvery { productPort.filterProducts(any(), any(), any(), any()) } throws error

        val result = filterProductsUseCase.execute()

        assertTrue(result.isFailure)
        assertSame(error, result.exceptionOrNull())
    }

    private fun product(
        id: UUID = UUID.randomUUID(),
        name: String,
    ): Product = Product(
        id = id,
        name = name,
        description = "$name description",
        categories = listOf(ProductCategory.ABARROTES),
        batches = emptyList()
    )

    private fun pageOf(vararg products: Product): Page<Product> = Page(
        data = products.toList(),
        size = 10,
        first = true,
        last = true,
        page = 0,
        totalPages = 1,
        totalData = products.size
    )
}
