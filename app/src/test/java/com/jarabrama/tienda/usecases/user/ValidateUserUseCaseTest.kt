package com.jarabrama.tienda.usecases.user

import android.content.Context
import com.jarabrama.tienda.R
import com.jarabrama.tienda.domain.exception.InvalidUserException
import com.jarabrama.tienda.domain.model.User
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ValidateUserUseCaseTest {

    private lateinit var context: Context
    private lateinit var useCase: ValidateUserUseCase

    private val messages = mapOf(
        R.string.bank_user_name to "name_blank",
        R.string.at_least_two_names to "at_least_two_names",
        R.string.no_more_than_four_names to "no_more_than_four_names",
        R.string.username_no_blank to "username_blank",
        R.string.no_blank_spaces_in_username to "username_has_spaces",
        R.string.at_least_6_characters to "password_too_short",
        R.string.at_least_one_digit to "password_without_digit",
    )

    @Before
    fun setUp() {
        context = mockk()
        every { context.getString(any<Int>()) } answers {
            messages.getValue(firstArg())
        }
        useCase = ValidateUserUseCase(context)
    }

    // Valid user

    @Test
    fun `a valid user passes validation`() {
        val result = useCase.execute(user())

        assertTrue(result.isSuccess)
    }

    @Test
    fun `two names are accepted`() {
        val result = useCase.execute(user(name = "John Doe"))

        assertTrue(result.isSuccess)
    }

    @Test
    fun `four names are accepted`() {
        val result = useCase.execute(user(name = "John Paul George Ringo"))

        assertTrue(result.isSuccess)
    }

    @Test
    fun `a password of exactly six characters with a digit is accepted`() {
        val result = useCase.execute(user(password = "abc123"))

        assertTrue(result.isSuccess)
    }

    // Name validation

    @Test
    fun `a blank name is rejected`() {
        assertInvalid(user(name = "   "), R.string.bank_user_name)
    }

    @Test
    fun `a name with a single word is rejected`() {
        assertInvalid(user(name = "John"), R.string.at_least_two_names)
    }

    @Test
    fun `a name with more than four words is rejected`() {
        assertInvalid(
            user(name = "John Paul George Ringo Pete"),
            R.string.no_more_than_four_names,
        )
    }

    // Username validation

    @Test
    fun `a blank username is rejected`() {
        assertInvalid(user(username = ""), R.string.username_no_blank)
    }

    @Test
    fun `a username with spaces is rejected`() {
        assertInvalid(user(username = "john doe"), R.string.no_blank_spaces_in_username)
    }

    // Password validation

    @Test
    fun `a password shorter than six characters is rejected`() {
        assertInvalid(user(password = "ab1"), R.string.at_least_6_characters)
    }

    @Test
    fun `a password without a digit is rejected`() {
        assertInvalid(user(password = "abcdef"), R.string.at_least_one_digit)
    }

    private fun user(
        name: String = "John Doe",
        username: String = "jdoe",
        password: String = "secret1",
    ) = User(name = name, username = username, password = password)

    private fun assertInvalid(user: User, expectedMessage: Int) {
        val result = useCase.execute(user)

        assertTrue("Expected validation to fail", result.isFailure)

        val exception = result.exceptionOrNull()
        assertTrue(
            "Expected InvalidUserException but was $exception",
            exception is InvalidUserException,
        )
        assertEquals(messages.getValue(expectedMessage), exception?.message)
    }
}
