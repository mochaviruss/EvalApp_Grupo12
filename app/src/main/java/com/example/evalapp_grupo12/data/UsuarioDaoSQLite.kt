package com.example.evalapp_grupo12.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.evalapp_grupo12.model.Usuario

class UsuarioDaoSQLite(context: Context) : UsuarioDao {

    private val baseDatos = BaseDatos(context)

    override fun existeCorreo(correo: String): Boolean {
        val cursor = baseDatos.readableDatabase.rawQuery(
            "SELECT id FROM usuario WHERE correo = ?",
            arrayOf(correo)
        )
        val existe = cursor.count > 0
        cursor.close()
        return existe
    }

    override fun registrar(usuario: Usuario) {
        val valores = ContentValues()
        valores.put("nombre", usuario.nombre)
        valores.put("correo", usuario.correo)
        valores.put("clave", usuario.clave)
        valores.put("rol", usuario.rol)
        valores.put("foto", usuario.foto)
        baseDatos.writableDatabase.insert("usuario", null, valores)
    }

    override fun buscarUsuario(correo: String, clave: String): Usuario? {
        val cursor = baseDatos.readableDatabase.rawQuery(
            "SELECT id, nombre, correo, clave, rol, foto FROM usuario WHERE correo = ? AND clave = ?",
            arrayOf(correo, clave)
        )
        var usuario: Usuario? = null
        if (cursor.moveToFirst()) {
            usuario = leerUsuario(cursor)
        }
        cursor.close()
        return usuario
    }

    override fun buscarPorCorreo(correo: String): Usuario? {
        val cursor = baseDatos.readableDatabase.rawQuery(
            "SELECT id, nombre, correo, clave, rol, foto FROM usuario WHERE correo = ?",
            arrayOf(correo)
        )
        var usuario: Usuario? = null
        if (cursor.moveToFirst()) {
            usuario = leerUsuario(cursor)
        }
        cursor.close()
        return usuario
    }

    override fun listar(): List<Usuario> {
        val lista = mutableListOf<Usuario>()
        val cursor = baseDatos.readableDatabase.rawQuery(
            "SELECT id, nombre, correo, clave, rol, foto FROM usuario ORDER BY nombre",
            null
        )
        while (cursor.moveToNext()) {
            lista.add(leerUsuario(cursor))
        }
        cursor.close()
        return lista
    }

    override fun actualizar(usuario: Usuario) {
        val valores = ContentValues()
        valores.put("nombre", usuario.nombre)
        valores.put("clave", usuario.clave)
        valores.put("rol", usuario.rol)
        valores.put("foto", usuario.foto)
        baseDatos.writableDatabase.update("usuario", valores, "id = ?", arrayOf(usuario.id.toString()))
    }

    override fun eliminar(id: Int) {
        baseDatos.writableDatabase.delete("usuario", "id = ?", arrayOf(id.toString()))
    }

    private fun leerUsuario(cursor: Cursor): Usuario = Usuario(
        id = cursor.getInt(0),
        nombre = cursor.getString(1),
        correo = cursor.getString(2),
        clave = cursor.getString(3),
        rol = cursor.getString(4),
        foto = cursor.getString(5) ?: ""
    )
}
