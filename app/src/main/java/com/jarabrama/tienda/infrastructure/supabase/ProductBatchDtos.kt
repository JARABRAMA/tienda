package com.jarabrama.tienda.infrastructure.supabase

import com.jarabrama.tienda.domain.model.ProductBatch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class ProductBatchRecord(
    val id: String? = null,
    @SerialName("product_id")
    val productId: String,
    @SerialName("unit_purchase_price")
    val unitPurchasePrice: Double = 0.0,
    val price: Int,
    @SerialName("expiration_date")
    val expirationDate: String? = null,
    val stock: Int,
)

@Serializable
data class ProductBatchWriteRow(
    @SerialName("product_id")
    val productId: String,
    @SerialName("unit_purchase_price")
    val unitPurchasePrice: Double,
    val price: Int,
    @SerialName("expiration_date")
    val expirationDate: String? = null,
    val stock: Int,
)

fun ProductBatch.toProductBatchWriteRow(): ProductBatchWriteRow = ProductBatchWriteRow(
    productId = productId.toString(),
    unitPurchasePrice = unitPurchasePrice,
    price = price,
    expirationDate = expirationDate,
    stock = stock,
)

fun ProductBatchRecord.toDomain(): ProductBatch = ProductBatch(
    id = id?.let(UUID::fromString),
    productId = UUID.fromString(productId),
    unitPurchasePrice = unitPurchasePrice,
    price = price,
    expirationDate = expirationDate,
    stock = stock,
)
