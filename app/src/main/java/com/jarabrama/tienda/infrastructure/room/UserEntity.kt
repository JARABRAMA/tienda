package com.jarabrama.tienda.infrastructure.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.jarabrama.tienda.domain.model.User
import java.util.UUID

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val username: String,
    val password: String,
) {
    fun toDomain(): User = User(
        id = UUID.fromString(id),
        name = name,
        username = username,
        password = password,
    )
}

fun User.toEntity(): UserEntity = UserEntity(
    id = (id ?: UUID.randomUUID()).toString(),
    name = name,
    username = username,
    password = password,
)
