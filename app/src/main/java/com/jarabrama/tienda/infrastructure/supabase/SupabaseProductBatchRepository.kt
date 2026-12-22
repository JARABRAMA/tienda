package com.jarabrama.tienda.infrastructure.supabase

import com.jarabrama.tienda.domain.model.ProductBatch
import com.jarabrama.tienda.domain.ports.ProductBatchPort
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import java.util.UUID
import javax.inject.Inject

class SupabaseProductBatchRepository @Inject constructor(
    private val client: SupabaseClient,
) : ProductBatchPort {

    override suspend fun save(batch: ProductBatch): ProductBatch {
        val inserted = client.postgrest.from(PRODUCT_BATCHES_TABLE)
            .insert(batch.toProductBatchWriteRow()) {
                select()
            }
            .decodeSingle<ProductBatchRecord>()

        return inserted.toDomain()
    }

    override suspend fun update(id: UUID, productBatch: ProductBatch): ProductBatch {
        val updated = client.postgrest.from(PRODUCT_BATCHES_TABLE)
            .update(productBatch.toProductBatchWriteRow()) {
                filter { eq("id", id.toString()) }
                select()
            }
            .decodeSingle<ProductBatchRecord>()

        return updated.toDomain()
    }

    override suspend fun delete(id: UUID) {
        client.postgrest.from(PRODUCT_BATCHES_TABLE)
            .delete {
                filter { eq("id", id.toString()) }
            }
    }

    private companion object {
        const val PRODUCT_BATCHES_TABLE = "product_batches"
    }
}
