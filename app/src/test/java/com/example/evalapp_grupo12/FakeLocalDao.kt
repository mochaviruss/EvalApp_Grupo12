package com.example.evalapp_grupo12

import com.example.evalapp_grupo12.data.LocalDao
import com.example.evalapp_grupo12.model.Alumno
import com.example.evalapp_grupo12.model.Evaluacion
import com.example.evalapp_grupo12.model.EvaluacionPendiente
import com.example.evalapp_grupo12.model.Rubrica

class FakeLocalDao : LocalDao {

    var alumnos = listOf<Alumno>()
    var rubricas = listOf<Rubrica>()
    var evaluaciones = listOf<Evaluacion>()
    val pendientes = mutableListOf<EvaluacionPendiente>()
    private var siguienteId = 1

    override fun guardarAlumnos(alumnos: List<Alumno>) {
        this.alumnos = alumnos
    }

    override fun obtenerAlumnos(): List<Alumno> = alumnos

    override fun guardarRubricas(rubricas: List<Rubrica>) {
        this.rubricas = rubricas
    }

    override fun obtenerRubricas(): List<Rubrica> = rubricas

    override fun guardarEvaluaciones(evaluaciones: List<Evaluacion>) {
        this.evaluaciones = evaluaciones
    }

    override fun obtenerEvaluaciones(): List<Evaluacion> = evaluaciones

    override fun agregarPendiente(evaluacion: Evaluacion) {
        pendientes.add(EvaluacionPendiente(siguienteId++, evaluacion))
    }

    override fun obtenerPendientes(): List<EvaluacionPendiente> = pendientes.toList()

    override fun eliminarPendiente(id: Int) {
        pendientes.removeAll { it.id == id }
    }
}
