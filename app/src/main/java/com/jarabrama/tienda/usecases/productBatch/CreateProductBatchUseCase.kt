package com.jarabrama.tienda.usecases.productBatch

import com.jarabrama.tienda.domain.model.ProductBatch
import com.jarabrama.tienda.domain.ports.ProductBatchPort

class CreateProductBatchUseCase(
    private val productBatchPort: ProductBatchPort
) {

    suspend fun execute(batch: ProductBatch): Result<ProductBatch> = runCatching {
        productBatchPort.save(batch)
    }

}