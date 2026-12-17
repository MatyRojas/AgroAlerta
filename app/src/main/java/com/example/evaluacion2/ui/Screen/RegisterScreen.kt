package com.example.evaluacion2.ui.Screen

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.evaluacion2.Data.Api.RegistroUsuarioRequest
import com.example.evaluacion2.Data.Api.RetrofitCliente
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun RegisterScreen(
    onVolverLogin: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }

    var rolSeleccionado by remember { mutableStateOf("USUARIO") }
    var mostrarRoles by remember { mutableStateOf(false) }

    var mensaje by remember { mutableStateOf<String?>(null) }
    var registroExitoso by remember { mutableStateOf(false) }
    var registrando by remember { mutableStateOf(false) }

    Scaffold { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                "AgroAlerta",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Crear cuenta",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre completo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                )
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmarPassword,
                onValueChange = { confirmarPassword = it },
                label = { Text("Confirmar contraseña") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                singleLine = true
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Tipo de usuario",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.fillMaxWidth()
            )

            Box(modifier = Modifier.fillMaxWidth()) {

                OutlinedButton(
                    onClick = { mostrarRoles = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        when (rolSeleccionado) {
                            "USUARIO" -> "👤 Gerente"
                            "TECNICO" -> "🔧 Técnico"
                            "SUPERVISOR" -> "📋 Supervisor"
                            else -> rolSeleccionado
                        }
                    )
                }

                DropdownMenu(
                    expanded = mostrarRoles,
                    onDismissRequest = { mostrarRoles = false }
                ) {

                    DropdownMenuItem(
                        text = { Text("👤 Gerente") },
                        onClick = {
                            rolSeleccionado = "USUARIO"
                            mostrarRoles = false
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("🔧 Técnico") },
                        onClick = {
                            rolSeleccionado = "TECNICO"
                            mostrarRoles = false
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("📋 Supervisor") },
                        onClick = {
                            rolSeleccionado = "SUPERVISOR"
                            mostrarRoles = false
                        }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                enabled = !registrando,
                onClick = {

                    val correo = email.trim().lowercase()

                    when {

                        nombre.isBlank() ||
                                correo.isBlank() ||
                                password.isBlank() ||
                                confirmarPassword.isBlank() -> {

                            mensaje = "Completa todos los campos."
                            registroExitoso = false
                        }

                        !Patterns.EMAIL_ADDRESS
                            .matcher(correo)
                            .matches() -> {

                            mensaje = "Ingresa un correo electrónico válido."
                            registroExitoso = false
                        }

                        password != confirmarPassword -> {

                            mensaje = "Las contraseñas no coinciden."
                            registroExitoso = false
                        }

                        else -> {

                            scope.launch {

                                registrando = true

                                try {

                                    val respuesta =
                                        RetrofitCliente.instancia.registrarUsuario(
                                            RegistroUsuarioRequest(
                                                nombre = nombre.trim(),
                                                email = correo,
                                                password = password,
                                                rol = rolSeleccionado
                                            )
                                        )

                                    if (respuesta.success) {

                                        mensaje =
                                            "¡Cuenta creada correctamente! Ya puedes iniciar sesión."

                                        registroExitoso = true

                                    } else {

                                        mensaje = respuesta.mensaje
                                        registroExitoso = false
                                    }

                                } catch (e: HttpException) {

                                    mensaje = when (e.code()) {
                                        409 -> "Ese correo ya está registrado."
                                        400 -> "Los datos enviados no son válidos."
                                        else -> "Error del servidor: ${e.code()}"
                                    }

                                    registroExitoso = false

                                } catch (e: Exception) {

                                    e.printStackTrace()

                                    mensaje =
                                        "No se pudo conectar con el servidor. Comprueba tu conexión."

                                    registroExitoso = false

                                } finally {

                                    registrando = false
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (registrando) "Registrando..."
                    else "Crear cuenta"
                )
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onVolverLogin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al inicio de sesión")
            }
        }
    }

    if (mensaje != null) {

        AlertDialog(
            onDismissRequest = { mensaje = null },

            title = {
                Text("AgroAlerta")
            },

            text = {
                Text(mensaje.orEmpty())
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        val volverLogin = registroExitoso

                        mensaje = null
                        registroExitoso = false

                        if (volverLogin) {
                            onVolverLogin()
                        }
                    }
                ) {
                    Text("Aceptar")
                }
            }
        )
    }
}
