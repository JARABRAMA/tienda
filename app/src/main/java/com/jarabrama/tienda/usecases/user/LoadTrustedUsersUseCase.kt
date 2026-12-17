package com.jarabrama.tienda.usecases.user

import com.jarabrama.tienda.domain.model.User
import com.jarabrama.tienda.domain.ports.LocalUserPort
import javax.inject.Inject

class LoadTrustedUsersUseCase @Inject constructor(
    private val localUserPort: LocalUserPort,
) {
    suspend fun execute(): Result<List<User>> = runCatching {
        localUserPort.loadUsers()
    }
}
