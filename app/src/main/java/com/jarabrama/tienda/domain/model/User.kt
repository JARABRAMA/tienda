package com.jarabrama.tienda.domain.model

import com.jarabrama.tienda.domain.exception.InvalidUserException

class User(
    val name: String,
    val username: String,
    val password: String,
)