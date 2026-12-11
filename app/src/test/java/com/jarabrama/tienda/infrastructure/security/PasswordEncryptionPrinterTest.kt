package com.jarabrama.tienda.infrastructure.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordEncryptionPrinterTest {

    private val encryptor = BcryptPasswordEncryptor()
    private val printer = PasswordEncryptionPrinter(encryptor)

    @Test
    fun `printEncrypted prints the hash and returns it`() {
        val printed = mutableListOf<String>()

        val hash = printer.printEncrypted("admin", print = { printed += it })

        assertEquals(1, printed.size)
        assertTrue(printed.single().contains(hash))
        assertTrue(encryptor.match("admin", hash))
    }

    @Test
    fun `printEncrypted never prints the plain password`() {
        val printed = mutableListOf<String>()

        printer.printEncrypted("admin", print = { printed += it })

        assertFalse(printed.single().contains("admin"))
    }
}
