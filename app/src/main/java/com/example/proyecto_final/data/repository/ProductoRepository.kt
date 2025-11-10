package com.example.proyecto_final.data.repository

import com.example.proyecto_final.data.local.ProductoDao
import com.example.proyecto_final.data.local.toDomain
import com.example.proyecto_final.data.local.toEntity
import com.example.proyecto_final.data.local.toDomain as RemoteToDomain
import com.example.proyecto_final.data.remote.ApiService
import com.example.proyecto_final.data.remote.ProductoCreateRequest
import com.example.proyecto_final.data.remote.ProductoUpdateRequest
import com.example.proyecto_final.domain.model.Producto
import com.example.proyecto_final.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductoRepository(
    private val originalApi: ApiService,
    private val mealDbApi: ApiService,
    private val dao: ProductoDao
) {
    suspend fun fetchRemoteDessertProducts(): Result<Unit> {
        return try {
            val response = mealDbApi.getDessertMeals()
            val remoteProductsToEntity = response.meals
                ?.map { remoteMealProduct ->
                    remoteMealProduct.RemoteToDomain().toEntity()
                }
                ?: emptyList()

            dao.upsertAll(remoteProductsToEntity)

            Result.Success(Unit)
        } catch (e: Exception) {
            println("Error al cargar productos de pastelería remotos: ${e.message}")
            Result.Error("Error al cargar productos de pastelería remotos", e)
        }
    }
    fun observeProductos(): Flow<List<Producto>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

// En ProductoRepository.kt

    suspend fun refreshProductos(): Result<Unit> {
        return try {
            val remotos = originalApi.getProductos() // Devuelve List<RemoteMockProduct>

            dao.upsertAll(
                // Mapeamos a Producto (Dominio) y luego a ProductoEntity (BD)
                remotos.map { it.toDomain().toEntity() }
            )
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error("Error al sincronizar productos", e)
        }
    }

    suspend fun getProductoById(id: String): Result<Producto> {
        return try {
            // 6. CAMBIO: Usamos la instancia 'originalApi'
            val p = originalApi.getProductoById(id)
            dao.upsert(p.toEntity())
            Result.Success(p)
        } catch (e: Exception) {
            // fallback local si hay
            val local = dao.getById(id)?.toDomain()
            if (local != null) Result.Success(local)
            else Result.Error("Error al obtener detalle", e)
        }
    }

    suspend fun createProducto(body: ProductoCreateRequest): Result<Producto> {
        return try {
            // 7. CAMBIO: Usamos la instancia 'originalApi'
            val created = originalApi.createProducto(body)
            dao.upsert(created.toEntity())
            Result.Success(created)
        } catch (e: Exception) {
            Result.Error("Error al crear producto", e)
        }
    }

    suspend fun updateProducto(id: String, body: ProductoUpdateRequest): Result<Producto> {
        return try {
            // 8. CAMBIO: Usamos la instancia 'originalApi'
            val updated = originalApi.updateProducto(id, body)
            dao.upsert(updated.toEntity())
            Result.Success(updated)
        } catch (e: Exception) {
            Result.Error("Error al actualizar producto", e)
        }
    }

    suspend fun deleteProducto(id: String): Result<Unit> {
        return try {
            // 9. CAMBIO: Usamos la instancia 'originalApi'
            originalApi.deleteProducto(id)
            dao.deleteById(id)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error("Error al eliminar producto", e)
        }
    }
}