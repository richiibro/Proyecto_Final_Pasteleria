package com.example.proyecto_final.ui.navigation

object Routes {
    const val CATALOGO = "catalogo"
    const val DETALLE  = "detalle/{id}"
    const val EDITAR   = "editar/{id}"
    const val NUEVO = "nuevo"
    fun detalle(id: String) = "detalle/$id"
    fun editar(id: String)  = "editar/$id"
}
