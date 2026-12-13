package com.example.evalapp_grupo12.model

data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val error: String? = null,
    val mensaje: String? = null
)
