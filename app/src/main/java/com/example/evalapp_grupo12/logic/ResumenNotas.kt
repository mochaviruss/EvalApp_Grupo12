package com.example.evalapp_grupo12.logic

import com.example.evalapp_grupo12.model.Evaluacion
import com.example.evalapp_grupo12.model.NotaAsignatura
import com.example.evalapp_grupo12.model.Rubrica
import kotlin.math.roundToInt

object ResumenNotas {

    fun asignaturaDe(evaluacion: Evaluacion, rubricas: List<Rubrica>): String {
        val rubrica = rubricas.firstOrNull { it.id == evaluacion.rubricaId }
        return rubrica?.asignatura ?: evaluacion.rubrica
    }

    fun porAsignatura(evaluaciones: List<Evaluacion>, rubricas: List<Rubrica>): List<NotaAsignatura> {
        val grupos = evaluaciones.groupBy { asignaturaDe(it, rubricas) }
        return grupos.map { (asignatura, lista) ->
            NotaAsignatura(
                asignatura = asignatura,
                cantidad = lista.size,
                promedio = (lista.map { it.nota }.average() * 10).roundToInt() / 10.0
            )
        }.sortedBy { it.asignatura }
    }
}
