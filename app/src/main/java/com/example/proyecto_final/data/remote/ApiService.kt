package com.example.proyecto_final.data.remote

import com.example.proyecto_final.domain.model.Producto
import retrofit2.http.*
import com.example.proyecto_final.data.remote.models.MealDBResponse
import com.example.proyecto_final.data.remote.models.RemoteMockProduct // <-- ¡IMPORTACIÓN FALTANTE!

interface ApiService {

    // --- ENDPOINTS DE TU API LOCAL/MOCK (MockAPI) ---

    // La función ahora devuelve el DTO específico de MockAPI para evitar errores de mapeo de ID.
    @GET("productos")
    suspend fun getProductos(): List<RemoteMockProduct>

    @GET("productos/{id}")
    suspend fun getProductoById(@Path("id") id: String): Producto

    @POST("productos")
    suspend fun createProducto(@Body body: ProductoCreateRequest): Producto

    @PUT("productos/{id}")
    suspend fun updateProducto(
        @Path("id") id: String,
        @Body body: ProductoUpdateRequest
    ): Producto

    @DELETE("productos/{id}")
    suspend fun deleteProducto(@Path("id") id: String): Unit

    // --- NUEVO ENDPOINT PARA TheMealDB ---
    @GET("filter.php")
    suspend fun getDessertMeals(
        @Query("c") category: String = "Dessert"
    ): MealDBResponse

    // El antiguo companion object fue eliminado (¡Correcto!)
}

// Requests (DTOs)
data class ProductoCreateRequest(
    val nombre: String,
    val precio: Double,
    val categoria: String,
    val imagen: String,
    val descripcion: String
)

data class ProductoUpdateRequest(
    val nombre: String,
    val precio: Double,
    val categoria: String,
    val imagen: String,
    val descripcion: String
)