package com.example.foody.Model

data class RecetaModel(
    val nombre: String = "",
    val ingredientes: List<String> = emptyList(),
    val descripcion: String = "",
    val pasos: List<String> = emptyList(),
    val errorMsg: String? = null
)


fun mostrarTexto(texto: Any) {
    println(texto)
}
