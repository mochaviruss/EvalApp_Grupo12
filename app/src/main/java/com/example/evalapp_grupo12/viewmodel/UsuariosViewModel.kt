package com.example.evalapp_grupo12.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.evalapp_grupo12.data.UsuarioRepository
import com.example.evalapp_grupo12.model.Roles
import com.example.evalapp_grupo12.model.Usuario
import com.example.evalapp_grupo12.model.UsuariosUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class UsuariosViewModel(private val repository: UsuarioRepository) : ViewModel() {

    private val _estado = MutableStateFlow(UsuariosUiState())
    val estado: StateFlow<UsuariosUiState> = _estado.asStateFlow()

    fun cargarUsuarios() {
        _estado.update { it.copy(usuarios = repository.listar(), error = null) }
    }

    fun cambiarRol(usuario: Usuario, rol: String, idActual: Int) {
        if (usuario.id == idActual) {
            _estado.update { it.copy(error = "No puedes cambiar tu propio rol.", mensaje = null) }
            return
        }
        if (Roles.todos.none { it.nombre == rol }) {
            _estado.update { it.copy(error = "Rol no válido.", mensaje = null) }
            return
        }
        repository.actualizar(usuario.copy(rol = rol))
        _estado.update {
            it.copy(usuarios = repository.listar(), error = null, mensaje = "${usuario.nombre} ahora es $rol.")
        }
    }

    fun eliminar(usuario: Usuario, idActual: Int) {
        if (usuario.id == idActual) {
            _estado.update { it.copy(error = "No puedes eliminar tu propia cuenta.", mensaje = null) }
            return
        }
        repository.eliminar(usuario.id)
        _estado.update {
            it.copy(usuarios = repository.listar(), error = null, mensaje = "Usuario eliminado.")
        }
    }

    class Factory(private val repository: UsuarioRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(UsuariosViewModel::class.java)) {
                return UsuariosViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel no reconocido: ${modelClass.name}")
        }
    }
}
