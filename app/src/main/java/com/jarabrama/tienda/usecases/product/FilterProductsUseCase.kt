package com.jarabrama.tienda.usecases.product

import com.jarabrama.tienda.domain.model.Page
import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductCategory
import com.jarabrama.tienda.domain.ports.ProductPort
import javax.inject.Inject

class FilterProductsUseCase @Inject constructor(
    private val productPort: ProductPort,
) {
    suspend fun execute(
        page: Int = DEFAULT_PAGE,
        size: Int = DEFAULT_SIZE,
        category: ProductCategory? = null,
        search: String? = null,
    ): Result<Page<Product>> = runCatching {
        val safePage = if (page < 0) DEFAULT_PAGE else page
        val safeSize = if (size <= 0) DEFAULT_SIZE else size
        val normalizedSearch = search?.trim()?.takeIf { it.isNotEmpty() }

        productPort.filterProducts(
            category = category,
            limit = safeSize,
            page = safePage,
            search = normalizedSearch,
        )
    }

    private companion object {
        const val DEFAULT_PAGE = 0
        const val DEFAULT_SIZE = 10
    }
}
