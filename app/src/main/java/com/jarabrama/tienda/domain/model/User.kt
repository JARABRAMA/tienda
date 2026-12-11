package com.jarabrama.tienda.domain.model

import java.util.UUID

class User(
    val id: UUID? = null,
    val name: String,
    val username: String,
    val password: String,
)