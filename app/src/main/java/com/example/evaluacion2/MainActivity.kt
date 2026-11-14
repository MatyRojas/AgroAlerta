package com.example.evaluacion2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.evaluacion2.Data.AppDatabase
import com.example.evaluacion2.ui.Components.BarraNavegacion
import com.example.evaluacion2.ui.Components.MenuUsuarios
import com.example.evaluacion2.ui.Screen.AgroAlertaLoginScreen
import com.example.evaluacion2.ui.Screen.AlertaAgro
import com.example.evaluacion2.ui.Screen.AlertasScreen
import com.example.evaluacion2.ui.Screen.CuartelesScreen
import com.example.evaluacion2.ui.Screen.DetalleAlertaScreen
import com.example.evaluacion2.ui.Screen.DetalleCuartelScreen
import com.example.evaluacion2.ui.Screen.HistorialScreen
import com.example.evaluacion2.ui.Screen.InicioScreen
import com.example.evaluacion2.ui.Screen.RegisterScreen
import com.example.evaluacion2.ui.Screen.SupervisorScreen
import com.example.evaluacion2.ui.Screen.TecnicoScreen
import com.example.evaluacion2.ui.Theme.Evaluacion2Theme
import com.example.evaluacion2.Model.Usuarios

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
private val FondoAgro = Color(0xFFF7F8F5)
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val usuarioDao = AppDatabase
            .getDatabase(applicationContext)
            .usuarioDao()

        setContent {
            Evaluacion2Theme {

                var mostrarRegistro by remember {
                    mutableStateOf(false)
                }

                var mostrarInicio by remember {
                    mutableStateOf(false)
                }

                var seccionActual by remember {
                    mutableStateOf("Inicio")
                }

                var cuartelSeleccionado by remember {
                    mutableStateOf<String?>(null)
                }

                var alertaSeleccionada by remember {
                    mutableStateOf<AlertaAgro?>(null)
                }

                var usuarioActual by remember {
                    mutableStateOf<Usuarios?>(null)
                }

                when {

                    mostrarRegistro -> {
                        RegisterScreen(
                            onVolverLogin = {
                                mostrarRegistro = false
                            }
                        )
                    }

                    !mostrarInicio -> {
                        AgroAlertaLoginScreen(
                            onLoginExitoso = {usuario ->
                                usuarioActual = usuario
                                mostrarInicio = true
                                seccionActual = "Inicio"
                            },
                            onNavegarARegistro = {
                                mostrarRegistro = true
                            },
                            onValidarLogin = {email, password ->
                                withContext(Dispatchers.IO){
                                    usuarioDao.login(
                                        email,
                                        password
                                    )
                                }
                            }
                        )
                    }

                    else -> {
                        Scaffold(
                            containerColor = FondoAgro,

                            bottomBar ={
                                if (
                                    usuarioActual?.rol != "TECNICO" &&
                                    usuarioActual?.rol != "SUPERVISOR" &&
                                    cuartelSeleccionado == null &&
                                    alertaSeleccionada == null
                                ) {
                                    BarraNavegacion(
                                        seccionActual = seccionActual,
                                        onSeccionSeleccionada = { seccion ->
                                            seccionActual = seccion
                                            cuartelSeleccionado = null
                                            alertaSeleccionada = null
                                        }
                                    )
                                }
                            }
                        ) { padding ->

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(padding)
                            ) {

                                when {
                                    usuarioActual?.rol == "SUPERVISOR" -> {
                                        SupervisorScreen()
                                    }

                                    usuarioActual?.rol == "TECNICO" -> {
                                        TecnicoScreen()
                                    }

                                    alertaSeleccionada != null -> {
                                        DetalleAlertaScreen(
                                            alerta = alertaSeleccionada!!,
                                            onVolver = {
                                                alertaSeleccionada = null
                                            }
                                        )
                                    }

                                    seccionActual == "Inicio" -> {
                                        InicioScreen()
                                    }

                                    seccionActual == "Cuarteles" -> {
                                        if (cuartelSeleccionado == null) {
                                            CuartelesScreen(
                                                onCuartelSeleccionado = { cuartel ->
                                                    cuartelSeleccionado = cuartel
                                                }
                                            )
                                        } else {
                                            DetalleCuartelScreen(
                                                nombreCuartel =
                                                    cuartelSeleccionado!!,
                                                onVolver = {
                                                    cuartelSeleccionado = null
                                                }
                                            )
                                        }
                                    }

                                    seccionActual == "Alertas" -> {
                                        AlertasScreen(
                                            onAlertaSeleccionada = { alerta ->
                                                alertaSeleccionada = alerta
                                            }
                                        )
                                    }

                                    seccionActual == "Historial" -> {
                                        HistorialScreen()
                                    }

                                    else -> {
                                        InicioScreen()
                                    }
                                }
                                usuarioActual?.let { usuario ->
                                    Box(
                                        modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(start = 8.dp, top = 4.dp)
                                    ) {
                                        MenuUsuarios(
                                            usuario = usuario,
                                            onCerrarSesion = {
                                                usuarioActual = null
                                                mostrarInicio = false
                                                mostrarRegistro = false
                                                seccionActual = "Inicio"
                                                cuartelSeleccionado = null
                                                alertaSeleccionada = null
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
