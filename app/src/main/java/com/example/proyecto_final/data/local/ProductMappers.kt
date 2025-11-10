package com.example.proyecto_final.data.local

import com.example.proyecto_final.domain.model.Producto
// Asegúrate de que tienes una clase ProductoEntity en data.local

// ¡IMPORTACIONES NECESARIAS DE LOS DTOs REMOTOS!
import com.example.proyecto_final.data.remote.models.RemoteMockProduct
import com.example.proyecto_final.data.remote.models.RemoteMealProduct

fun RemoteMockProduct.toDomain(): Producto {
    return Producto(
        // Uso explícito de 'this' para asegurar que el compilador resuelva los campos del DTO
        id = this.id,
        nombre = this.nombre,
        categoria = this.categoria,
        precio = this.precio,
        descripcion = this.descripcion,
        imagen = this.imagen
    )
}

// --- MAPPEADOR: DE TheMealDB DTO A DOMINIO (se mantiene) ---
fun RemoteMealProduct.toDomain(): Producto {
    return Producto(
        id = this.id,
        nombre = this.name,
        categoria = "Postre", // Categoría fija
        precio = 0.0, // Precio por defecto
        descripcion = "Receta de postre de TheMealDB: ${this.name}",
        imagen = this.imageUrl
    )
}

// --- MAPPEADOR: ENTITY a DOMINIO (se mantiene) ---
fun ProductoEntity.toDomain(): Producto =
    Producto(
        id = id,
        nombre = nombre,
        precio = precio,
        categoria = categoria,
        imagen = imagen,
        descripcion = descripcion
    )

// --- MAPPEADOR: DOMINIO a ENTITY (se mantiene) ---
fun Producto.toEntity(): ProductoEntity =
    ProductoEntity(
        id = id,
        nombre = nombre,
        precio = precio,
        categoria = categoria,
        imagen = imagen,
        descripcion = descripcion
    )