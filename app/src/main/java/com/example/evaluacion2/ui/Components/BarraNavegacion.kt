package com.example.evaluacion2.ui.Components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val VerdeAgro = Color(0xFF287D46)

@Composable
fun BarraNavegacion(
    seccionActual: String,
    onSeccionSeleccionada: (String) -> Unit
) {
    val secciones = listOf(
        "Inicio",
        "Alertas",
        "Historial"
    )

    Surface(
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = 6.dp,
                    vertical = 8.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            secciones.forEach { seccion ->
                val seleccionada = seccionActual == seccion

                Surface(
                    onClick = {
                        onSeccionSeleccionada(seccion)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (seleccionada) {
                        Color(0xFFE7F1E8)
                    } else {
                        Color.White
                    }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = when (seccion) {
                                "Inicio" -> "🏠"
                                "Alertas" -> "❗"
                                else -> "🕒"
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