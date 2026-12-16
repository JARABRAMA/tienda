package com.jarabrama.tienda.domain.model


enum class ProductCategory(val displayName: String) {

    ABARROTES("Abarrotes"),
    LACTEOS_Y_HUEVOS("Lácteos y huevos"),
    CARNES_Y_EMBUTIDOS("Carnes y embutidos"),
    FRUTAS_Y_VERDURAS("Frutas y verduras"),
    PANADERIA("Panadería"),
    CONGELADOS("Congelados"),
    BEBIDAS("Bebidas"),
    SNACKS_Y_DULCES("Snacks y dulces"),
    CEREALES_Y_DESAYUNO("Cereales y desayuno"),
    ASEO_DEL_HOGAR("Aseo del hogar"),
    CUIDADO_PERSONAL("Cuidado personal"),
    PAPELERIA_Y_VARIOS("Papelería y varios"),
    LACTEOS("lacteos");

    override fun toString(): String = displayName
}