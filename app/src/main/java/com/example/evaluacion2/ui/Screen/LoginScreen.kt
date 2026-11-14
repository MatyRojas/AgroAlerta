
package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.evaluacion2.Model.Usuarios

@Composable
fun AgroAlertaLoginScreen(
    onLoginExitoso: (Usuarios) -> Unit,
    onNavegarARegistro: () -> Unit,
    onValidarLogin: suspend (String, String) -> Usuarios?
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMensaje by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "AgroAlerta - Login",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMensaje = false
                },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMensaje = false
                },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (errorMensaje) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Correo o contraseña incorrectos",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (!cargando) {
                        coroutineScope.launch {
                            cargando = true
                            errorMensaje = false

                            try {
                                val usuario = onValidarLogin(
                                    email.trim(),
                                    password
                                )
                                if(usuario != null){
                                    onLoginExitoso(usuario)
                                }else {
                                    errorMensaje = true
                                }
                            } catch (e: Exception) {
                                errorMensaje = true
                            } finally {
                                cargando = false
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !cargando
            ) {
                Text(
                    if (cargando) "Verificando..." else "Iniciar Sesión"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onNavegarARegistro,
                modifier = Modifier.fillMaxWidth(),
                enabled = !cargando
            ) {
                Text("¿No tienes cuenta? Regístrate aquí")
            }
        }
    }
}
