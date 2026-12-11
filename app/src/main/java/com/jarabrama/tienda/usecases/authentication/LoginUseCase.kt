package com.jarabrama.tienda.usecases.authentication

import android.content.Context
import com.jarabrama.tienda.R
import com.jarabrama.tienda.domain.exception.InvalidCredentialsException
import com.jarabrama.tienda.domain.model.User
import com.jarabrama.tienda.domain.ports.PasswordEncryptor
import com.jarabrama.tienda.domain.ports.UserPort
import com.jarabrama.tienda.usecases.user.ValidateUserUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val userPort: UserPort,
    private val validateUserUseCase: ValidateUserUseCase,
    private val passwordEncryptor: PasswordEncryptor,
) {

    suspend fun execute(user: User): Result<User> {
        validateUserUseCase.execute(user).onFailure { error ->
            return Result.failure(error)
        }

        val storedUser = userPort.getUserByUserName(user.username)
            ?: return invalidCredentials()

        if (!passwordEncryptor.match(user.password, storedUser.password)) {
            return invalidCredentials()
        }

        return Result.success(storedUser)
    }

    private fun invalidCredentials(): Result<User> = Result.failure(
        InvalidCredentialsException(context.getString(R.string.invalid_credentials)),
    )
}
