package com.example.proyecto_final.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proyecto_final.data.remote.ProductoUpdateRequest
import com.example.proyecto_final.ui.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    id: String,
    vm: ProductoViewModel,
    onBack: () -> Unit
) {
    // Cargamos el producto actual para precargar el formulario
    val producto = remember(id) { vm.getById(id) }

    var nombre by rememberSaveable { mutableStateOf(producto?.nombre.orEmpty()) }
    var precioTxt by rememberSaveable { mutableStateOf(producto?.precio?.toString().orEmpty()) }
    var categoria by rememberSaveable { mutableStateOf(producto?.categoria.orEmpty()) }
    var imagen by rememberSaveable { mutableStateOf(producto?.imagen.orEmpty()) }
    var descripcion by rememberSaveable { mutableStateOf(producto?.descripcion.orEmpty()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar producto") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }


    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = precioTxt,
                onValueChange = { precioTxt = it },
                label = { Text("Precio") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = categoria,
                onValueChange = { categoria = it },
                label = { Text("Categoría") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = imagen,
                onValueChange = { imagen = it },
                label = { Text("URL de imagen") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )


            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    val precio = precioTxt.toDoubleOrNull() ?: 0.0
                    val body = ProductoUpdateRequest(
                        nombre = nombre.trim(),
                        precio = precio,
                        categoria = categoria.trim(),
                        imagen = imagen.trim(),
                        descripcion = descripcion.trim()
                    )


                    vm.updateProducto(id, body) {
                        onBack() // vuelve al detalle/catálogo al terminar
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        }
    }
}
