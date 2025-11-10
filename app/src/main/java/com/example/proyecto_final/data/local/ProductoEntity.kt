package com.example.proyecto_final.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey val id: String,
    val nombre: String?,
    val categoria: String?,
    val precio: Double?,
    val descripcion: String?,
    val imagen: String?
)
