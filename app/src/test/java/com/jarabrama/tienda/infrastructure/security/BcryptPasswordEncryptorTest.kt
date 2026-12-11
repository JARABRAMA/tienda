package com.jarabrama.tienda.infrastructure.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BcryptPasswordEncryptorTest {

    private val encryptor = BcryptPasswordEncryptor()

    @Test
    fun `encrypt returns a bcrypt hash`() {
        val hash = encryptor.encrypt("secret1")

        assertTrue(hash.startsWith("$2"))
        assertNotEquals("secret1", hash)
    }

    @Test
    fun `match returns true for the correct password`() {
        val hash = encryptor.encrypt("secret1")

        assertTrue(encryptor.match("secret1", hash))
    }

    @Test
    fun `match returns false for a wrong password`() {
        val hash = encryptor.encrypt("secret1")

        assertFalse(encryptor.match("secret2", hash))
    }

    @Test
    fun `match returns false for an invalid hash`() {
        assertFalse(encryptor.match("secret1", "not-a-bcrypt-hash"))
    }

    @Test
    fun `encrypt uses a different salt each time`() {
        val first = encryptor.encrypt("secret1")
        val second = encryptor.encrypt("secret1")

        assertNotEquals(first, second)
        assertTrue(encryptor.match("secret1", first))
        assertTrue(encryptor.match("secret1", second))
    }
}
