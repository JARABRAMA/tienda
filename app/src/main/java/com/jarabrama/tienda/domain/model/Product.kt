package com.jarabrama.tienda.domain.model

data class Product(
    val name: String,
    val description: String,
    val categories: List<ProductCategory>,
    val batches: List<ProductBatch>
)