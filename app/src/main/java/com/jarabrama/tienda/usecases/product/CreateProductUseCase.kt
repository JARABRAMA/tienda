package com.jarabrama.tienda.usecases.product

import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.ports.ProductPort
import javax.inject.Inject

class CreateProductUseCase @Inject constructor(
    private val productPort: ProductPort,
) {
    suspend fun execute(product: Product): Result<Product> = runCatching {
        val productToCreate = Product(
            id = null,
            name = product.name,
            description = product.description,
            categories = product.categories,
            batches = emptyList(),
        )
        productPort.create(productToCreate)
    }
}
