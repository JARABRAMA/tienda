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
    private val passwordEncryptor: PasswordEncryptor,
) {

    suspend fun execute(username: String, password: String): Result<User> {

        val storedUser = userPort.getUserByUserName(username)
            ?: return invalidCredentials()

        if (!passwordEncryptor.match(password, storedUser.password)) {
            return invalidCredentials()
        }

        return Result.success(storedUser)
    }

    private fun invalidCredentials(): Result<User> = Result.failure(
        InvalidCredentialsException(context.getString(R.string.invalid_credentials)),
    )
}
