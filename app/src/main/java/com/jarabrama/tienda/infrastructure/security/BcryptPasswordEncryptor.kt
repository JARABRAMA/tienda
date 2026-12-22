package com.jarabrama.tienda.infrastructure.security

import com.jarabrama.tienda.domain.ports.PasswordEncryptor
import javax.inject.Inject
import org.mindrot.jbcrypt.BCrypt

class BcryptPasswordEncryptor @Inject constructor() : PasswordEncryptor {

    override fun encrypt(password: String): String =
        BCrypt.hashpw(password, BCrypt.gensalt())

    override fun match(password: String, encryptedPassword: String): Boolean =
        runCatching { BCrypt.checkpw(password, encryptedPassword) }.getOrDefault(false)
}
