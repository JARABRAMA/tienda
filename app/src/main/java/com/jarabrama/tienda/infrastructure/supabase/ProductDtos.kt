package com.jarabrama.tienda.infrastructure.supabase

import com.jarabrama.tienda.domain.model.Product
import com.jarabrama.tienda.domain.model.ProductBatch
import com.jarabrama.tienda.domain.model.ProductCategory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class ProductRow(
    val id: String? = null,
    val name: String,
    val description: String,
    val categories: List<String> = emptyList(),
)

@Serializable
data class ProductInsertRow(
    val name: String,
    val description: String,
    val categories: List<String>,
)

@Serializable
data class ProductUpdateRow(
    val name: String,
    val description: String,
    val categories: List<String>,
)

@Serializable
data class ProductBatchRow(
    val id: String? = null,
    @SerialName("product_id")
    val productId: String? = null,
    @SerialName("unit_purchase_price")
    val unitPurchasePrice: Double = 0.0,
    val price: Int,
    @SerialName("expiration_date")
    val expirationDate: String? = null,
    val stock: Int,
)

@Serializable
data class ProductBatchInsertRow(
    @SerialName("product_id")
    val productId: String,
    @SerialName("unit_purchase_price")
    val unitPurchasePrice: Double,
    val price: Int,
    @SerialName("expiration_date")
    val expirationDate: String? = null,
    val stock: Int,
)

fun Product.toProductInsertRow(): ProductInsertRow = ProductInsertRow(
    name = name,
    description = description,
    categories = categories.map { it.name },
)

fun Product.toProductUpdateRow(): ProductUpdateRow = ProductUpdateRow(
    name = name,
    description = description,
    categories = categories.map { it.name },
)

fun ProductBatch.toProductBatchInsertRow(pid: UUID): ProductBatchInsertRow = ProductBatchInsertRow(
    productId = pid.toString(),
    unitPurchasePrice = unitPurchasePrice,
    price = price,
    expirationDate = expirationDate,
    stock = stock,
)

fun ProductBatchRow.toDomain(pid: UUID): ProductBatch = ProductBatch(
    id = id?.let(UUID::fromString),
    productId = pid,
    unitPurchasePrice = unitPurchasePrice,
    price = price,
    expirationDate = expirationDate,
    stock = stock,
)

fun ProductRow.toDomain(batches: List<ProductBatch>): Product = Product(
    id = id?.let(UUID::fromString),
    name = name,
    description = description,
    categories = categories.mapNotNull { runCatching { ProductCategory.valueOf(it) }.getOrNull() },
    batches = batches,
)
