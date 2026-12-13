package com.example.evalapp_grupo12

import com.example.evalapp_grupo12.data.UsuarioRepository
import com.example.evalapp_grupo12.model.Usuario
import com.example.evalapp_grupo12.viewmodel.RecuperarClaveViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecuperarClaveViewModelTest {

    private val dao = FakeUsuarioDao()
    private val viewModel = RecuperarClaveViewModel(UsuarioRepository(dao))

    private val evaluador = Usuario(1, "Evaluador Demo", "evaluador@demo.cl", "demo123", "Evaluador")

    private fun llenarFormulario(correo: String, nombre: String) {
        viewModel.onCorreoChange(correo)
        viewModel.onNombreChange(nombre)
        viewModel.onClaveChange("nueva123")
        viewModel.onConfirmarClaveChange("nueva123")
    }

    @Test
    fun formularioVacioMuestraErrores() {
        assertFalse(viewModel.recuperar())

        val errores = viewModel.estado.value.errores
        assertNotNull(errores.correo)
        assertNotNull(errores.nombre)
        assertNotNull(errores.clave)
    }

    @Test
    fun clavesDistintasMuestraError() {
        llenarFormulario("evaluador@demo.cl", "Evaluador Demo")
        viewModel.onConfirmarClaveChange("otra123")

        assertFalse(viewModel.recuperar())
        assertEquals("Las contraseñas no coinciden", viewModel.estado.value.errores.confirmarClave)
    }

    @Test
    fun correoQueNoExisteMuestraError() {
        dao.usuarios.add(evaluador)
        llenarFormulario("nadie@demo.cl", "Evaluador Demo")

        assertFalse(viewModel.recuperar())
        assertEquals("No hay una cuenta con ese correo y ese nombre", viewModel.estado.value.errores.correo)
    }

    @Test
    fun nombreQueNoCoincideNoCambiaLaClave() {
        dao.usuarios.add(evaluador)
        llenarFormulario("evaluador@demo.cl", "Otra Persona")

        assertFalse(viewModel.recuperar())
        assertEquals("demo123", dao.usuarios[0].clave)
    }

    @Test
    fun datosCorrectosCambianLaClave() {
        dao.usuarios.add(evaluador)
        llenarFormulario(" Evaluador@Demo.cl ", "evaluador demo")

        assertTrue(viewModel.recuperar())
        assertEquals("nueva123", dao.usuarios[0].clave)
        assertEquals("", viewModel.estado.value.correo)
    }

    @Test
    fun escribirDeNuevoBorraElError() {
        viewModel.recuperar()

        viewModel.onCorreoChange("evaluador@demo.cl")
        viewModel.onNombreChange("Evaluador Demo")

        assertNull(viewModel.estado.value.errores.correo)
        assertNull(viewModel.estado.value.errores.nombre)
    }
}
