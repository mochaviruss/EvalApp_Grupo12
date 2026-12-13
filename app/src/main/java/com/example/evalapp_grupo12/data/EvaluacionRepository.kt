package com.example.evalapp_grupo12.data

import com.example.evalapp_grupo12.model.Evaluacion

class EvaluacionRepository(private val api: ApiService, private val local: LocalDao) {

    suspend fun listar(): List<Evaluacion> {
        val evaluaciones = api.listarEvaluaciones()
        local.guardarEvaluaciones(evaluaciones)
        return evaluaciones
    }

    fun listarGuardadas(): List<Evaluacion> = local.obtenerEvaluaciones()

    suspend fun guardar(evaluacion: Evaluacion) {
        if (evaluacion.id == 0L) {
            api.crearEvaluacion(evaluacion)
        } else {
            api.actualizarEvaluacion(evaluacion.id, evaluacion)
        }
    }

    suspend fun eliminar(id: Long) {
        api.eliminarEvaluacion(id)
    }

    fun guardarPendiente(evaluacion: Evaluacion) {
        local.agregarPendiente(evaluacion)
    }

    fun listarPendientes(): List<Evaluacion> = local.obtenerPendientes().map { it.evaluacion }

    suspend fun subirPendientes(): Int {
        var subidas = 0
        for (pendiente in local.obtenerPendientes()) {
            guardar(pendiente.evaluacion)
            local.eliminarPendiente(pendiente.id)
            subidas++
        }
        return subidas
    }
}
