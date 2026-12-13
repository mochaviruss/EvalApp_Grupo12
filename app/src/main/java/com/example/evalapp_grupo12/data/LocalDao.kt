package com.example.evalapp_grupo12.data

import com.example.evalapp_grupo12.model.Alumno
import com.example.evalapp_grupo12.model.Evaluacion
import com.example.evalapp_grupo12.model.EvaluacionPendiente
import com.example.evalapp_grupo12.model.Rubrica

interface LocalDao {

    fun guardarAlumnos(alumnos: List<Alumno>)

    fun obtenerAlumnos(): List<Alumno>

    fun guardarRubricas(rubricas: List<Rubrica>)

    fun obtenerRubricas(): List<Rubrica>

    fun guardarEvaluaciones(evaluaciones: List<Evaluacion>)

    fun obtenerEvaluaciones(): List<Evaluacion>

    fun agregarPendiente(evaluacion: Evaluacion)

    fun obtenerPendientes(): List<EvaluacionPendiente>

    fun eliminarPendiente(id: Int)
}
