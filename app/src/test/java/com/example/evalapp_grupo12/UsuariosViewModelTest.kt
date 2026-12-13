package com.example.evalapp_grupo12

import com.example.evalapp_grupo12.data.UsuarioRepository
import com.example.evalapp_grupo12.model.Usuario
import com.example.evalapp_grupo12.viewmodel.UsuariosViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class UsuariosViewModelTest {

    private val dao = FakeUsuarioDao()
    private val viewModel = UsuariosViewModel(UsuarioRepository(dao))

    private val admin = Usuario(1, "Administrador Demo", "admin@demo.cl", "demo123", "Administrador")
    private val evaluador = Usuario(2, "Evaluador Demo", "evaluador@demo.cl", "demo123", "Evaluador")

    @Before
    fun preparar() {
        dao.usuarios.add(admin)
        dao.usuarios.add(evaluador)
    }

    @Test
    fun cargarUsuariosTraeTodos() {
        viewModel.cargarUsuarios()

        assertEquals(2, viewModel.estado.value.usuarios.size)
    }

    @Test
    fun cambiarRolDeOtroUsuario() {
        viewModel.cambiarRol(evaluador, "Coordinador", admin.id)

        assertEquals("Coordinador", dao.usuarios[1].rol)
        assertEquals("Evaluador Demo ahora es Coordinador.", viewModel.estado.value.mensaje)
        assertNull(viewModel.estado.value.error)
    }

    @Test
    fun noPuedeCambiarSuPropioRol() {
        viewModel.cambiarRol(admin, "Estudiante", admin.id)

        assertEquals("Administrador", dao.usuarios[0].rol)
        assertEquals("No puedes cambiar tu propio rol.", viewModel.estado.value.error)
    }

    @Test
    fun noAceptaUnRolQueNoExiste() {
        viewModel.cambiarRol(evaluador, "Jefe", admin.id)

        assertEquals("Evaluador", dao.usuarios[1].rol)
        assertEquals("Rol no válido.", viewModel.estado.value.error)
    }

    @Test
    fun eliminarOtroUsuario() {
        viewModel.eliminar(evaluador, admin.id)

        assertEquals(1, dao.usuarios.size)
        assertEquals("Usuario eliminado.", viewModel.estado.value.mensaje)
    }

    @Test
    fun noPuedeEliminarseASiMismo() {
        viewModel.eliminar(admin, admin.id)

        assertEquals(2, dao.usuarios.size)
        assertEquals("No puedes eliminar tu propia cuenta.", viewModel.estado.value.error)
    }
}
