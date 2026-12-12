package com.jarabrama.tienda

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jarabrama.tienda.infrastructure.security.BcryptPasswordEncryptor
import com.jarabrama.tienda.infrastructure.security.PasswordEncryptionPrinter
import com.jarabrama.tienda.ui.navigation.TiendaNavHost
import com.jarabrama.tienda.ui.theme.TiendaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val encryptor = BcryptPasswordEncryptor()
        val printer = PasswordEncryptionPrinter(encryptor)

        printer.printEncrypted("admin1234")
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TiendaTheme {
                TiendaNavHost()
            }
        }
    }
}
