package com.jarabrama.tienda.usecases.user

import android.content.Context
import com.jarabrama.tienda.R
import com.jarabrama.tienda.domain.exception.InvalidUserException
import com.jarabrama.tienda.domain.model.User
import com.jarabrama.tienda.domain.ports.PasswordEncryptor
import com.jarabrama.tienda.domain.ports.UserPort
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class CreateUserUseCase @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val userPort: UserPort,
    private val validateUserUseCase: ValidateUserUseCase,
    private val passwordEncryptor: PasswordEncryptor,
) {

    suspend fun execute(user: User): Result<User> {
        validateUserUseCase.execute(user).onFailure { error ->
            return Result.failure(error)
        }

        if (userPort.getUserByUserName(user.username) != null) {
            return Result.failure(
                InvalidUserException(context.getString(R.string.username_already_exists)),
            )
        }

        val userToSave = User(
            id = user.id,
            name = user.name,
            username = user.username,
            password = passwordEncryptor.encrypt(user.password),
        )

        userPort.save(userToSave)

        return Result.success(userToSave)
    }
}
