package com.example.evalapp_grupo12

import com.example.evalapp_grupo12.model.Administrador
import com.example.evalapp_grupo12.model.Coordinador
import com.example.evalapp_grupo12.model.Estudiante
import com.example.evalapp_grupo12.model.Evaluador
import com.example.evalapp_grupo12.model.Rol
import com.example.evalapp_grupo12.model.Roles
import com.example.evalapp_grupo12.model.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolTest {

    private val lista = listOf(
        DatosPrueba.evaluacion(id = 1),
        DatosPrueba.evaluacion(id = 2).copy(alumno = "Diego Muñoz Vera")
    )

    @Test
    fun hayCuatroRolesDistintos() {
        assertEquals(
            listOf("Administrador", "Coordinador", "Evaluador", "Estudiante"),
            Roles.todos.map { it.nombre }
        )
    }

    @Test
    fun administradorPuedeHacerTodo() {
        val rol: Rol = Administrador()

        assertTrue(rol.puedeEvaluar())
        assertTrue(rol.puedeEditarRubricas())
        assertTrue(rol.puedeEditarAlumnos())
        assertTrue(rol.puedeEliminarEvaluaciones())
        assertTrue(rol.puedeAdministrarUsuarios())
    }

    @Test
    fun coordinadorNoAdministraUsuarios() {
        val rol: Rol = Coordinador()

        assertTrue(rol.puedeEditarRubricas())
        assertTrue(rol.puedeEditarAlumnos())
        assertTrue(rol.puedeEliminarEvaluaciones())
        assertFalse(rol.puedeAdministrarUsuarios())
    }

    @Test
    fun evaluadorSoloEvalua() {
        val rol: Rol = Evaluador()

        assertTrue(rol.puedeEvaluar())
        assertFalse(rol.puedeEditarRubricas())
        assertFalse(rol.puedeEditarAlumnos())
        assertFalse(rol.puedeEliminarEvaluaciones())
        assertFalse(rol.puedeAdministrarUsuarios())
    }

    @Test
    fun estudianteNoPuedeEvaluar() {
        val rol: Rol = Estudiante()

        assertFalse(rol.puedeEvaluar())
        assertFalse(rol.puedeEditarRubricas())
        assertFalse(rol.puedeAdministrarUsuarios())
    }

    @Test
    fun estudianteNoVeRubricasNiDocumentos() {
        val rol: Rol = Estudiante()

        assertFalse(rol.puedeVerRubricas())
        assertFalse(rol.puedeUsarDocumentos())
        assertFalse(rol.puedeEditarAlumnos())
        assertFalse(rol.puedeEliminarEvaluaciones())
    }

    @Test
    fun losDemasRolesVenRubricasYDocumentos() {
        for (rol in listOf(Administrador(), Coordinador(), Evaluador())) {
            assertTrue(rol.puedeVerRubricas())
            assertTrue(rol.puedeUsarDocumentos())
        }
    }

    @Test
    fun estudianteSoloVeSusEvaluaciones() {
        val visibles = Estudiante().evaluacionesVisibles(lista, "camila rojas soto")

        assertEquals(1, visibles.size)
        assertEquals("Camila Rojas Soto", visibles[0].alumno)
    }

    @Test
    fun losDemasRolesVenTodasLasEvaluaciones() {
        for (rol in listOf(Administrador(), Coordinador(), Evaluador())) {
            assertEquals(2, rol.evaluacionesVisibles(lista, "Otra Persona").size)
        }
    }

    @Test
    fun cadaRolTieneSuDescripcion() {
        val descripciones = Roles.todos.map { it.descripcion() }

        assertEquals(4, descripciones.distinct().size)
    }

    @Test
    fun desdeBuscaElRolPorNombre() {
        assertTrue(Roles.desde("Coordinador") is Coordinador)
        assertTrue(Roles.desde("Administrador") is Administrador)
    }

    @Test
    fun unRolDesconocidoQuedaComoEstudiante() {
        assertTrue(Roles.desde("Docente") is Estudiante)
    }

    @Test
    fun elUsuarioEntregaSusPermisos() {
        val usuario = Usuario(1, "Evaluador Demo", "evaluador@demo.cl", "demo123", "Evaluador")

        assertEquals("Evaluador", usuario.permisos().nombre)
        assertTrue(usuario.permisos().puedeEvaluar())
    }
}
