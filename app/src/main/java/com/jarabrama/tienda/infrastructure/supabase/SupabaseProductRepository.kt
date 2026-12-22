package com.jarabrama.tienda.infrastructure.supabase

import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductBatch
import com.jarabrama.tienda.domain.model.ProductCategory
import com.jarabrama.tienda.domain.ports.ProductPort
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Count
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
            .withAvailableStock()

        return productRow.toDomain(batchRows.map { it.toDomain(id) })
    }

    override suspend fun filterProducts(
        category: ProductCategory?,
        limit: Int,
        page: Int,
        search: String?,
    ): com.jarabrama.tienda.domain.model.Page<Product> {
        val safeLimit = if (limit <= 0) 10 else limit
        val safePage = if (page < 0) 0 else page
        val offset = safePage * safeLimit
        val trimmedSearch = search?.trim().orEmpty()

        val result = client.postgrest.from(PRODUCTS_TABLE)
            .select {
                count(Count.EXACT)
                filter {
                    if (category != null) {
                        contains("categories", listOf(category.name))
                    }
                    if (trimmedSearch.isNotEmpty()) {
                        or {
                            ilike("name", "%$trimmedSearch%")
                            ilike("description", "%$trimmedSearch%")
                        }
                    }
                }
                limit(safeLimit.toLong())
                range(offset.toLong(), (offset + safeLimit - 1).toLong())
            }
        val allRows = result.decodeList<ProductRow>()

        val products = allRows.map { row ->
            val pid = row.id?.let(UUID::fromString) ?: return@map row.toDomain(emptyList())
            val batchRows = client.postgrest.from(PRODUCT_BATCHES_TABLE)
                .select {
                    filter { eq("product_id", pid.toString()) }
                }
                .decodeList<ProductBatchRow>()
                .withAvailableStock()
            row.toDomain(batchRows.map { it.toDomain(pid) })
        }

        val totalData = result.countOrNull()?.toInt() ?: (products.size + offset)
        val totalPages = if (totalData == 0) 0 else (totalData + safeLimit - 1) / safeLimit
        return com.jarabrama.tienda.domain.model.Page(
            data = products,
            size = safeLimit,
            first = safePage == 0,
            last = (safePage + 1) >= totalPages || products.size < safeLimit,
            page = safePage,
            totalPages = totalPages,
            totalData = totalData,
        )
    }


    private suspend fun insertBatches(
        productId: UUID,
        batches: List<ProductBatch>
    ): List<ProductBatch> {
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

internal fun List<ProductBatchRow>.withAvailableStock(): List<ProductBatchRow> =
    filter { it.stock > 0 }
