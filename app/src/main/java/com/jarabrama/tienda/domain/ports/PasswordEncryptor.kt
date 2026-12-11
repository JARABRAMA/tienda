package com.jarabrama.tienda.domain.ports

interface PasswordEncryptor {
    fun encrypt(password: String): String

    fun match(password: String, encryptedPassword: String): Boolean
}
