package com.example.proyecto_final.domain.model

data class Producto(
    val id: String,
    val nombre: String? = null,
    val categoria: String? = null,
    val precio: Double? = null,
    val descripcion: String? = null,
    var imagen: String? = null
)