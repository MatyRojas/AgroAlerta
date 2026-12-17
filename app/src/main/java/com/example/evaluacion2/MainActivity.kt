package com.example.evaluacion2

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.evaluacion2.Data.Api.RetrofitCliente
import com.example.evaluacion2.Model.Usuarios
import com.example.evaluacion2.ui.Components.BarraNavegacion
import com.example.evaluacion2.ui.Components.MenuUsuarios
import com.example.evaluacion2.ui.Components.Notificador
import com.example.evaluacion2.ui.Screen.AgroAlertaLoginScreen
import com.example.evaluacion2.ui.Screen.AlertaAgro
import com.example.evaluacion2.ui.Screen.AlertasScreen
import com.example.evaluacion2.ui.Screen.DetalleAlertaScreen
import com.example.evaluacion2.ui.Screen.HistorialScreen
import com.example.evaluacion2.ui.Screen.InicioScreen
import com.example.evaluacion2.ui.Screen.RegisterScreen
import com.example.evaluacion2.ui.Screen.SupervisorScreen
import com.example.evaluacion2.ui.Screen.TecnicoScreen
import com.example.evaluacion2.ui.Theme.Evaluacion2Theme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val FondoAgro = Color(0xFFF7F8F5)

class MainActivity : ComponentActivity() {

    private var sesionActiva = false

    private var monitorSensoresJob: Job? = null

    private var estadosSensoresAnteriores: Map<Int, String>? = null

    private var estadosActuadoresAnteriores: Map<Int, Int>? = null


    private val solicitarPermisoNotificaciones =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { concedido ->

            if (concedido && sesionActiva) {
                iniciarMonitorSensores()
            } else {
                Log.d(
                    "AGRO_NOTIFICACIONES",
                    "Permiso de notificaciones denegado"
                )
            }
        }

    private val solicitarPermisoRedLocal =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { concedido ->

            if (concedido) {
                Log.d(
                    "AGRO_API",
                    "Permiso de red local concedido"
                )
            } else {
                Log.e(
                    "AGRO_API",
                    "Permiso de red local denegado"
                )
            }
        }


    private fun activarNotificaciones() {

        Notificador.crearCanal(this)

        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            solicitarPermisoNotificaciones.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )

        } else {

            iniciarMonitorSensores()
        }
    }

    private fun iniciarMonitorSensores() {

        if (monitorSensoresJob?.isActive == true) return

        monitorSensoresJob = lifecycleScope.launch {

            while (isActive) {

                try {

                    val (sensores, actuadores) =
                        withContext(Dispatchers.IO) {

                            val api = RetrofitCliente.instancia

                            val listaSensores =
                                api.obtenerSensores().sensores

                            val listaActuadores =
                                api.obtenerActuadores().actuadores

                            Pair(listaSensores, listaActuadores)
                        }

                    val estadosSensores = estadosSensoresAnteriores

                    if (estadosSensores == null) {

                        estadosSensoresAnteriores = sensores.associate {
                            it.id to it.estado
                        }

                    } else {

                        sensores.forEach { sensor ->

                            val estadoAnterior =
                                estadosSensores[sensor.id]

                            if (
                                estadoAnterior != null &&
                                estadoAnterior != sensor.estado
                            ) {

                                val nombreCuartel = when (
                                    sensor.cuartelId
                                ) {
                                    "A-01" -> "Los Olivos"
                                    "B-04" -> "El Maitén"
                                    "C-02" -> "La Quebrada"
                                    else -> sensor.cuartelId
                                }

                                Notificador.mostrar(
                                    context = this@MainActivity,
                                    sensorId = sensor.id,
                                    nombreSensor = sensor.nombre,
                                    cuartelId = sensor.cuartelId,
                                    nombreCuartel = nombreCuartel,
                                    estadoAnterior = estadoAnterior,
                                    estadoNuevo = sensor.estado
                                )

                                Log.d(
                                    "AGRO_NOTIFICACIONES",
                                    "Cambio de sensor: ${sensor.nombre}"
                                )
                            }
                        }

                        estadosSensoresAnteriores = sensores.associate {
                            it.id to it.estado
                        }
                    }

                    val estadosActuadores =
                        estadosActuadoresAnteriores

                    if (estadosActuadores == null) {

                        estadosActuadoresAnteriores = actuadores.associate {
                            it.id to it.activo
                        }

                    } else {

                        actuadores.forEach { actuador ->

                            val estadoAnterior =
                                estadosActuadores[actuador.id]

                            if (
                                estadoAnterior != null &&
                                estadoAnterior != actuador.activo
                            ) {

                                val nombreCuartel = when (
                                    actuador.cuartelId
                                ) {
                                    "A-01" -> "Los Olivos"
                                    "B-04" -> "El Maitén"
                                    "C-02" -> "La Quebrada"
                                    else -> actuador.cuartelId
                                }

                                Notificador.mostrarActuador(
                                    context = this@MainActivity,
                                    actuadorId = actuador.id,
                                    nombreActuador = actuador.nombre,
                                    cuartelId = actuador.cuartelId,
                                    nombreCuartel = nombreCuartel,
                                    estadoAnterior = estadoAnterior,
                                    estadoNuevo = actuador.activo
                                )

                                Log.d(
                                    "AGRO_NOTIFICACIONES",
                                    "Cambio de actuador: ${actuador.nombre}"
                                )
                            }
                        }

                        estadosActuadoresAnteriores = actuadores.associate {
                            it.id to it.activo
                        }
                    }

                } catch (e: Exception) {

                    Log.e(
                        "AGRO_NOTIFICACIONES",
                        "Error consultando dispositivos: ${e.message}",
                        e
                    )
                }
                delay(5_000)
            }
        }
    }

    private fun detenerMonitorSensores() {

        monitorSensoresJob?.cancel()
        monitorSensoresJob = null

        estadosSensoresAnteriores = null
        estadosActuadoresAnteriores = null
    }

    override fun onStart() {
        super.onStart()

        if (
            sesionActiva &&
            Notificador.permitido(this)
        ) {
            iniciarMonitorSensores()
        }
    }

    override fun onStop() {
        detenerMonitorSensores()
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        Notificador.crearCanal(this)

        if (
            Build.VERSION.SDK_INT >= 37 &&
            checkSelfPermission(
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            solicitarPermisoRedLocal.launch(
                Manifest.permission.ACCESS_LOCAL_NETWORK
            )
        }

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

                            onLoginExitoso = { usuario ->

                                usuarioActual = usuario
                                mostrarInicio = true
                                seccionActual = "Inicio"

                                sesionActiva = true
                                activarNotificaciones()
                            },

                            onNavegarARegistro = {
                                mostrarRegistro = true
                            }
                        )
                    }

                    else -> {

                        Scaffold(

                            containerColor = FondoAgro,

                            bottomBar = {

                                if (
                                    usuarioActual?.rol != "TECNICO" &&
                                    usuarioActual?.rol != "SUPERVISOR" &&
                                    alertaSeleccionada == null
                                ) {

                                    BarraNavegacion(

                                        seccionActual = seccionActual,

                                        onSeccionSeleccionada = { seccion ->

                                            seccionActual = seccion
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
                                            .padding(
                                                start = 8.dp,
                                                top = 4.dp
                                            )

                                    ) {

                                        MenuUsuarios(

                                            usuario = usuario,

                                            onCerrarSesion = {

                                                sesionActiva = false
                                                detenerMonitorSensores()

                                                usuarioActual = null
                                                mostrarInicio = false
                                                mostrarRegistro = false
                                                seccionActual = "Inicio"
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
