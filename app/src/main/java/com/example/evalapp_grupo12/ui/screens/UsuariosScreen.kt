package com.example.evalapp_grupo12.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.evalapp_grupo12.model.Roles
import com.example.evalapp_grupo12.model.Usuario
import com.example.evalapp_grupo12.ui.components.ImagenPerfil
import com.example.evalapp_grupo12.ui.components.MenuApp
import com.example.evalapp_grupo12.viewmodel.SesionViewModel
import com.example.evalapp_grupo12.viewmodel.UsuariosViewModel

@Composable
fun UsuariosScreen(
    navController: NavController,
    sesionViewModel: SesionViewModel,
    usuariosViewModel: UsuariosViewModel
) {
    val usuario by sesionViewModel.usuario.collectAsState()
    val estado by usuariosViewModel.estado.collectAsStateWithLifecycle()
    var usuarioAEliminar by remember { mutableStateOf<Usuario?>(null) }

    val usuarioActual = usuario ?: return

    LaunchedEffect(Unit) {
        usuariosViewModel.cargarUsuarios()
    }

    MenuApp(navController, usuarioActual, "Usuarios") {
        if (!usuarioActual.permisos().puedeAdministrarUsuarios()) {
            Text("Solo un administrador puede ver esta sección.", modifier = Modifier.padding(16.dp))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column {
                        Text("Cambia el rol de cada usuario tocando un rol.")
                        estado.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                        estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                }

                items(estado.usuarios) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ImagenPerfil(item.foto, 40.dp)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 8.dp)
                                ) {
                                    Text(item.nombre, fontWeight = FontWeight.Bold)
                                    Text(item.correo, style = MaterialTheme.typography.bodySmall)
                                }
                                if (item.id != usuarioActual.id) {
                                    IconButton(onClick = { usuarioAEliminar = item }) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Eliminar",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            for (fila in Roles.todos.chunked(2)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    for (rol in fila) {
                                        FilterChip(
                                            selected = item.rol == rol.nombre,
                                            onClick = { usuariosViewModel.cambiarRol(item, rol.nombre, usuarioActual.id) },
                                            label = { Text(rol.nombre) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val eliminar = usuarioAEliminar
        if (eliminar != null) {
            AlertDialog(
                onDismissRequest = { usuarioAEliminar = null },
                title = { Text("Eliminar usuario") },
                text = { Text("¿Seguro que quieres eliminar a ${eliminar.nombre}?") },
                confirmButton = {
                    TextButton(onClick = {
                        usuariosViewModel.eliminar(eliminar, usuarioActual.id)
                        usuarioAEliminar = null
                    }) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { usuarioAEliminar = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
