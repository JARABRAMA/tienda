package com.jarabrama.tienda.domain.ports

import com.jarabrama.tienda.domain.model.User

interface LocalUserPort {
    suspend fun saveTrustedUser(user: User): User

    suspend fun loadUsers(): List<User>
}