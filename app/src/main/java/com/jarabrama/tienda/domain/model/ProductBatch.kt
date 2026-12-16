package com.jarabrama.tienda.domain.model

import kotlinx.datetime.LocalDate
import java.util.UUID

data class ProductBatch(
    val id: UUID? = null,
    val productId: UUID,
    val price: Int,
    val expirationDate: LocalDate? = null
)
