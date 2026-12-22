package com.jarabrama.tienda.domain.ports

import com.jarabrama.tienda.domain.model.ProductBatch
import java.util.UUID

interface ProductBatchPort {

    suspend fun save(batch: ProductBatch): ProductBatch
    suspend fun update(id: UUID, productBatch: ProductBatch): ProductBatch
    suspend fun delete(id: UUID)

}