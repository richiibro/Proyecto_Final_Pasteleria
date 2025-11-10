package com.example.proyecto_final.data.remote.models

import com.google.gson.annotations.SerializedName

// 1. Clase para la respuesta del endpoint de postres
data class MealDBResponse(
    val meals: List<RemoteMealProduct>?
)

// 2. Clase para el producto individual de postres (TheMealDB)
data class RemoteMealProduct(
    @SerializedName("strMeal")
    val name: String,
    @SerializedName("strMealThumb")
    val imageUrl: String,
    @SerializedName("idMeal")
    val id: String
)

// 3. Clase para el producto individual de tu API (MockAPI)
data class RemoteMockProduct(
    val id: String,
    val nombre: String? = null,
    val categoria: String? = null,
    val precio: Double? = null,
    val descripcion: String? = null,
    val imagen: String? = null
)