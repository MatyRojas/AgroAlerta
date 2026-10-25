
package com.example.evaluacion2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evaluacion2.Data.AppDatabase
import com.example.evaluacion2.ui.Theme.Evaluacion2Theme
import com.example.evaluacion2.ui.Screen.AgroAlertaLoginScreen
import com.example.evaluacion2.ui.Screen.RegisterScreen
import com.example.evaluacion2.ui.Screen.InicioScreen
import com.example.evaluacion2.ui.Screen.CuartelesScreen
import com.example.evaluacion2.ui.Screen.DetalleCuartelScreen
import com.example.evaluacion2.ui.Screen.AlertasScreen
import com.example.evaluacion2.ui.Screen.AlertaAgro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.evaluacion2.ui.Screen.HistorialScreen

private val VerdeAgro = Color(0xFF287D46)
private val FondoAgro = Color(0xFFF7F8F5)

private val secciones = listOf(
    "Inicio",
    "Cuarteles",
    "Alertas",
    "Historial"
)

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
                            onLoginExitoso = {
                                mostrarInicio = true
                                seccionActual = "Inicio"
                            },
                            onNavegarARegistro = {
                                mostrarRegistro = true
                            },
                            onValidarLogin = { email, password ->
                                withContext(Dispatchers.IO) {
                                    usuarioDao.login(
                                        email,
                                        password
                                    ) != null
                                }
                            }
                        )
                    }

                    else -> {
                        Scaffold(
                            containerColor = FondoAgro,
                            bottomBar = {
                                if (
                                    cuartelSeleccionado == null &&
                                    alertaSeleccionada == null
                                ) {
                                    Surface(
                                        color = Color.White,
                                        shadowElevation = 8.dp
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .navigationBarsPadding()
                                                .padding(horizontal = 6.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            secciones.forEach { seccion ->
                                                val seleccionada =
                                                    seccionActual == seccion

                                                Surface(
                                                    onClick = {
                                                        seccionActual = seccion
                                                        cuartelSeleccionado = null
                                                        alertaSeleccionada = null
                                                    },
                                                    modifier = Modifier
                                                        .width(86.dp)
                                                        .height(58.dp),
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (seleccionada) {
                                                        Color(0xFFE7F1E8)
                                                    } else {
                                                        Color.White
                                                    }
                                                ) {
                                                    Column(
                                                        horizontalAlignment =
                                                            Alignment.CenterHorizontally,
                                                        verticalArrangement =
                                                            Arrangement.Center
                                                    ) {
                                                        Text(
                                                            text = when (seccion) {
                                                                "Inicio" -> "\uD83C\uDFE0"
                                                                "Cuarteles" -> "\uD83C\uDF3F"
                                                                "Alertas" -> "❗"
                                                                else -> "\uD83D\uDD52"
                                                            },
                                                            color = VerdeAgro,
                                                            fontSize = 21.sp
                                                        )

                                                        Text(
                                                            text = seccion,
                                                            color = if (seleccionada) {
                                                                VerdeAgro
                                                            } else {
                                                                Color.DarkGray
                                                            },
                                                            fontSize = 11.sp,
                                                            fontWeight = if (seleccionada) {
                                                                FontWeight.Bold
                                                            } else {
                                                                FontWeight.Normal
                                                            },
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        ) { padding ->

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(padding)
                            ) {

                                when {
                                    alertaSeleccionada != null -> {
                                        PantallaDetalleAlerta(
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
                                        PantallaPendiente(
                                            titulo = seccionActual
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

@Composable
private fun PantallaDetalleAlerta(
    alerta: AlertaAgro,
    onVolver: () -> Unit
) {
    val esHelada = alerta.tipo == "helada"

    val tituloDetalle = when (alerta.tipo) {
        "helada" -> "Riesgo de helada"
        "humedad" -> "Estado de humedad"
        else -> "Sector en condiciones normales"
    }

    val mensaje = when (alerta.tipo) {
        "helada" ->
            "La temperatura registrada está por debajo del umbral configurado. Se recomienda revisar las medidas preventivas y el sistema antihieladas del sector."

        "humedad" ->
            "La humedad relativa registrada es de 72 %. Este indicador, por sí solo, no permite confirmar una condición crítica. Se recomienda continuar con el seguimiento del sector."

        else ->
            "No se han identificado condiciones críticas en los indicadores disponibles. El sector se mantiene estable y no requiere acciones preventivas adicionales por el momento."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        TextButton(
            onClick = onVolver
        ) {
            Text(
                text = "← Volver a alertas",
                color = VerdeAgro
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = if (esHelada) "Alerta crítica" else "Eventos recientes",
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = tituloDetalle,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF24372B)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Spacer(
            modifier = Modifier
                .width(32.dp)
                .height(3.dp)
                .background(
                    if (esHelada) Color(0xFFE39A78) else VerdeAgro,
                    RoundedCornerShape(4.dp)
                )
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (esHelada) {
                    Color(0xFFFFF0E5)
                } else {
                    Color(0xFFF0F2DF)
                }
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                if (esHelada) {
                    Text(
                        text = "TEMPERATURA REGISTRADA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF80543C)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "2,1 °C",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF24372B)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Umbral configurado: 3,0 °C",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                } else {
                    Text(
                        text = if (alerta.tipo == "estable") {
                            "ESTADO DEL SECTOR"
                        } else {
                            "INDICADOR REGISTRADO"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF53604B)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (alerta.tipo == "estable") {
                            "Condiciones normales"
                        } else {
                            "Humedad relativa: 72 %"
                        },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF24372B)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = alerta.cuartel,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = VerdeAgro
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (esHelada) {
                "Recomendación"
            } else {
                "Estado del indicador"
            },
            fontSize = 19.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF24372B)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = mensaje,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Información simulada para demostración.",
            fontSize = 11.sp,
            color = Color.Gray
        )
    }
}

@Composable
private fun PantallaPendiente(titulo: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = titulo,
            fontSize = 30.sp,
            color = VerdeAgro
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Esta pantalla estará disponible próximamente.",
            color = Color.DarkGray,
            fontSize = 14.sp
        )
    }
}
