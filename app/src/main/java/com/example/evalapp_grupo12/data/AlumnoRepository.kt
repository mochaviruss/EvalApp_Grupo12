package com.example.evalapp_grupo12.data

import com.example.evalapp_grupo12.model.Alumno

class AlumnoRepository(private val api: ApiService, private val local: LocalDao) {

    suspend fun listar(): List<Alumno> {
        val alumnos = api.listarAlumnos()
        local.guardarAlumnos(alumnos)
        return alumnos
    }

    fun listarGuardados(): List<Alumno> = local.obtenerAlumnos()

    suspend fun guardar(alumno: Alumno) {
        if (alumno.id == 0L) {
            api.crearAlumno(alumno)
        } else {
            api.actualizarAlumno(alumno.id, alumno)
        }
    }

    suspend fun eliminar(id: Long) {
        api.eliminarAlumno(id)
    }
}
