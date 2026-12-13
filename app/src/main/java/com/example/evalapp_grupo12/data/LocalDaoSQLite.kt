package com.example.evalapp_grupo12.data

import android.content.ContentValues
import android.content.Context
import com.example.evalapp_grupo12.model.Alumno
import com.example.evalapp_grupo12.model.Evaluacion
import com.example.evalapp_grupo12.model.EvaluacionPendiente
import com.example.evalapp_grupo12.model.Rubrica
import com.google.gson.Gson

class LocalDaoSQLite(context: Context) : LocalDao {

    private val baseDatos = BaseDatos(context)
    private val gson = Gson()

    override fun guardarAlumnos(alumnos: List<Alumno>) {
        val db = baseDatos.writableDatabase
        db.delete("alumno", null, null)
        for (alumno in alumnos) {
            val valores = ContentValues()
            valores.put("id", alumno.id)
            valores.put("nombre", alumno.nombre)
            valores.put("curso", alumno.curso)
            db.insert("alumno", null, valores)
        }
    }

    override fun obtenerAlumnos(): List<Alumno> {
        val lista = mutableListOf<Alumno>()
        val cursor = baseDatos.readableDatabase.rawQuery(
            "SELECT id, nombre, curso FROM alumno ORDER BY curso, nombre",
            null
        )
        while (cursor.moveToNext()) {
            lista.add(
                Alumno(
                    id = cursor.getLong(0),
                    nombre = cursor.getString(1),
                    curso = cursor.getString(2)
                )
            )
        }
        cursor.close()
        return lista
    }

    override fun guardarRubricas(rubricas: List<Rubrica>) {
        val db = baseDatos.writableDatabase
        db.delete("rubrica", null, null)
        for (rubrica in rubricas) {
            val valores = ContentValues()
            valores.put("id", rubrica.id)
            valores.put("datos", gson.toJson(rubrica))
            db.insert("rubrica", null, valores)
        }
    }

    override fun obtenerRubricas(): List<Rubrica> {
        val lista = mutableListOf<Rubrica>()
        val cursor = baseDatos.readableDatabase.rawQuery("SELECT datos FROM rubrica", null)
        while (cursor.moveToNext()) {
            lista.add(gson.fromJson(cursor.getString(0), Rubrica::class.java))
        }
        cursor.close()
        return lista.sortedBy { it.nombre }
    }

    override fun guardarEvaluaciones(evaluaciones: List<Evaluacion>) {
        val db = baseDatos.writableDatabase
        db.delete("evaluacion", null, null)
        for (evaluacion in evaluaciones) {
            val valores = ContentValues()
            valores.put("id", evaluacion.id)
            valores.put("datos", gson.toJson(evaluacion))
            db.insert("evaluacion", null, valores)
        }
    }

    override fun obtenerEvaluaciones(): List<Evaluacion> {
        val lista = mutableListOf<Evaluacion>()
        val cursor = baseDatos.readableDatabase.rawQuery("SELECT datos FROM evaluacion", null)
        while (cursor.moveToNext()) {
            lista.add(gson.fromJson(cursor.getString(0), Evaluacion::class.java))
        }
        cursor.close()
        return lista.sortedByDescending { it.fecha }
    }

    override fun agregarPendiente(evaluacion: Evaluacion) {
        val valores = ContentValues()
        valores.put("datos", gson.toJson(evaluacion))
        baseDatos.writableDatabase.insert("evaluacion_pendiente", null, valores)
    }

    override fun obtenerPendientes(): List<EvaluacionPendiente> {
        val lista = mutableListOf<EvaluacionPendiente>()
        val cursor = baseDatos.readableDatabase.rawQuery(
            "SELECT id, datos FROM evaluacion_pendiente ORDER BY id",
            null
        )
        while (cursor.moveToNext()) {
            lista.add(
                EvaluacionPendiente(
                    id = cursor.getInt(0),
                    evaluacion = gson.fromJson(cursor.getString(1), Evaluacion::class.java)
                )
            )
        }
        cursor.close()
        return lista
    }

    override fun eliminarPendiente(id: Int) {
        baseDatos.writableDatabase.delete("evaluacion_pendiente", "id = ?", arrayOf(id.toString()))
    }
}
