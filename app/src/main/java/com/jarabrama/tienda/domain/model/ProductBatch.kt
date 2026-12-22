package com.jarabrama.tienda.domain.model

import java.util.UUID

data class ProductBatch(
    val id: UUID? = null,
    val productId: UUID,
    val unitPurchasePrice: Double,
    val price: Int,
    val expirationDate: String? = null,
    val stock: Int
)
