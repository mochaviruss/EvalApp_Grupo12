package com.example.evalapp_grupo12

import com.example.evalapp_grupo12.data.EvaluacionRepository
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaluacionRepositoryTest {

    private val api = FakeApiService()
    private val local = FakeLocalDao()
    private val repository = EvaluacionRepository(api, local)

    @Test
    fun listarTraeLasEvaluacionesDelMicroservicio() = runBlocking {
        api.evaluaciones[1] = DatosPrueba.evaluacion()

        val evaluaciones = repository.listar()

        assertEquals(listOf(DatosPrueba.evaluacion()), evaluaciones)
    }

    @Test(expected = IOException::class)
    fun listarConElServidorApagadoLanzaError() {
        runBlocking {
            api.servidorApagado = true

            repository.listar()
        }
    }

    @Test
    fun guardarEvaluacionNuevaUsaPost() = runBlocking {
        repository.guardar(DatosPrueba.evaluacion(id = 0))

        assertEquals(1, api.evaluaciones.size)
        assertTrue(api.evaluaciones.values.first().id > 0)
    }

    @Test
    fun guardarEvaluacionExistenteUsaPut() = runBlocking {
        api.evaluaciones[1] = DatosPrueba.evaluacion()

        repository.guardar(DatosPrueba.evaluacion().copy(nota = 6.0))

        assertEquals(6.0, api.evaluaciones[1]!!.nota, 0.001)
        assertEquals(1, api.evaluaciones.size)
    }

    @Test(expected = IOException::class)
    fun guardarConElServidorApagadoLanzaError() {
        runBlocking {
            api.servidorApagado = true

            repository.guardar(DatosPrueba.evaluacion(id = 0))
        }
    }

    @Test
    fun eliminarBorraEnElMicroservicio() = runBlocking {
        api.evaluaciones[1] = DatosPrueba.evaluacion()

        repository.eliminar(1)

        assertTrue(api.evaluaciones.isEmpty())
    }

    @Test
    fun listarGuardaUnaCopiaEnElCelular() = runBlocking {
        api.evaluaciones[1] = DatosPrueba.evaluacion()

        repository.listar()

        assertEquals(listOf(DatosPrueba.evaluacion()), repository.listarGuardadas())
    }

    @Test
    fun guardarPendienteLaDejaEnElCelular() {
        repository.guardarPendiente(DatosPrueba.evaluacion(id = 0))

        assertEquals(1, repository.listarPendientes().size)
    }

    @Test
    fun subirPendientesLasMandaAlMicroservicioYLasBorraDelCelular() = runBlocking {
        repository.guardarPendiente(DatosPrueba.evaluacion(id = 0))
        repository.guardarPendiente(DatosPrueba.evaluacion(id = 0))

        val subidas = repository.subirPendientes()

        assertEquals(2, subidas)
        assertEquals(2, api.evaluaciones.size)
        assertTrue(repository.listarPendientes().isEmpty())
    }

    @Test
    fun subirPendientesSinConexionLasDejaGuardadas() {
        repository.guardarPendiente(DatosPrueba.evaluacion(id = 0))
        api.servidorApagado = true

        try {
            runBlocking { repository.subirPendientes() }
        } catch (e: IOException) {
        }

        assertEquals(1, repository.listarPendientes().size)
        assertTrue(api.evaluaciones.isEmpty())
    }

    @Test
    fun subirPendienteEditadaUsaPut() = runBlocking {
        api.evaluaciones[1] = DatosPrueba.evaluacion()
        repository.guardarPendiente(DatosPrueba.evaluacion().copy(nota = 6.0))

        repository.subirPendientes()

        assertEquals(1, api.evaluaciones.size)
        assertEquals(6.0, api.evaluaciones[1]!!.nota, 0.001)
    }
}
