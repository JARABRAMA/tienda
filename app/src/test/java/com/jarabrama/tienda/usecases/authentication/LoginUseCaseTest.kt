package com.jarabrama.tienda.usecases.authentication

import android.content.Context
import com.jarabrama.tienda.R
import com.jarabrama.tienda.domain.exception.InvalidCredentialsException
import com.jarabrama.tienda.domain.exception.InvalidUserException
import com.jarabrama.tienda.domain.model.User
import com.jarabrama.tienda.domain.ports.PasswordEncryptor
import com.jarabrama.tienda.domain.ports.UserPort
import com.jarabrama.tienda.usecases.user.ValidateUserUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var context: Context
    private lateinit var userPort: UserPort
    private lateinit var validateUserUseCase: ValidateUserUseCase
    private lateinit var passwordEncryptor: PasswordEncryptor
    private lateinit var loginUseCase: LoginUseCase

    @Before
    fun setUp() {
        context = mockk()
        userPort = mockk()
        validateUserUseCase = mockk()
        passwordEncryptor = mockk()

        every { context.getString(R.string.invalid_credentials) } returns "credenciales invalidas"
        every { validateUserUseCase.execute(any()) } returns Result.success(Unit)
        every { passwordEncryptor.match(any(), any()) } returns true
        loginUseCase = LoginUseCase(context, userPort, validateUserUseCase, passwordEncryptor)
    }

    @Test
    fun `matching credentials return the stored user`() = runTest {
        val storedUser = user(password = "bcrypt-hash")
        coEvery { userPort.getUserByUserName("jdoe") } returns storedUser

        val result = loginUseCase.execute(user(password = "secret1"))

        assertTrue(result.isSuccess)
        assertSame(storedUser, result.getOrNull())
    }

    @Test
    fun `password is validated with the encryptor match function`() = runTest {
        coEvery { userPort.getUserByUserName("jdoe") } returns user(password = "bcrypt-hash")

        loginUseCase.execute(user(password = "secret1"))

        verify { passwordEncryptor.match("secret1", "bcrypt-hash") }
    }

    @Test
    fun `wrong password returns invalid credentials`() = runTest {
        coEvery { userPort.getUserByUserName("jdoe") } returns user(password = "bcrypt-hash")
        every { passwordEncryptor.match(any(), any()) } returns false

        val result = loginUseCase.execute(user(password = "different456"))

        assertInvalidCredentials(result)
    }

    @Test
    fun `unknown username returns invalid credentials`() = runTest {
        coEvery { userPort.getUserByUserName("jdoe") } returns null

        val result = loginUseCase.execute(user())

        assertInvalidCredentials(result)
    }

    @Test
    fun `user properties are validated before looking up credentials`() = runTest {
        val validationError = InvalidUserException("invalid user")
        every { validateUserUseCase.execute(any()) } returns Result.failure(validationError)

        val result = loginUseCase.execute(user())

        assertTrue(result.isFailure)
        assertSame(validationError, result.exceptionOrNull())
        coVerify(exactly = 0) { userPort.getUserByUserName(any()) }
    }

    private fun assertInvalidCredentials(result: Result<User>) {
        assertTrue(result.isFailure)

        val exception = result.exceptionOrNull()
        assertTrue(
            "Expected InvalidCredentialsException but was $exception",
            exception is InvalidCredentialsException,
        )
        assertEquals("credenciales invalidas", exception?.message)
    }

    private fun user(
        name: String = "John Doe",
        username: String = "jdoe",
        password: String = "secret1",
    ) = User(name = name, username = username, password = password)
}
