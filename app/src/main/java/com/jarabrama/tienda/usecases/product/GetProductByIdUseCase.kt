package com.jarabrama.tienda.usecases.product

import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.ports.ProductPort
import java.util.UUID
import javax.inject.Inject

class GetProductByIdUseCase @Inject constructor(
    private val productPort: ProductPort,
) {

    suspend fun execute(productId: UUID): Result<Product> = runCatching {
        productPort.getById(productId)
    }
}
