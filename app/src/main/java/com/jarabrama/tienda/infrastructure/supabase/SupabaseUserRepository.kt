package com.jarabrama.tienda.infrastructure.supabase

import com.jarabrama.tienda.domain.model.User
import com.jarabrama.tienda.domain.ports.UserPort
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import java.util.UUID
import javax.inject.Inject
import kotlinx.serialization.Serializable

class SupabaseUserRepository @Inject constructor(
    private val client: SupabaseClient,
) : UserPort {

    override suspend fun getUserByUserName(username: String): User? =
        client.postgrest.from(USERS_TABLE)
            .select {
                filter { eq("username", username) }
            }
            .decodeSingleOrNull<UserRow>()
            ?.toDomain()

    override suspend fun getUserById(id: UUID): User? =
        client.postgrest.from(USERS_TABLE)
            .select {
                filter { eq("id", id.toString()) }
            }
            .decodeSingleOrNull<UserRow>()
            ?.toDomain()

    override suspend fun save(user: User) {
        client.postgrest.from(USERS_TABLE).upsert(user.toRow())
    }

    private fun UserRow.toDomain() = User(
        id = id?.let(UUID::fromString),
        name = name,
        username = username,
        password = password,
    )

    private fun User.toRow() = UserRow(
        id = id?.toString(),
        name = name,
        username = username,
        password = password,
    )

    @Serializable
    private data class UserRow(
        val id: String? = null,
        val name: String,
        val username: String,
        val password: String,
    )

    private companion object {
        const val USERS_TABLE = "users"
    }
}
