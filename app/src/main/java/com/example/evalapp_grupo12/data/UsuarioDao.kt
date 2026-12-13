package com.example.evalapp_grupo12.data

import com.example.evalapp_grupo12.model.Usuario

interface UsuarioDao {

    fun existeCorreo(correo: String): Boolean

    fun registrar(usuario: Usuario)

    fun buscarUsuario(correo: String, clave: String): Usuario?

    fun buscarPorCorreo(correo: String): Usuario?

    fun listar(): List<Usuario>

    fun actualizar(usuario: Usuario)

    fun eliminar(id: Int)
}
