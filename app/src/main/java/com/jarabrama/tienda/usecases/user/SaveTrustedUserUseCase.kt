package com.jarabrama.tienda.usecases.user

import com.jarabrama.tienda.domain.model.User
import com.jarabrama.tienda.domain.ports.LocalUserPort
import javax.inject.Inject

class SaveTrustedUserUseCase @Inject constructor(
    private val localUserPort: LocalUserPort,
) {
    suspend fun execute(user: User): Result<User> = runCatching {
        localUserPort.saveTrustedUser(user)
    }
}
