package com.example.evalapp_grupo12

import com.example.evalapp_grupo12.logic.ResumenNotas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResumenNotasTest {

    private val rubricas = listOf(DatosPrueba.rubrica)

    @Test
    fun usaLaAsignaturaDeLaRubrica() {
        val asignatura = ResumenNotas.asignaturaDe(DatosPrueba.evaluacion(), rubricas)

        assertEquals("Comunicación oral", asignatura)
    }

    @Test
    fun siNoEncuentraLaRubricaUsaSuNombre() {
        val evaluacion = DatosPrueba.evaluacion().copy(rubricaId = 99, rubrica = "Otra rúbrica")

        assertEquals("Otra rúbrica", ResumenNotas.asignaturaDe(evaluacion, rubricas))
    }

    @Test
    fun calculaElPromedioPorAsignatura() {
        val evaluaciones = listOf(
            DatosPrueba.evaluacion(id = 1).copy(nota = 5.0),
            DatosPrueba.evaluacion(id = 2).copy(nota = 6.5)
        )

        val resumen = ResumenNotas.porAsignatura(evaluaciones, rubricas)

        assertEquals(1, resumen.size)
        assertEquals("Comunicación oral", resumen[0].asignatura)
        assertEquals(2, resumen[0].cantidad)
        assertEquals(5.8, resumen[0].promedio, 0.001)
    }

    @Test
    fun separaLasAsignaturas() {
        val evaluaciones = listOf(
            DatosPrueba.evaluacion(id = 1),
            DatosPrueba.evaluacion(id = 2).copy(rubricaId = 99, rubrica = "Ensayo")
        )

        val resumen = ResumenNotas.porAsignatura(evaluaciones, rubricas)

        assertEquals(listOf("Comunicación oral", "Ensayo"), resumen.map { it.asignatura })
    }

    @Test
    fun sinEvaluacionesNoHayResumen() {
        assertTrue(ResumenNotas.porAsignatura(emptyList(), rubricas).isEmpty())
    }
}
