package com.example.evaluacion2.ui.Components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.evaluacion2.Model.Usuarios

@Composable
fun MenuUsuarios(
    usuario: Usuarios,
    onCerrarSesion: () -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    val nombreMostrar = usuario.nombre.ifBlank {
        usuario.email
    }

    val rolMostrar = when (usuario.rol) {
        "TECNICO" -> "Técnico"
        "SUPERVISOR" -> "Supervisor"
        else -> "Usuario común"
    }

    Column {
        TextButton(
            onClick = { expandido = true }
        ) {
            Text("☰ Perfil")
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            ) {
                Text(text = nombreMostrar)
                Text(text = rolMostrar)
            }

            HorizontalDivider()

            DropdownMenuItem(
                text = {
                    Text("Cerrar sesión")
                },
                onClick = {
                    expandido = false
                    onCerrarSesion()
                }
            )
        }
    }
}
