package com.jarabrama.tienda.usecases.user

import android.content.Context
import com.jarabrama.tienda.R
import com.jarabrama.tienda.domain.exception.InvalidUserException
import com.jarabrama.tienda.domain.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ValidateUserUseCase @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {

    fun execute(user: User): Result<Unit> {
       return runCatching {
            validateName(user)
            validateUserName(user)
            validatePassword(user)
        }
    }

    private fun validateName(user: User) {
        if (user.name.isBlank())
            throw InvalidUserException(context.getString(R.string.bank_user_name))
        if (user.name.split(' ').size < 2)
            throw InvalidUserException(context.getString(R.string.at_least_two_names))
        if (user.name.split(' ').size > 4)
            throw InvalidUserException(context.getString(R.string.no_more_than_four_names))
    }

    private fun validateUserName(user: User) {
        if (user.username.isBlank())
            throw InvalidUserException(context.getString(R.string.username_no_blank))
        if (user.username.split(' ').size > 1)
            throw InvalidUserException(context.getString(R.string.no_blank_spaces_in_username))
    }

    private fun validatePassword(user: User) {
        if (user.password.length < 6)
            throw InvalidUserException(context.getString(R.string.at_least_6_characters))
        if (user.password.none { it.isDigit() })
            throw InvalidUserException(context.getString(R.string.at_least_one_digit))
    }
}