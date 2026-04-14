package ni.edu.uam.mistareas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ni.edu.uam.mistareas.ui.theme.MisTareasTheme
import java.text.SimpleDateFormat
import java.util.*

// Clase simple para representar una Tarea
data class Tarea(val id: Long, val titulo: String, val fechaFormateada: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MisTareasTheme {
                // Contenedor principal
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ScreenMisTareas()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenMisTareas() {
    // ESTADOS: Para guardar lo que el usuario escribe
    var nombreTarea by remember { mutableStateOf("") }
    var fechaSeleccionadaMillis by remember { mutableStateOf<Long?>(null) }
    var mostrarDatePicker by remember { mutableStateOf(false) }

    // Lista de tareas (usamos mutableStateListOf para que la UI se actualice)
    val listaDeTareas = remember { mutableStateListOf<Tarea>() }

    // Formateador de fecha (ejemplo: 25 May 2024)
    val formatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    // Convertir Millis a texto legible
    val textoFecha = fechaSeleccionadaMillis?.let {
        formatter.format(Date(it))
    } ?: "Seleccionar fecha" // Texto por defecto


    // --- LÓGICA DEL DATE PICKER ---
    if (mostrarDatePicker) {
        val datePickerState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    fechaSeleccionadaMillis = datePickerState.selectedDateMillis
                    mostrarDatePicker = false
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    // --------------------------------


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Tareas - UAM", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // --- FORMULARIO ---
            Text(text = "Nueva Tarea", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))

            // Campo: Nombre de la tarea
            OutlinedTextField(
                value = nombreTarea,
                onValueChange = { nombreTarea = it },
                label = { Text("¿Qué tienes que hacer?") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo: Fecha (Este campo NO se escribe, se hace CLIC)
            OutlinedTextField(
                value = textoFecha,
                onValueChange = {}, // Vacío porque no se escribe
                label = { Text("Fecha límite") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { mostrarDatePicker = true }, // HACE CLIC AQUÍ
                enabled = false, // Desactivamos el teclado
                readOnly = true,
                trailingIcon = {
                    Icon(imageVector = Icons.Default.DateRange, contentDescription = "Calendario")
                },
                // Colores para que parezca activo aunque esté enabled=false
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botón: Guardar
            Button(
                onClick = {
                    if (nombreTarea.isNotBlank() && fechaSeleccionadaMillis != null) {
                        // Agregamos a la lista
                        listaDeTareas.add(
                            Tarea(
                                id = System.currentTimeMillis(),
                                titulo = nombreTarea,
                                fechaFormateada = textoFecha
                            )
                        )
                        // Limpiamos el formulario
                        nombreTarea = ""
                        fechaSeleccionadaMillis = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Tarea")
            }

            Spacer(modifier = Modifier.height(32.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            // --- LISTA DE TAREAS ---
            Text(text = "Tareas Pendientes", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listaDeTareas) { tarea ->
                    ItemTarea(tarea = tarea)
                }
            }
        }
    }
}

// Componente para cada ítem de la lista
@Composable
fun ItemTarea(tarea: Tarea) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = tarea.titulo, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "Vence: ${tarea.fechaFormateada}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}