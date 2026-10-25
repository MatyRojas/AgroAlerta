
package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width

private val VerdeDetalle = Color(0xFF287D46)
private val FondoDetalle = Color(0xFFF0F2DF)

private data class DatosCuartel(
    val codigo: String,
    val temperatura: String,
    val humedad: String,
    val sistemaAntihieladas: String,
    val estado: String
)

private fun obtenerDatosCuartel(nombre: String): DatosCuartel {
    return when {
        nombre.contains("Los Olivos", ignoreCase = true) ->
            DatosCuartel(
                codigo = "A-01",
                temperatura = "8,4 °C",
                humedad = "72 %",
                sistemaAntihieladas = "Inactivo (simulado)",
                estado = "Condiciones del sector (simulado)"
            )

        nombre.contains("El Maitén", ignoreCase = true) ->
            DatosCuartel(
                codigo = "B-04",
                temperatura = "2,1 °C",
                humedad = "65 %",
                sistemaAntihieladas = "Activo (simulado)",
                estado = "Cerca del umbral mínimo"
            )

        nombre.contains("La Quebrada", ignoreCase = true) ->
            DatosCuartel(
                codigo = "C-02",
                temperatura = "12,6 °C",
                humedad = "58 %",
                sistemaAntihieladas = "Inactivo (simulado)",
                estado = "Condiciones del sector (simulado)"
            )

        else ->
            DatosCuartel(
                codigo = "Sin código",
                temperatura = "Sin datos",
                humedad = "Sin datos",
                sistemaAntihieladas = "Sin datos",
                estado = "Información no disponible"
            )
    }
}

@Composable
fun DetalleCuartelScreen(
    nombreCuartel: String,
    onVolver: () -> Unit
) {
    val datos = obtenerDatosCuartel(nombreCuartel)
    var mostrarMensaje by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.White
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(padding)
                .padding(horizontal = 18.dp)
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = onVolver,
                contentPadding = ButtonDefaults.TextButtonContentPadding
            ) {
                Text(
                    text = "← Volver a cuarteles",
                    color = VerdeDetalle,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Cuartel ${datos.codigo}",
                color = Color.Gray,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = nombreCuartel.substringAfter("·").trim(),
                color = Color(0xFF24372B),
                fontSize = 29.sp,
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.height(10.dp))

            Spacer(
                modifier = Modifier
                    .width(30.dp)
                    .height(3.dp)
                    .background(
                        VerdeDetalle,
                        RoundedCornerShape(4.dp)
                    )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = FondoDetalle
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "TEMPERATURA",
                        color = Color(0xFF53604B),
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = datos.temperatura,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF24372B)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = datos.estado,
                        fontSize = 13.sp,
                        color = Color(0xFF596458)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Condiciones del sector",
                fontSize = 19.sp,
                color = Color(0xFF24372B)
            )

            Spacer(modifier = Modifier.height(12.dp))

            FilaCondicion(
                titulo = "Humedad relativa del aire",
                valor = datos.humedad
            )

            HorizontalDivider(color = Color(0xFFDCE4DA))

            FilaCondicion(
                titulo = "Sistema antihieladas",
                valor = datos.sistemaAntihieladas
            )

            HorizontalDivider(color = Color(0xFFDCE4DA))

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Configuración del sector",
                fontSize = 19.sp,
                color = Color(0xFF24372B)
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = { mostrarMensaje = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(
                    text = "Configurar sistema antihieladas",
                    color = VerdeDetalle
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Datos ficticios para demostración",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }

    if (mostrarMensaje) {
        AlertDialog(
            onDismissRequest = { mostrarMensaje = false },
            title = {
                Text("Configuración del sector")
            },
            text = {
                Text("Para una futura actualización")
            },
            confirmButton = {
                Button(
                    onClick = { mostrarMensaje = false }
                ) {
                    Text("Aceptar")
                }
            }
        )
    }
}

@Composable
private fun FilaCondicion(
    titulo: String,
    valor: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = titulo,
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Text(
            text = valor,
            fontSize = 14.sp,
            color = VerdeDetalle
        )
    }
}
