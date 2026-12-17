package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.evaluacion2.Data.Api.EventoApi
import com.example.evaluacion2.Data.Api.RetrofitCliente
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistorialScreen() {

    val api = remember { RetrofitCliente.instancia }
    val scope = rememberCoroutineScope()

    var eventos by remember {
        mutableStateOf<List<EventoApi>>(emptyList())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    suspend fun cargarHistorial() {

        cargando = true
        error = null

        try {
            val respuesta = api.obtenerHistorial()

            eventos = respuesta.eventos.sortedByDescending {
                it.id
            }

        } catch (e: Exception) {
            error = "No se pudo cargar el historial: ${e.message}"
        } finally {
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargarHistorial()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Text(
                text = "Historial",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Registro de cambios realizados en sensores y actuadores.",
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    scope.launch {
                        cargarHistorial()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !cargando
            ) {
                Text("Actualizar historial")
            }

            Text(
                text = "Eventos registrados: ${eventos.size}",
                fontWeight = FontWeight.Bold
            )
        }

        if (cargando) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        if (error != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    )
                ) {
                    Text(
                        text = error!!,
                        modifier = Modifier.padding(16.dp),
                        color = Color(0xFFD32F2F)
                    )
                }
            }
        }

        if (!cargando && error == null && eventos.isEmpty()) {
            item {
                Text(
                    text = "Todavía no hay eventos registrados.",
                    color = Color.Gray
                )
            }
        }

        items(
            items = eventos,
            key = { evento -> evento.id }
        ) { evento ->
            EventoHistorialCardApi(evento)
        }
    }
}

@Composable
private fun EventoHistorialCardApi(evento: EventoApi) {

    val colorEstado = when (evento.estadoNuevo) {
        "CON_FALLA",
        "INACTIVO" -> Color(0xFFD32F2F)

        "MANTENIMIENTO" -> Color(0xFFE65100)

        "FUNCIONANDO",
        "ACTIVO" -> Color(0xFF287D46)

        else -> Color.Gray
    }

    val fechaTexto = remember(evento.fecha) {
        SimpleDateFormat(
            "dd/MM/yyyy - HH:mm",
            Locale("es", "CL")
        ).format(Date(evento.fecha))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = evento.dispositivo,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = evento.tipo,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = "${evento.cuartelId} · ${nombreCuartelHistorialApi(evento.cuartelId)}",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "${evento.estadoAnterior} → ${evento.estadoNuevo}",
                color = colorEstado,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = fechaTexto,
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun nombreCuartelHistorialApi(id: String): String {
    return when (id) {
        "A-01" -> "Los Olivos"
        "B-04" -> "El Maitén"
        "C-02" -> "La Quebrada"
        else -> id
    }
}
