package com.jarabrama.tienda.infrastructure.supabase

import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductBatch
import com.jarabrama.tienda.domain.model.ProductCategory
import com.jarabrama.tienda.domain.ports.ProductPort
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import java.util.UUID
import javax.inject.Inject

class SupabaseProductRepository @Inject constructor(
    private val client: SupabaseClient,
) : ProductPort {

    override suspend fun create(product: Product): Product {
        val insertedRow = client.postgrest.from(PRODUCTS_TABLE)
            .insert(product.toProductInsertRow()) {
                select()
            }
            .decodeSingle<ProductRow>()

        val productId = insertedRow.id?.let(UUID::fromString)
            ?: throw IllegalStateException("Inserted product id is null")

        val batches = insertBatches(productId, product.batches)

        return Product(
            id = productId,
            name = insertedRow.name,
            description = insertedRow.description,
            categories = product.categories,
            batches = batches,
        )
    }

    override suspend fun update(id: UUID, product: Product): Product {
        client.postgrest.from(PRODUCTS_TABLE)
            .update(product.toProductUpdateRow()) {
                filter { eq("id", id.toString()) }
            }

        // Replace batches (simpler strategy)
        client.postgrest.from(PRODUCT_BATCHES_TABLE)
            .delete {
                filter { eq("product_id", id.toString()) }
            }
        val batches = insertBatches(id, product.batches)

        return Product(
            id = id,
            name = product.name,
            description = product.description,
            categories = product.categories,
            batches = batches,
        )
    }

    override suspend fun delete(id: UUID) {
        client.postgrest.from(PRODUCT_BATCHES_TABLE)
            .delete {
                filter { eq("product_id", id.toString()) }
            }
        client.postgrest.from(PRODUCTS_TABLE)
            .delete {
                filter { eq("id", id.toString()) }
            }
    }

    override suspend fun getById(id: UUID): Product {
        val productRow = client.postgrest.from(PRODUCTS_TABLE)
            .select {
                filter { eq("id", id.toString()) }
            }
            .decodeSingleOrNull<ProductRow>()
            ?: throw NoSuchElementException("Product not found: $id")

        val batchRows = client.postgrest.from(PRODUCT_BATCHES_TABLE)
            .select {
                filter { eq("product_id", id.toString()) }
            }
            .decodeList<ProductBatchRow>()

        return productRow.toDomain(batchRows.map { it.toDomain(id) })
    }

    override suspend fun filterProducts(
        category: ProductCategory,
        limit: Int,
        page: Int,
        search: String,
    ): com.jarabrama.tienda.domain.model.Page<Product> {
        // Not implemented yet (per request)
        throw UnsupportedOperationException("filterProducts not implemented yet")
    }



    private suspend fun insertBatches(productId: UUID, batches: List<ProductBatch>): List<ProductBatch> {
        if (batches.isEmpty()) return emptyList()
        val rows = batches.map { it.toProductBatchInsertRow(productId) }
        val inserted = client.postgrest.from(PRODUCT_BATCHES_TABLE)
            .insert(rows) {
                select()
            }
            .decodeList<ProductBatchRow>()
        return inserted.map { it.toDomain(productId) }
    }

    private companion object {
        const val PRODUCTS_TABLE = "products"
        const val PRODUCT_BATCHES_TABLE = "product_batches"
    }
}
