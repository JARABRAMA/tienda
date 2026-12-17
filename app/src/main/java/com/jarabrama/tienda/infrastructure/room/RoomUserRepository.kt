package com.jarabrama.tienda.infrastructure.room

import com.jarabrama.tienda.domain.model.User
import com.jarabrama.tienda.domain.ports.LocalUserPort
import javax.inject.Inject

class RoomUserRepository @Inject constructor(
    private val userDao: UserDao,
) : LocalUserPort {

    override suspend fun saveTrustedUser(user: User): User {
        val entity = user.toEntity()
        userDao.save(entity)
        return entity.toDomain()
    }

    override suspend fun loadUsers(): List<User> =
        userDao.loadUsers().map { it.toDomain() }
}
