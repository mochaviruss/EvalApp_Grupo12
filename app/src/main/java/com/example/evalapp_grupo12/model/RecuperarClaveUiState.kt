package com.example.evalapp_grupo12.model

data class RecuperarClaveUiState(
    val correo: String = "",
    val nombre: String = "",
    val clave: String = "",
    val confirmarClave: String = "",
    val errores: RecuperarClaveErrores = RecuperarClaveErrores()
)

data class RecuperarClaveErrores(
    val correo: String? = null,
    val nombre: String? = null,
    val clave: String? = null,
    val confirmarClave: String? = null
)
