package com.example.proyecto_final.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_final.data.remote.ProductoCreateRequest
import com.example.proyecto_final.data.remote.ProductoUpdateRequest
import com.example.proyecto_final.data.repository.ProductoRepository
import com.example.proyecto_final.domain.model.Producto
import com.example.proyecto_final.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest

data class ProductoUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val productos: List<Producto> = emptyList()
)

class ProductoViewModel(
    private val repo: ProductoRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(ProductoUiState())
    val ui: StateFlow<ProductoUiState> = _ui

    init {
        // Observa cambios de Room en tiempo real
        viewModelScope.launch {
            repo.observeProductos().collectLatest { list ->
                _ui.value = _ui.value.copy(productos = list)
            }
        }
        // Carga inicial desde API -> Room
        cargar()
    }

    /**
     * Sincroniza productos llamando a la API original (refreshProductos)
     * y la nueva API de postres (fetchRemoteDessertProducts).
     * Ambos guardan los datos en ROOM, lo que activa el observer de arriba.
     */
    fun cargar() {
        _ui.value = _ui.value.copy(loading = true, error = null)
        viewModelScope.launch {

            // 1. Carga los productos de tu API original
            val resultOriginal = repo.refreshProductos()

            // 2. Carga los postres de la API TheMealDB
            val resultDesserts = repo.fetchRemoteDessertProducts()

            // 3. Manejo de errores (si alguna de las dos falló)
            if (resultOriginal is Result.Error || resultDesserts is Result.Error) {
                val errorMessage = (resultOriginal as? Result.Error)?.message
                    ?: (resultDesserts as? Result.Error)?.message
                    ?: "Error desconocido al sincronizar datos."

                _ui.value = _ui.value.copy(
                    loading = false,
                    error = errorMessage
                )
            } else {
                // Si ambos tuvieron éxito o al menos uno lo tuvo y el otro es Success(Unit)
                _ui.value = _ui.value.copy(loading = false)

                // Los datos ya están en ROOM, y el 'collectLatest' los actualizará automáticamente en _ui.
            }
        }
    }

    // --- El resto de tus funciones se mantienen igual ---

    fun getById(id: String): Producto? =
        _ui.value.productos.firstOrNull { it.id == id }

    fun createProducto(body: ProductoCreateRequest, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            when (repo.createProducto(body)) {
                is Result.Success -> { cargar(); onDone() }
                is Result.Error   -> _ui.value = _ui.value.copy(error = "No se pudo crear")
            }
        }
    }

    fun updateProducto(id: String, body: ProductoUpdateRequest, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            when (repo.updateProducto(id, body)) {
                is Result.Success -> { cargar(); onDone() }
                is Result.Error   -> _ui.value = _ui.value.copy(error = "No se pudo actualizar")
            }
        }
    }

    fun deleteProducto(id: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            when (repo.deleteProducto(id)) {
                is Result.Success -> { cargar(); onDone() }
                is Result.Error   -> _ui.value = _ui.value.copy(error = "No se pudo eliminar")
            }
        }
    }
}