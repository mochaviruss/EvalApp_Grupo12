package com.example.evalapp_grupo12.model

abstract class Rol(val nombre: String) {

    abstract fun descripcion(): String

    open fun puedeEvaluar(): Boolean = true

    open fun puedeVerRubricas(): Boolean = true

    open fun puedeUsarDocumentos(): Boolean = true

    open fun puedeEditarRubricas(): Boolean = false

    open fun puedeEditarAlumnos(): Boolean = false

    open fun puedeEliminarEvaluaciones(): Boolean = false

    open fun puedeAdministrarUsuarios(): Boolean = false

    open fun evaluacionesVisibles(evaluaciones: List<Evaluacion>, nombreUsuario: String): List<Evaluacion> =
        evaluaciones
}

class Administrador : Rol("Administrador") {

    override fun descripcion(): String = "Administra los usuarios y puede hacer todo en la app."

    override fun puedeEditarRubricas(): Boolean = true

    override fun puedeEditarAlumnos(): Boolean = true

    override fun puedeEliminarEvaluaciones(): Boolean = true

    override fun puedeAdministrarUsuarios(): Boolean = true
}

class Coordinador : Rol("Coordinador") {

    override fun descripcion(): String = "Crea rúbricas, registra alumnos y revisa todas las evaluaciones."

    override fun puedeEditarRubricas(): Boolean = true

    override fun puedeEditarAlumnos(): Boolean = true

    override fun puedeEliminarEvaluaciones(): Boolean = true
}

class Evaluador : Rol("Evaluador") {

    override fun descripcion(): String = "Evalúa a los alumnos en terreno con las rúbricas."
}

class Estudiante : Rol("Estudiante") {

    override fun descripcion(): String = "Solo puede ver sus asignaturas y sus notas."

    override fun puedeEvaluar(): Boolean = false

    override fun puedeVerRubricas(): Boolean = false

    override fun puedeUsarDocumentos(): Boolean = false

    override fun evaluacionesVisibles(evaluaciones: List<Evaluacion>, nombreUsuario: String): List<Evaluacion> =
        evaluaciones.filter { it.alumno.equals(nombreUsuario.trim(), ignoreCase = true) }
}

object Roles {

    val todos: List<Rol> = listOf(Administrador(), Coordinador(), Evaluador(), Estudiante())

    val paraRegistro: List<String> = listOf("Evaluador", "Estudiante")

    fun desde(nombre: String): Rol = todos.firstOrNull { it.nombre == nombre } ?: Estudiante()
}
