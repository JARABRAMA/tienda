package com.jarabrama.tienda.domain.model

data class Page<T>(
    val data: List<T>,
    val size: Int,
    val first: Boolean,
    val last: Boolean,
    val page: Int,
    val totalPages: Int,
    val totalData: Int
)