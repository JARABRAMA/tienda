package com.jarabrama.tienda.infrastructure.security

import android.util.Log
import com.jarabrama.tienda.domain.ports.PasswordEncryptor
import javax.inject.Inject

/**
 * Encrypts a password and prints the resulting hash.
 *
 * Only the hash is printed, never the plain password, so this is safe to use for
 * debugging the encryption flow (for example from LoginViewModel).
 */
class PasswordEncryptionPrinter @Inject constructor(
    private val encryptor: PasswordEncryptor,
) {

    /**
     * Encrypts [password], prints the hash and returns it.
     *
     * @param password the plain password to encrypt.
     * @param tag logcat tag to use.
     * @param print receiver used to output the message; defaults to [Log.d].
     */
    fun printEncrypted(
        password: String,
        tag: String = TAG,
        print: (String) -> Unit = { message -> Log.d(tag, message) },
    ): String {
        val encryptedPassword = encryptor.encrypt(password)
        print("encrypted password: $encryptedPassword")
        return encryptedPassword
    }

    companion object {
        const val TAG: String = "PasswordEncryption"
    }
}
