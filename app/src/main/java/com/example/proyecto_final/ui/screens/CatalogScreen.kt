package com.example.proyecto_final.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.proyecto_final.domain.model.Producto
import com.example.proyecto_final.ui.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    vm: ProductoViewModel,
    onOpenDetalle: (String) -> Unit,
    onAddNew: () -> Unit = {}
) {




    val state by vm.ui.collectAsState()

    val topBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(topBarScrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("Catálogo") },
                scrollBehavior = topBarScrollBehavior
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddNew) {
                Icon(Icons.Filled.Add, contentDescription = "Nuevo")
            }
        }
    ) { padding ->

        when {
            state.loading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            state.error != null -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Ocurrió un error al cargar.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    state.error ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
                Button(onClick = { vm.cargar() }) { Text("Reintentar") }
            }

            else -> {
                val productos: List<Producto> = state.productos

                if (productos.isEmpty()) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Aún no hay productos", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("Toca el botón + para agregar uno.", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(productos) { p: Producto ->
                            ProductoItemCard(p) {
                                // Aseguramos String aunque el id sea Int?
                                val idSeguro = p.id?.toString()?.takeIf { it.isNotBlank() } ?: return@ProductoItemCard
                                onOpenDetalle(idSeguro)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductoItemCard(p: Producto, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(Modifier.padding(12.dp)) {
            AsyncImage(
                model = p.imagen ?: "",
                contentDescription = p.nombre ?: "Producto",
                modifier = Modifier
                    .size(76.dp)
                    .clip(MaterialTheme.shapes.small)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    p.nombre ?: "Producto sin nombre",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(p.categoria ?: "—", style = MaterialTheme.typography.bodySmall)

                val precioTexto = p.precio?.let { "$${"%,.0f".format(it)}" } ?: "—"
                Text(precioTexto, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
