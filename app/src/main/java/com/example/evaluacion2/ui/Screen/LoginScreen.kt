package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.evaluacion2.Data.Api.LoginUsuarioRequest
import com.example.evaluacion2.Data.Api.RetrofitCliente
import com.example.evaluacion2.Model.Usuarios
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun AgroAlertaLoginScreen(
    onLoginExitoso: (Usuarios) -> Unit,
    onNavegarARegistro: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMensaje by remember { mutableStateOf<String?>(null) }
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
                    errorMensaje = null
                },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMensaje = null
                },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (errorMensaje != null) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = errorMensaje.orEmpty(),
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (!cargando) {

                        val correo = email.trim().lowercase()

                        if (correo.isBlank() || password.isBlank()) {
                            errorMensaje = "Completa todos los campos."
                        } else {

                            coroutineScope.launch {
                                cargando = true
                                errorMensaje = null

                                try {
                                    val respuesta =
                                        RetrofitCliente.instancia.iniciarSesion(
                                            LoginUsuarioRequest(
                                                email = correo,
                                                password = password
                                            )
                                        )

                                    if (respuesta.success &&
                                        respuesta.usuario != null
                                    ) {
                                        val usuarioApi = respuesta.usuario

                                        val usuario = Usuarios(
                                            id = usuarioApi.id,
                                            nombre = usuarioApi.nombre,
                                            email = usuarioApi.email,
                                            password = "",
                                            rol = usuarioApi.rol
                                        )

                                        onLoginExitoso(usuario)

                                    } else {
                                        errorMensaje =
                                            "Correo o contraseña incorrectos."
                                    }

                                } catch (e: HttpException) {
                                    errorMensaje = when (e.code()) {
                                        401 -> "Correo o contraseña incorrectos."
                                        else -> "Error del servidor: ${e.code()}"
                                    }

                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    errorMensaje =
                                        "No se pudo conectar con el servidor."

                                } finally {
                                    cargando = false
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !cargando
            ) {
                Text(
                    if (cargando) "Verificando..."
                    else "Iniciar Sesión"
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
