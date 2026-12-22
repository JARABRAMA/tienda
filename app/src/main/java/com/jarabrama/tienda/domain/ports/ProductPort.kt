package com.jarabrama.tienda.domain.ports

import com.jarabrama.tienda.domain.model.Page
import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductCategory
import java.util.UUID

interface ProductPort {
    suspend fun create(product: Product): Product
    suspend fun update(id: UUID, product: Product): Product
    suspend fun delete(id: UUID)
    suspend fun getById(id: UUID): Product
    suspend fun filterProducts(
        category: ProductCategory? = null,
        limit: Int = 10,
        page: Int = 0,
        search: String? = null,
    ): Page<Product>

}