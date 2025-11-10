package com.example.proyecto_final.util

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String? = null, val cause: Throwable? = null) : Result<Nothing>()
}
