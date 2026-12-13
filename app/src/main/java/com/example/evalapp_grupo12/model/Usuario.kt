package com.example.evalapp_grupo12.model

data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val clave: String,
    val rol: String,
    val foto: String = ""
) {
    fun permisos(): Rol = Roles.desde(rol)
}
