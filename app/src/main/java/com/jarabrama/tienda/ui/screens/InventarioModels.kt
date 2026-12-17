package com.jarabrama.tienda.ui.screens

import java.util.Locale

fun Int.asPrecio(): String =
    "$" + String.format(Locale.US, "%,d", this).replace(',', '.')
