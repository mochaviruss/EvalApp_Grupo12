package com.example.evalapp_grupo12.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.evalapp_grupo12.model.Documento

class DocumentoRepository(context: Context) {

    private val baseDatos = BaseDatos(context)

    fun agregarDocumento(documento: Documento) {
        val valores = ContentValues()
        valores.put("usuario_id", documento.usuarioId)
        valores.put("titulo", documento.titulo)
        valores.put("tipo", documento.tipo)
        valores.put("uri", documento.uri)
        valores.put("rubrica_id", documento.rubricaId)
        baseDatos.writableDatabase.insert("documento", null, valores)
    }

    fun obtenerDocumentos(usuarioId: Int): List<Documento> {
        val lista = mutableListOf<Documento>()
        val cursor = baseDatos.readableDatabase.rawQuery(
            "SELECT id, usuario_id, titulo, tipo, uri, rubrica_id FROM documento WHERE usuario_id = ?",
            arrayOf(usuarioId.toString())
        )
        while (cursor.moveToNext()) {
            lista.add(leerDocumento(cursor))
        }
        cursor.close()
        return lista
    }

    fun obtenerDocumentoDeRubrica(rubricaId: Long): Documento? {
        val cursor = baseDatos.readableDatabase.rawQuery(
            "SELECT id, usuario_id, titulo, tipo, uri, rubrica_id FROM documento WHERE rubrica_id = ? ORDER BY id DESC",
            arrayOf(rubricaId.toString())
        )
        var documento: Documento? = null
        if (cursor.moveToFirst()) {
            documento = leerDocumento(cursor)
        }
        cursor.close()
        return documento
    }

    fun quitarDocumentosDeRubrica(rubricaId: Long) {
        val valores = ContentValues()
        valores.put("rubrica_id", 0)
        baseDatos.writableDatabase.update("documento", valores, "rubrica_id = ?", arrayOf(rubricaId.toString()))
    }

    fun asignarRubrica(documentoId: Int, rubricaId: Long) {
        val valores = ContentValues()
        valores.put("rubrica_id", rubricaId)
        baseDatos.writableDatabase.update("documento", valores, "id = ?", arrayOf(documentoId.toString()))
    }

    fun eliminarDocumento(id: Int) {
        baseDatos.writableDatabase.delete("documento", "id = ?", arrayOf(id.toString()))
    }

    private fun leerDocumento(cursor: Cursor): Documento = Documento(
        id = cursor.getInt(0),
        usuarioId = cursor.getInt(1),
        titulo = cursor.getString(2),
        tipo = cursor.getString(3),
        uri = cursor.getString(4),
        rubricaId = cursor.getLong(5)
    )
}
