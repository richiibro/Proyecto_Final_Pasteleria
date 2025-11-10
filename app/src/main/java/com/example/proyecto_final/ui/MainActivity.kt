package com.example.proyecto_final.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyecto_final.data.local.DatabaseProvider
import com.example.proyecto_final.data.remote.ApiService
import com.example.proyecto_final.data.repository.ProductoRepository
import com.example.proyecto_final.ui.navigation.Routes
import com.example.proyecto_final.ui.screens.AddEditProductScreen
import com.example.proyecto_final.ui.screens.CatalogScreen
import com.example.proyecto_final.ui.screens.DetailScreen
import com.example.proyecto_final.ui.theme.AppTheme
import com.example.proyecto_final.ui.viewmodel.ProductoViewModel
import com.example.proyecto_final.data.remote.RetrofitClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        DatabaseProvider.init(applicationContext)

        setContent {
            AppTheme {
                val nav = rememberNavController()
                val vm = remember {
                    ProductoViewModel(
                        repo = ProductoRepository(
                            // Aquí usamos los dos servicios del RetrofitClient
                            originalApi = RetrofitClient.originalApiService, // Para tu API MockAPI
                            mealDbApi = RetrofitClient.mealDbApiService,     // Para la API TheMealDB
                            dao = DatabaseProvider.db.productoDao()
                        )
                    )
                }

                NavHost(
                    navController = nav,
                    startDestination = Routes.CATALOGO
                ) {
                    // Catálogo
                    composable(Routes.CATALOGO) {
                        CatalogScreen(
                            vm = vm,
                            onOpenDetalle = { id -> nav.navigate(Routes.detalle(id)) },
                            onAddNew = { nav.navigate(Routes.NUEVO) }
                        )
                    }

                    // Detalle
                    composable(
                        route = Routes.DETALLE,
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { be ->
                        val id = be.arguments?.getString("id") ?: ""
                        DetailScreen(
                            id = id,
                            vm = vm,
                            onBack = { nav.popBackStack() },
                            onEdit = { editId -> nav.navigate(Routes.editar(editId)) }
                        )
                    }

                    // Editar existente
                    composable(
                        route = Routes.EDITAR,
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { be ->
                        val id = be.arguments?.getString("id") ?: ""
                        AddEditProductScreen(
                            id = id,
                            vm = vm,
                            onBack = { nav.popBackStack() }
                        )
                    }

                    // Crear nuevo
                    composable(Routes.NUEVO) {
                        AddEditProductScreen(
                            id = null,
                            vm = vm,
                            onBack = { nav.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
