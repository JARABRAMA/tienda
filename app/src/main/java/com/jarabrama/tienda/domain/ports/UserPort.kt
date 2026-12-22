package com.jarabrama.tienda.domain.ports

import com.jarabrama.tienda.domain.model.User
import java.util.UUID

interface UserPort {

    suspend fun getUserByUserName(username: String): User?

    suspend fun getUserById(id: UUID): User?

    suspend fun save(user: User)
}