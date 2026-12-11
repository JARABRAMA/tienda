package com.jarabrama.tienda.domain.ports

import com.jarabrama.tienda.domain.model.User
import java.util.UUID

interface UserPort {

    fun getUserByUserName(username: String): User?

    fun getUserById(id: UUID): User?

    fun save(user: User)
}