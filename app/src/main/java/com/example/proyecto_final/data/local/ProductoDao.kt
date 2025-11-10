package com.example.proyecto_final.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos ORDER BY nombre")
    fun observeAll(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProductoEntity?

    @Upsert
    suspend fun upsertAll(items: List<ProductoEntity>)

    @Upsert
    suspend fun upsert(item: ProductoEntity)

    @Query("DELETE FROM productos WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM productos")
    suspend fun clear()
}
