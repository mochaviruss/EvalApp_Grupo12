package com.example.evalapp_grupo12.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.evalapp_grupo12.data.UsuarioRepository
import com.example.evalapp_grupo12.logic.Validaciones
import com.example.evalapp_grupo12.model.RecuperarClaveErrores
import com.example.evalapp_grupo12.model.RecuperarClaveUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RecuperarClaveViewModel(private val repository: UsuarioRepository) : ViewModel() {

    private val _estado = MutableStateFlow(RecuperarClaveUiState())
    val estado: StateFlow<RecuperarClaveUiState> = _estado.asStateFlow()

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errores = it.errores.copy(correo = null)) }
    }

    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, errores = it.errores.copy(clave = null)) }
    }

    fun onConfirmarClaveChange(valor: String) {
        _estado.update { it.copy(confirmarClave = valor, errores = it.errores.copy(confirmarClave = null)) }
    }

    fun validarFormulario(): Boolean {
        val estadoActual = _estado.value
        val errores = RecuperarClaveErrores(
            correo = Validaciones.validarCorreo(estadoActual.correo),
            nombre = Validaciones.validarNombre(estadoActual.nombre.trim()),
            clave = Validaciones.validarClave(estadoActual.clave),
            confirmarClave = Validaciones.validarConfirmacion(estadoActual.clave, estadoActual.confirmarClave)
        )

        val hayErrores = listOfNotNull(
            errores.correo,
            errores.nombre,
            errores.clave,
            errores.confirmarClave
        ).isNotEmpty()

        _estado.update { it.copy(errores = errores) }

        return !hayErrores
    }

    fun recuperar(): Boolean {
        if (!validarFormulario()) return false

        val estadoActual = _estado.value
        val usuario = repository.buscarPorCorreo(estadoActual.correo)

        if (usuario == null || !usuario.nombre.equals(estadoActual.nombre.trim(), ignoreCase = true)) {
            _estado.update {
                it.copy(errores = it.errores.copy(correo = "No hay una cuenta con ese correo y ese nombre"))
            }
            return false
        }

        repository.actualizar(usuario.copy(clave = estadoActual.clave))
        _estado.value = RecuperarClaveUiState()
        return true
    }

    class Factory(private val repository: UsuarioRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(RecuperarClaveViewModel::class.java)) {
                return RecuperarClaveViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel no reconocido: ${modelClass.name}")
        }
    }
}
