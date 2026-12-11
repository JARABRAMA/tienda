package com.jarabrama.tienda.usecases.user

import android.content.Context
import com.jarabrama.tienda.R
import com.jarabrama.tienda.domain.exception.InvalidUserException
import com.jarabrama.tienda.domain.model.User
import com.jarabrama.tienda.domain.ports.PasswordEncryptor
import com.jarabrama.tienda.domain.ports.UserPort
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import java.util.UUID
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CreateUserUseCaseTest {

    private lateinit var context: Context
    private lateinit var userPort: UserPort
    private lateinit var validateUserUseCase: ValidateUserUseCase
    private lateinit var passwordEncryptor: PasswordEncryptor
    private lateinit var createUserUseCase: CreateUserUseCase

    @Before
    fun setUp() {
        context = mockk()
        userPort = mockk()
        validateUserUseCase = mockk()
        passwordEncryptor = mockk()

        every { context.getString(R.string.username_already_exists) } returns "username already exists"
        every { validateUserUseCase.execute(any()) } returns Result.success(Unit)
        every { passwordEncryptor.encrypt(any()) } answers { "encrypted:${firstArg<String>()}" }
        coEvery { userPort.getUserByUserName(any()) } returns null
        coEvery { userPort.save(any()) } returns Unit

        createUserUseCase =
            CreateUserUseCase(context, userPort, validateUserUseCase, passwordEncryptor)
    }

    @Test
    fun `a valid user is saved with the encrypted password`() = runTest {
        val input = user(password = "secret1")
        val savedUser = slot<User>()
        coEvery { userPort.save(capture(savedUser)) } returns Unit

        val result = createUserUseCase.execute(input)

        assertTrue(result.isSuccess)
        assertEquals("encrypted:secret1", savedUser.captured.password)
        assertEquals(input.name, savedUser.captured.name)
        assertEquals(input.username, savedUser.captured.username)
        assertSame(savedUser.captured, result.getOrNull())
    }

    @Test
    fun `the plain password is encrypted before saving`() = runTest {
        createUserUseCase.execute(user(password = "secret1"))

        verify { passwordEncryptor.encrypt("secret1") }
    }

    @Test
    fun `the user id is preserved`() = runTest {
        val id = UUID.randomUUID()
        val savedUser = slot<User>()
        coEvery { userPort.save(capture(savedUser)) } returns Unit

        createUserUseCase.execute(user(id = id))

        assertEquals(id, savedUser.captured.id)
    }

    @Test
    fun `an invalid user is not saved`() = runTest {
        val validationError = InvalidUserException("invalid user")
        every { validateUserUseCase.execute(any()) } returns Result.failure(validationError)

        val result = createUserUseCase.execute(user())

        assertTrue(result.isFailure)
        assertSame(validationError, result.exceptionOrNull())
        coVerify(exactly = 0) { userPort.getUserByUserName(any()) }
        coVerify(exactly = 0) { userPort.save(any()) }
    }

    @Test
    fun `an existing username is rejected`() = runTest {
        coEvery { userPort.getUserByUserName("jdoe") } returns user()

        val result = createUserUseCase.execute(user())

        assertTrue(result.isFailure)

        val exception = result.exceptionOrNull()
        assertTrue(
            "Expected InvalidUserException but was $exception",
            exception is InvalidUserException,
        )
        assertEquals("username already exists", exception?.message)
        coVerify(exactly = 0) { userPort.save(any()) }
        verify(exactly = 0) { passwordEncryptor.encrypt(any()) }
    }

    private fun user(
        id: UUID? = null,
        name: String = "John Doe",
        username: String = "jdoe",
        password: String = "secret1",
    ) = User(id = id, name = name, username = username, password = password)
}
