package com.jarabrama.tienda.domain.model

import java.util.UUID

data class Product(
    val id: UUID?,
    val name: String,
    val description: String,
    val categories: List<ProductCategory>,
    val batches: List<ProductBatch>
)