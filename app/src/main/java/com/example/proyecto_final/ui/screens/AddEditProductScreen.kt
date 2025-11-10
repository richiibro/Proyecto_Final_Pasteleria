package com.example.proyecto_final.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.proyecto_final.data.remote.ProductoCreateRequest
import com.example.proyecto_final.data.remote.ProductoUpdateRequest
import com.example.proyecto_final.ui.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    id: String?,              // null = NUEVO, no-null = EDITAR
    vm: ProductoViewModel,
    onBack: () -> Unit
) {
    val original = remember(id) { id?.let { vm.getById(it) } }

    var nombre by rememberSaveable(id) { mutableStateOf(original?.nombre.orEmpty()) }
    var precioTxt by rememberSaveable(id) { mutableStateOf(original?.precio?.toString().orEmpty()) }
    var categoria by rememberSaveable(id) { mutableStateOf(original?.categoria.orEmpty()) }
    var imagen by rememberSaveable(id) { mutableStateOf(original?.imagen.orEmpty()) }
    var descripcion by rememberSaveable(id) { mutableStateOf(original?.descripcion.orEmpty()) }

    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Launcher del Photo Picker (no requiere permisos)
    val pickImage = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imagen = uri.toString()   // guardamos el URI de la foto seleccionada
        }
    }

    val titulo = if (id == null) "Nuevo producto" else "Editar producto"
    val precio = precioTxt.replace(',', '.').toDoubleOrNull()
    val valido = nombre.isNotBlank() && (precio != null && precio > 0.0)

    // Snackbar host y disparador seguro
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(errorMsg) {
        errorMsg?.let {
            snackbarHostState.showSnackbar(message = it, withDismissAction = true)
            errorMsg = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    IconButton(onClick = { if (!loading) onBack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .imePadding()
                ) {
                    Button(
                        onClick = {
                            loading = true
                            errorMsg = null
                            val p = precio ?: 0.0
                            if (id == null) {
                                vm.createProducto(
                                    body = ProductoCreateRequest(
                                        nombre = nombre.trim(),
                                        precio = p,
                                        categoria = categoria.trim(),
                                        imagen = imagen.trim(),
                                        descripcion = descripcion.trim()
                                    )
                                ) {
                                    loading = false
                                    onBack()
                                }
                            } else {
                                vm.updateProducto(
                                    id = id,
                                    body = ProductoUpdateRequest(
                                        nombre = nombre.trim(),
                                        precio = p,
                                        categoria = categoria.trim(),
                                        imagen = imagen.trim(),
                                        descripcion = descripcion.trim()
                                    )
                                ) {
                                    loading = false
                                    onBack()
                                }
                            }
                        },
                        enabled = valido && !loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Guardar")
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Preview de imagen
            if (imagen.isNotBlank()) {
                AsyncImage(
                    model = imagen,
                    contentDescription = "Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 220.dp),
                    contentScale = ContentScale.Crop
                )
            }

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
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = categoria,
                onValueChange = { categoria = it },
                label = { Text("Categoría") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Campo de imagen + botón para galería
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = imagen,
                    onValueChange = { imagen = it },
                    label = { Text("URL / URI de imagen") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(
                    onClick = {
                        pickImage.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Text("Elegir")
                }
            }

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 80.dp)
            )

            // Espacio al final para que el contenido no choque con la bottomBar
            Spacer(Modifier.height(100.dp))
        }
    }
}
