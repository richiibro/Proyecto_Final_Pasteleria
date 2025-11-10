package com.example.proyecto_final.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.proyecto_final.ui.viewmodel.ProductoViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    id: String,
    vm: ProductoViewModel,
    onBack: () -> Unit,
    onEdit: (String) -> Unit
) {
    val producto = remember(id) { vm.getById(id) }
    var showConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(producto?.nombre ?: "Detalle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    // Botón Editar
                    if (id.isNotBlank()) {
                        TextButton(onClick = { onEdit(id) }) { Text("Editar") }
                    }
                    // Botón Eliminar
                    if (id.isNotBlank()) {
                        TextButton(onClick = { showConfirm = true }) { Text("Eliminar") }
                    }
                }
            )
        }
    ) { padding ->
        if (producto == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Producto no encontrado")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = producto.imagen.orEmpty(),
                    contentDescription = producto.nombre ?: "Imagen del producto",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
                Text(
                    producto.nombre ?: "Producto sin nombre",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = producto.precio?.let { "$" + "%,.0f".format(it) } ?: "—",
                    style = MaterialTheme.typography.titleMedium
                )
                Divider()
                Text(producto.descripcion.orEmpty(), style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Diálogo de confirmación
        if (showConfirm) {
            AlertDialog(
                onDismissRequest = { showConfirm = false },
                title = { Text("Eliminar producto") },
                text = { Text("¿Seguro que deseas eliminar este producto? Esta acción no se puede deshacer.") },
                confirmButton = {
                    TextButton(onClick = {
                        showConfirm = false
                        vm.deleteProducto(id) {
                            onBack() // volvemos al catálogo tras eliminar
                        }
                    }) { Text("Eliminar") }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirm = false }) { Text("Cancelar") }
                }
            )
        }
    }
}
